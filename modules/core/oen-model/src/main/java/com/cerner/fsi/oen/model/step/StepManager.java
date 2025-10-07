package com.cerner.fsi.oen.model.step;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.state.NameableUtils;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent.EventCompletionListener;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.framework.CascadingException;
import com.cerner.fsi.oen.model.event.framework.OenEventProcessor;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.event.framework.broadcaster.OpenEngineEventBroadcaster;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.step.ExceptionHistory.ExceptionHistoryRemovals;
import com.cerner.fsi.oen.model.step.StepManager.EventProcessingContext.EventContext;
import com.cerner.fsi.oen.model.step.StepManager.EventProcessingContext.EventContext.StepExecutionContext;
import com.cerner.fsi.oen.model.work.OenWork;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.stats.OenSeverityLevel;
import com.cerner.fsi.oen.subscription.EventSubscription;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;
import com.cerner.fsi.oen.work.WorkPool;

public class StepManager implements OenEventProcessor, OenContextual
{
   private static final Logger log = LoggerFactory.getLogger(StepManager.class);

   private final String name;

   private volatile OpenEngineEventBroadcaster broadcaster;

   private volatile OenEventSubscriptionRegistry globalSubscriptionRegistry;

   private final OenContext oenContext;

   private final ThreadLocal<EventProcessingContext> eventProcessingContext = new ThreadLocal<EventProcessingContext>();

   private final ThreadLocal<StepExecutionContext> stepExecutionContext = new ThreadLocal<StepExecutionContext>();

   private final ThreadLocal<EventContext> currentEventContext = new ThreadLocal<EventContext>();

   public StepManager(OenContext oenContext)
   {
      this.oenContext = oenContext;
      this.name = "{StepManager" + oenContext.getName() + "}";
   }

   public void init()
   {
      this.globalSubscriptionRegistry = oenContext.getDefaultSubscriptionRegistry();
   }

   @Override
   public void submitEvent(OpenEngineEvent event) throws InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.step_manager.submit_event", event.getName()));
      }

      submitEvent0(event, false);
   }

   public void submitEventAsync(OpenEngineEvent event) throws InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.step_manager.submit_event_async", event.getName()));
      }

      submitEvent0(event, true);
   }

   private void submitEvent0(final OpenEngineEvent event, final boolean forceAsync) throws InterruptedException
   {
      EventProcessingContext eventProcessingContext = this.eventProcessingContext.get();

      if (eventProcessingContext == null)
      {
         assert stepExecutionContext.get() == null : "Cannot have a step execution context without an event processing context.";

         eventProcessingContext = new EventProcessingContext();
         this.eventProcessingContext.set(eventProcessingContext);

         try
         {
            pushEvents(eventProcessingContext, null, preProcessEvent(eventProcessingContext, event, forceAsync));
            processEvents(eventProcessingContext);
         }
         catch (InterruptedException e)
         {
            throw e;
         }
         finally
         {
            this.eventProcessingContext.set(null);
         }
      }
      else
      {
         StepExecutionContext stepExecutionContext = this.stepExecutionContext.get();

         List<EventContext> eventContexts = preProcessEvent(eventProcessingContext, event, forceAsync);

         for (EventContext eventContext : eventContexts)
         {
            String workPoolName = eventContext.getPendingStepsList().size() > 0 ? eventContext.getPendingStepsList()
                  .get(0)
                  .getWorkPoolName() : null;

            // Process event contexts now in a branched execution context if the first pending step is to be executed
            // asynchronously. (Since each event context is being pushed into its own processing context initially, there isn't a
            // need to remove it from a former processing context or perform other cleanup as it would be with a latent asynchronous
            // step encountered while processing.)
            if (workPoolName != null)
            {
               EventProcessingContext branchedEventProcessingContext = new EventProcessingContext(
                     eventProcessingContext.exceptionHistory, eventContext);

               if (log.isTraceEnabled())
               {
                  log.trace("[branchedEventProcessingContext = " + branchedEventProcessingContext + "]");
               }

               processEvents(branchedEventProcessingContext);
            }
            // At least the first step needs to be executed synchronously in the same thread; push the event context onto the event
            // stack. The event context may still be branched into an asynchronous execution on a following step.
            else
            {
               pushEvents(eventProcessingContext, stepExecutionContext, Collections.singletonList(eventContext));
            }
         }
      }
   }

   private List<EventContext> preProcessEvent(final EventProcessingContext eventProcessingContext, final OpenEngineEvent event,
         final boolean forceAsync)
   {
      if (event.isCompleted())
      {
         throw new IllegalArgumentException(OenModelI18n.get("oen.step_manager.err.event_is_completed", event.getName()));
      }

      final List<EventContext> eventContexts = new LinkedList<EventContext>();

      final boolean isException = event instanceof OpenEngineException;

      if (log.isTraceEnabled())
      {
         log.trace("[isException = " + isException + "]");
      }

      if (isException)
      {
         eventContexts.addAll(preProcessException(eventProcessingContext, (OpenEngineException) event, forceAsync));
      }

      // Potentially upcast the event to a matching subscription of the appropriate severity level.
      final EventSubscription<Step, OpenEngineEvent> subscription = matchSubscriptionToEventInHierarchy(event);

      // No subscription can be found for the exception event at any severity level or super-class;
      // it is an unrecovered error.
      if (isException && subscription == null)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenModelI18n.get("oen.step_manager.err.unrecovered_error", event.getName()), (Exception) event);
         }
      }

      final List<StepExecutionContext> pendingSteps = new ArrayList<StepExecutionContext>(
            subscription != null ? subscription.getFacets().size() : 0);

      if (subscription != null)
      {
         List<EventSubscriptionFacet<Step, OpenEngineEvent>> facets = subscription.getFacets();
         for (int i = 0; i < facets.size(); i++)
         {
            EventSubscriptionFacet<Step, OpenEngineEvent> facet = facets.get(i);

            String workPoolName = facet.getWorkPool();

            // Substitute the recover pool for no work pool if async is forced and it is the first facet in the group.
            if (i == 0 && forceAsync && workPoolName == null)
            {
               workPoolName = OenWorkManager.RECOVER_POOL;
            }

            pendingSteps.add(new StepExecutionContext(facet.getSubscriber(), workPoolName));
         }
      }

      event.addEventCompletionListener(new EventCompletionListener()
      {
         @Override
         public void notifyEventCompletion(OpenEngineEvent event)
         {
            completeEvent(event, subscription);
            event.removeEventCompletionListener(this);
         }
      });

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.step_manager.subscribed_steps", event.getName(),
               NameableUtils.listNames(getSubscriptionSteps(subscription))));
      }

      eventContexts.add(new EventContext(event, pendingSteps));

      return eventContexts;
   }

   private List<EventContext> preProcessException(final EventProcessingContext eventProcessingContext,
         final OpenEngineException exception, final boolean forceAsync)
   {
      final List<EventContext> eventContexts = new LinkedList<EventContext>();

      eventProcessingContext.getExceptionHistory().setHighestSeverityTryCount(exception);

      if (exception.getTryCount() > 1)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenModelI18n.get("oen.step_manager.retry_exception", exception.getName(), exception.getTryCount()));
         }

         // Exception has previously been tried. Remove any previous attempt from the processing context if it exists.
         EventContext removedEventContext = eventProcessingContext.removePreviousTry(exception);

         if (log.isTraceEnabled())
         {
            log.trace("[removedEventContext = " + removedEventContext + "]");
         }

         if (removedEventContext != null)
         {
            // Since the event is removed and will not be processed further, complete it.
            removedEventContext.getEvent().complete();
         }
      }

      // If the exception is a cascaded exception, process the cascade.
      if (exception instanceof CascadingException)
      {
         Collection<? extends OpenEngineException> exceptionCascade = ((CascadingException<?>) exception).getExceptionCascade();

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.step_manager.exception_cascade", exception.getName(),
                  NameableUtils.listNames(exceptionCascade)));
         }

         for (OpenEngineException e : exceptionCascade)
         {
            eventContexts.addAll(preProcessEvent(eventProcessingContext, e, forceAsync));
         }
      }

      return eventContexts;
   }

   private EventSubscription<Step, OpenEngineEvent> matchSubscriptionToEventInHierarchy(final OpenEngineEvent event)
   {
      final boolean isException = event instanceof OpenEngineException;

      EventSubscription<Step, OpenEngineEvent> matchedSubscription;

      // Used to reset exception after upcasting.
      boolean upcasted = false;
      int tryCount = 0;
      int severity = OenSeverityLevel.SEVERITY_LEVEL_IGNORE;

      do
      {
         // Lookup up the subscription and the subscription facets associated with the event.
         if (isException)
         {
            OpenEngineException exception = (OpenEngineException) event;

            // Reset the try count and severity level after each upcast.
            if (upcasted)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.step_manager.reset_try_count_severity_level_upcast", event.getName(), tryCount,
                        severity));
               }

               exception.setTryCount(tryCount);
               exception.setSeverityLevel(severity);
            }
            tryCount = exception.getTryCount();
            severity = exception.getSeverityLevel();

            matchedSubscription = lookupExceptionSubscription(exception);
         }
         else
         {
            matchedSubscription = lookupEventSubscription(event);
         }

         // If there is no subscription for the event, try searching for a subscription after the subscription key's event type is
         // upcasted.
      } while (matchedSubscription == null && (upcasted = event.getSubscriptionKey().upcastEventClass()));

      if (log.isTraceEnabled())
      {
         log.trace("[matchedSubscription = " + matchedSubscription + "]");
      }

      return matchedSubscription;
   }

   private EventSubscription<Step, OpenEngineEvent> lookupExceptionSubscription(final OpenEngineException exception)
   {
      // Lookup up the subscription and the subscription facets associated with the event.
      EventSubscription<Step, OpenEngineEvent> subscription = lookupEventSubscription(exception);

      // If there is no subscription for the exception event, increase the severity level of the
      // subscription, reset its try count to begin at the new severity level, and look for subscriptions again.
      if (subscription == null)
      {
         int severityLevel = exception.getSeverityLevel();

         while (subscription == null && severityLevel + 1 < OenSeverityLevel.SEVERITY_LEVEL_MAX_SENTINAL)
         {
            severityLevel++;

            if (log.isTraceEnabled())
            {
               log.trace("[severityLevel = " + severityLevel + "]");
            }

            exception.setSeverityLevel(severityLevel);
            exception.setTryCount(1);

            subscription = lookupEventSubscription(exception);
         }
      }

      return subscription;
   }

   private EventSubscription<Step, OpenEngineEvent> lookupEventSubscription(final OpenEngineEvent event)
   {
      final OenEventSubscriptionRegistry subscriptionRegistry;

      if (event instanceof ChannelLevelEvent)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.step_manager.lookup_subscription.is_channel_level", event.getName(),
                  ((ChannelLevelEvent) event).getComChannel().getName()));
         }

         subscriptionRegistry = ((ChannelLevelEvent) event).getComChannel();
      }
      else if (event instanceof EndpointLevelEvent)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.step_manager.lookup_subscription.is_endpoint_level", event.getName(),
                  ((EndpointLevelEvent) event).getEndpoint().getName()));
         }

         subscriptionRegistry = ((EndpointLevelEvent) event).getEndpoint();
      }
      else if (globalSubscriptionRegistry != null)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenModelI18n.get("oen.step_manager.lookup_subscription.is_global_level", event.getName()));
         }

         subscriptionRegistry = globalSubscriptionRegistry;
      }
      else
      {
         subscriptionRegistry = null;
      }

      EventSubscription<Step, OpenEngineEvent> subscription = subscriptionRegistry != null ? subscriptionRegistry.getSubscription(event)
            : null;

      if (subscription == null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.step_manager.lookup_subscription.no_subscription", event.getName()));
         }
      }
      else if (subscription.getFacets().size() == 0)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.step_manager.lookup_subscription.no_steps", event.getName()));
         }
      }

      return subscription;
   }

   private void pushEvents(final EventProcessingContext eventProcessingContext, final StepExecutionContext stepExecutionContext,
         final List<EventContext> eventContexts)
   {
      if (stepExecutionContext != null)
      {
         stepExecutionContext.getPushedEvents().addAll(eventContexts);
      }
      else
      {
         eventProcessingContext.push(eventContexts);
      }

      if (log.isTraceEnabled())
      {
         log.trace("[stepExecutionContext = " + stepExecutionContext + "], [eventProcessingContext = " + eventProcessingContext
               + "]");
      }
   }

   private void processEvents(final EventProcessingContext eventProcessingContext) throws InterruptedException
   {
      EventContext currentEventContext;

      while ((currentEventContext = eventProcessingContext.peek()) != null)
      {
         this.currentEventContext.set(currentEventContext);
         try
         {
            if (log.isTraceEnabled())
            {
               log.trace("[eventProcessingContext = " + eventProcessingContext + "]");
               log.trace("[currentEventContext = " + currentEventContext + "]");
            }

            final OpenEngineEvent event = currentEventContext.getEvent();

            if (!currentEventContext.getPendingSteps().hasNext())
            {
               visitEventContext(eventProcessingContext, currentEventContext);

               eventProcessingContext.pop();
               event.complete();

               continue;
            }

            final StepExecutionContext stepExecutionContext = currentEventContext.getPendingSteps().next();

            String workPoolName = stepExecutionContext.getWorkPoolName();

            if (workPoolName != null)
            {
               final EventProcessingContext branchedEventProcessingContext;

               // If other event contexts are on the stack, the event context will need to be branched into a new event processing
               // context and removed from the current processing context.
               if (eventProcessingContext.getEventContextStackSize() > 1)
               {
                  branchedEventProcessingContext = new EventProcessingContext(eventProcessingContext.getExceptionHistory(),
                        currentEventContext);

                  if (log.isTraceEnabled())
                  {
                     log.trace("[branchedEventProcessingContext = " + branchedEventProcessingContext + "]");
                  }

                  // Pop the event context for current work's processing since it will continue to be processed by new work.
                  eventProcessingContext.pop();

                  // If the event is an exception, remove it from the current work's exception history if the event context was
                  // visited.
                  if (currentEventContext.isVisited() && event instanceof OpenEngineException)
                  {
                     eventProcessingContext.getExceptionHistory().removeException((OpenEngineException) event);
                  }
               }
               // The current event processing context can be used as the branch since the current event context being processed is the
               // only one.
               else
               {
                  branchedEventProcessingContext = eventProcessingContext;
               }

               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.step_manager.branching_execution", event.getName(), workPoolName));
               }

               WorkPool workPool = event.getOenContext().getWorkManager().getWorkPool(workPoolName);

               workPool.getExecutor().execute(new OenWork(event.getOenContext(), event.getLevelObject())
               {
                  @Override
                  public void doRun()
                  {
                     StepManager.this.eventProcessingContext.set(branchedEventProcessingContext);

                     try
                     {
                        executeStep(branchedEventProcessingContext, stepExecutionContext, event);
                        processEvents(branchedEventProcessingContext);
                     }
                     catch (InterruptedException ie)
                     {
                        StepManager.this.eventProcessingContext.set(null);
                        return;
                     }
                  }
               });

               // End processing now if the branched processing context was set to the current processing context. A new thread has
               // taken over processing of this context.
               if (branchedEventProcessingContext == eventProcessingContext)
               {
                  break;
               }
            }
            else
            {
               executeStep(eventProcessingContext, stepExecutionContext, event);
            }
         }
         finally
         {
            this.currentEventContext.set(null);
         }
      }
   }

   private void visitEventContext(final EventProcessingContext eventProcessingContext, final EventContext eventContext)
   {
      OpenEngineEvent event = eventContext.getEvent();

      // If this is the first visit, and the event is an exception, add it to the exception history.
      if (!eventContext.isVisited())
      {
         if (event instanceof OpenEngineException)
         {
            OpenEngineException exception = (OpenEngineException) event;

            eventProcessingContext.getExceptionHistoryRemovals().commitRemovals();

            eventProcessingContext.getExceptionHistory().addException(exception);
         }
      }

      eventContext.visit();
   }

   private void executeStep(final EventProcessingContext eventProcessingContext, final StepExecutionContext stepExecutionContext,
         final OpenEngineEvent event) throws InterruptedException
   {
      final Step step = stepExecutionContext.getStep();

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.step_manager.execute_step", event.getName(), step.getName()));
      }

      if (log.isTraceEnabled())
      {
         log.trace("[stepExecutionContext = " + stepExecutionContext + "]");
      }

      assert this.stepExecutionContext.get() == null : "Step execution context must be null.";
      this.stepExecutionContext.set(stepExecutionContext);
      try
      {
         final EventContext eventContext = eventProcessingContext.peek();

         assert eventContext.getEvent() == event;

         // If no steps are remaining to be executed following this one, go ahead and pop the event context now so that it won't be
         // popped until later if additional events are submitted and pushed onto the processing stack by the execution of the step.
         if (!eventContext.getPendingSteps().hasNext())
         {
            eventProcessingContext.pop();
         }

         visitEventContext(eventProcessingContext, eventContext);

         OpenEngineException exception = null;

         try
         {
            step.handle(event);
         }
         catch (OpenEngineException e)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.step_manager.err.execute_step_exception", event.getName(), step.getName()), e);
            }

            exception = e;
         }
         catch (RuntimeException e)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.step_manager.err.execute_step_exception", event.getName(), step.getName()), e);
            }

            exception = new OpenEngineException(e, oenContext);
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.step_manager.execute_step.done", event.getName(), step.getName()));
         }

         if (exception != null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.step_manager.process_exception", event.getName(), exception.getName()));
            }

            pushEvents(eventProcessingContext, stepExecutionContext, preProcessEvent(eventProcessingContext, exception, false));
         }

         // If the event was not thrown or re-submitted, and it has no further processing steps, it may be completed.
         if (!event.equals(exception) && !stepExecutionContext.containsPushedEvent(event)
               && !eventContext.getPendingSteps().hasNext())
         {
            event.complete();
         }
      }
      finally
      {
         // Push events onto the event processing context that were previously pushed onto the step execution context.
         this.stepExecutionContext.set(null);
         pushEvents(eventProcessingContext, null, stepExecutionContext.getPushedEvents());
      }
   }

   private void completeEvent(OpenEngineEvent event, EventSubscription<Step, OpenEngineEvent> subscription)
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.step_manager.event_complete", event.getName()));
      }

      // Get the event processing context at the time of the event's completion.
      // (Since the event could have been branched off to a different work pool.)
      final EventProcessingContext eventProcessingContext = this.eventProcessingContext.get();

      assert eventProcessingContext != null;

      if (event instanceof OpenEngineException
    		  && eventProcessingContext.getExceptionHistory().hasException((OpenEngineException) event))
      {
         eventProcessingContext.getExceptionHistoryRemovals().requestRemoval((OpenEngineException) event);
      }

      if (subscription != null && subscription.isBroadcastNotification())
      {
         if (broadcaster != null)
         {
            broadcaster.broadcastEvent(event);
         }
      }
   }

   private List<Step> getSubscriptionSteps(EventSubscription<Step, OpenEngineEvent> subscription)
   {
      final List<EventSubscriptionFacet<Step, OpenEngineEvent>> facets = subscription != null ? subscription.getFacets() : null;

      final List<Step> steps = new ArrayList<Step>(facets != null ? facets.size() : 0);
      if (facets != null)
      {
         for (EventSubscriptionFacet<Step, OpenEngineEvent> facet : facets)
         {
            steps.add(facet.getSubscriber());
         }
      }

      return steps;
   }

   @Override
   public void setEventBroadcaster(OpenEngineEventBroadcaster broadcaster)
   {
      this.broadcaster = broadcaster;
   }

   @Override
   public OenContext getOenContext()
   {
      return oenContext;
   }

   @Override
   public String getName()
   {
      return name;
   }

   public EventContext getCurrentEventContext()
   {
      return currentEventContext.get();
   }

   public List<EventContext> getCurrentEventContextStack()
   {
      EventProcessingContext eventProcessingContext = this.eventProcessingContext.get();
      if (eventProcessingContext != null)
      {
         return Collections.unmodifiableList(eventProcessingContext.eventContextStack);
      }
      else
      {
         return null;
      }
   }

   public EventProcessingContext getEventProcessingContext()
   {
      return eventProcessingContext.get();
   }

   public static class EventProcessingContext
   {
      private final ExceptionHistory exceptionHistory;

      private final ExceptionHistoryRemovals exceptionHistoryRemovals;

      private final List<EventContext> eventContextStack;

      public EventProcessingContext()
      {
         this.exceptionHistory = new ExceptionHistory();
         this.eventContextStack = new LinkedList<EventContext>();
         this.exceptionHistoryRemovals = new ExceptionHistoryRemovals(exceptionHistory);
      }

      public EventProcessingContext(ExceptionHistory exceptionHistory, EventContext eventContext)
      {
         this.exceptionHistory = exceptionHistory.branch();
         this.eventContextStack = new LinkedList<EventContext>(Collections.singletonList(eventContext));
         this.exceptionHistoryRemovals = new ExceptionHistoryRemovals(this.exceptionHistory);
      }

      public ExceptionHistory getExceptionHistory()
      {
         return exceptionHistory;
      }

      public ExceptionHistoryRemovals getExceptionHistoryRemovals()
      {
         return exceptionHistoryRemovals;
      }

      public void push(List<EventContext> eventContexts)
      {
         eventContextStack.addAll(0, eventContexts);
      }

      public EventContext peek()
      {
         return eventContextStack.size() > 0 ? eventContextStack.get(0) : null;
      }

      public EventContext pop()
      {
         return eventContextStack.size() > 0 ? eventContextStack.remove(0) : null;
      }

      public int getEventContextStackSize()
      {
         return eventContextStack.size();
      }

      public EventContext removePreviousTry(OpenEngineException exception)
      {
         for (ListIterator<EventContext> contextIt = eventContextStack.listIterator(); contextIt.hasNext();)
         {
            EventContext context = contextIt.next();

            if (context.getEvent() instanceof OpenEngineException)
            {
               OpenEngineException e = (OpenEngineException) context.getEvent();
               if (e.getTryCount() < exception.getTryCount()
                     && e.getSubscriptionKey().equalsIgnoreUpcasting(exception.getSubscriptionKey())
                     && e.compareSubscriptionProperties(exception))
               {
                  contextIt.remove();
                  return context;
               }
            }
         }

         return null;
      }

      @Override
      public String toString()
      {
         return "EventProcessingContext [exceptionHistory=" + exceptionHistory + ", exceptionHistoryRemovals="
               + exceptionHistoryRemovals + ", eventContextStack=" + eventContextStack + "]";
      }

      public static class EventContext
      {
         private final OpenEngineEvent event;

         private final List<StepExecutionContext> pendingStepsList;

         private final Iterator<StepExecutionContext> pendingSteps;

         private short visits;

         public EventContext(OpenEngineEvent event, List<StepExecutionContext> pendingSteps)
         {
            this.event = event;
            this.pendingStepsList = Collections.unmodifiableList(pendingSteps);
            this.pendingSteps = pendingStepsList.iterator();
         }

         public OpenEngineEvent getEvent()
         {
            return event;
         }

         Iterator<StepExecutionContext> getPendingSteps()
         {
            return pendingSteps;
         }

         List<StepExecutionContext> getPendingStepsList()
         {
            return pendingStepsList;
         }

         void visit()
         {
            ++visits;
         }

         boolean isVisited()
         {
            return visits > 0;
         }

         @Override
         public String toString()
         {
            return "EventContext [event=" + event + ", pendingSteps=" + pendingStepsList + ", visits=" + visits + "]";
         }

         static class StepExecutionContext
         {
            private final Step step;

            private final String workPoolName;

            private final List<EventContext> pushedEvents = new LinkedList<EventContext>();

            public StepExecutionContext(Step step, String workPoolName)
            {
               this.step = step;
               this.workPoolName = workPoolName;
            }

            Step getStep()
            {
               return step;
            }

            String getWorkPoolName()
            {
               return workPoolName;
            }

            List<EventContext> getPushedEvents()
            {
               return pushedEvents;
            }

            boolean containsPushedEvent(OpenEngineEvent event)
            {
               for (EventContext eventContext : pushedEvents)
               {
                  if (eventContext.event.equals(event))
                  {
                     return true;
                  }
               }
               return false;
            }

            @Override
            public String toString()
            {
               List<String> pushedEvents = new ArrayList<String>(this.pushedEvents.size());
               for (EventContext pushedEvent : this.pushedEvents)
               {
                  pushedEvents.add(pushedEvent.getEvent().getName());
               }

               return "StepExecutionContext [step=" + step + ", workPoolName=" + workPoolName + ", pushedEvents=" + pushedEvents
                     + "]";
            }
         }
      }
   }
}
