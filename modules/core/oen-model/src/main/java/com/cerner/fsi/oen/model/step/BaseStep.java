package com.cerner.fsi.oen.model.step;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.common.property.DescribedProperties.Properties;
import com.cerner.fsi.oen.common.state.Disposable;
import com.cerner.fsi.oen.common.state.IsModified;
import com.cerner.fsi.oen.common.state.SetIdentity;
import com.cerner.fsi.oen.common.state.SetName;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.OenModuleBoundary;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.ConnectionLevelEvent;
import com.cerner.fsi.oen.model.event.ConversationLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.GeneralChannelLevelException;
import com.cerner.fsi.oen.model.event.GeneralConnectionLevelException;
import com.cerner.fsi.oen.model.event.GeneralConversationLevelException;
import com.cerner.fsi.oen.model.event.GeneralEndpointLevelException;
import com.cerner.fsi.oen.model.event.GeneralMessageLevelException;
import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.subscription.SubscribableEvent.SubscriptionKey;

@Properties(describeAll = false)
public abstract class BaseStep implements Step, IsModified, Disposable, SetIdentity, SetName
{
   private static final Logger log = LoggerFactory.getLogger(Step.class);

   private volatile String name;

   private volatile String description;

   private volatile Long id;

   private volatile boolean isModified;

   private volatile boolean isDisposed;

   private final AtomicInteger handledEventsCount = new AtomicInteger(0);

   private final Collection<SubscriptionKey> registeredSubscriptions = new LinkedList<SubscriptionKey>();

   private Class<?>[] handledEventTypes;

   public BaseStep()
   {
   }

   public BaseStep(String name)
   {
      this.name = name;
   }

   @Override
   public Class<?>[] getHandledEventTypes()
   {
      if (handledEventTypes == null)
      {
         HandledEventTypes types = getClass().getAnnotation(HandledEventTypes.class);
         handledEventTypes = types == null ? new Class<?>[0] : types.value();
      }

      return handledEventTypes;
   }

   @Override
   public void handle(final OpenEngineEvent event) throws OpenEngineException, InterruptedException
   {
      try
      {
         OenModuleBoundary.execute(new Callable<Object>()
         {
            @Override
            public Object call() throws OpenEngineException, InterruptedException
            {
               handle0(event);
               return null;
            }
         }, getClass().getClassLoader());
      }
      catch (OpenEngineException e)
      {
         throw e;
      }
      catch (InterruptedException e)
      {
         throw e;
      }
      catch (Exception e)
      {
         throw createOpenEngineException(event, e);
      }
   }

   private void handle0(final OpenEngineEvent event) throws OpenEngineException, InterruptedException
   {
      try
      {
         if (event instanceof ProcessLevelEvent)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.step.handle.as_process_level", event.getSubscriptionKey(), event.getClass()
                     .getName(), getName(), getClass().getName()));
            }

            handleEvent((ProcessLevelEvent) event);
         }
         else if (event instanceof MessageLevelEvent)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.step.handle.as_message_level", event.getSubscriptionKey(), event.getClass()
                     .getName(), getName(), getClass().getName()));
            }

            handleEvent((MessageLevelEvent) event);
         }
         else if (event instanceof ConversationLevelEvent)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.step.handle.as_conversation_level", event.getSubscriptionKey(), event.getClass()
                     .getName(), getName(), getClass().getName()));
            }

            handleEvent((ConversationLevelEvent) event);
         }
         else if (event instanceof ConnectionLevelEvent)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.step.handle.as_connection_level", event.getSubscriptionKey(), event.getClass()
                     .getName(), getName(), getClass().getName()));
            }

            handleEvent((ConnectionLevelEvent) event);
         }
         else if (event instanceof EndpointLevelEvent)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.step.handle.as_endpoint_level", event.getSubscriptionKey(), event.getClass()
                     .getName(), getName(), getClass().getName()));
            }

            handleEvent((EndpointLevelEvent) event);
         }
         else if (event instanceof ChannelLevelEvent)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.step.handle.as_channel_level", event.getSubscriptionKey(), event.getClass()
                     .getName(), getName(), getClass().getName()));
            }

            handleEvent((ChannelLevelEvent) event);
         }
         else if (event instanceof OpenEngineException)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.step.handle.as_exception", event.getSubscriptionKey(), event.getClass().getName(),
                     getName(), getClass().getName()));
            }

            handleEvent((OpenEngineException) event);
         }
         else
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.step.handle.as_base_event", event.getSubscriptionKey(), event.getClass().getName(),
                     getName(), getClass().getName()));
            }

            handleEvent(event);
         }
      }
      finally
      {
         int handledEventsCount = BaseStep.this.handledEventsCount.incrementAndGet();

         if (log.isTraceEnabled())
         {
            log.trace("[handledEventsCount = " + handledEventsCount + "]");
         }
      }
   }

   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      handleEvent((ChannelLevelEvent) event);
   }

   protected void handleEvent(ChannelLevelEvent event) throws OpenEngineException, InterruptedException
   {
      if (event instanceof OpenEngineException)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.step.handle.as_exception", event.getSubscriptionKey(), event.getClass().getName(),
                  getName(), getClass().getName()));
         }

         handleEvent((OpenEngineException) event);
      }
      else
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.step.handle.as_base_event", event.getSubscriptionKey(), event.getClass().getName(),
                  getName(), getClass().getName()));
         }

         handleEvent((OpenEngineEvent) event);
      }
   }

   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      handleEvent((ConversationLevelEvent) event);
   }

   protected void handleEvent(ConversationLevelEvent event) throws OpenEngineException, InterruptedException
   {
      handleEvent((ConnectionLevelEvent) event);
   }

   protected void handleEvent(ConnectionLevelEvent event) throws OpenEngineException, InterruptedException
   {
      handleEvent((EndpointLevelEvent) event);
   }

   protected void handleEvent(EndpointLevelEvent event) throws OpenEngineException, InterruptedException
   {
      if (event instanceof OpenEngineException)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.step.handle.as_exception", event.getSubscriptionKey(), event.getClass().getName(),
                  getName(), getClass().getName()));
         }

         handleEvent((OpenEngineException) event);
      }
      else
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.step.handle.as_base_event", event.getSubscriptionKey(), event.getClass().getName(),
                  getName(), getClass().getName()));
         }

         handleEvent((OpenEngineEvent) event);
      }
   }

   protected void handleEvent(OpenEngineException event) throws OpenEngineException, InterruptedException
   {
      handleEvent((OpenEngineEvent) event);
   }

   protected void handleEvent(OpenEngineEvent event) throws OpenEngineException, InterruptedException
   {
      throw new UnsupportedOperationException();
   }

   private OpenEngineException createOpenEngineException(OpenEngineEvent event, Exception exception)
   {
      assert !(exception instanceof OpenEngineException) : "Only non-OpenEngineException's are to be wrapped with OpenEngineException.";

      final OpenEngineException openEngineException;

      if (event instanceof ProcessLevelEvent)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.step.handle.err.as_process_level", event.getSubscriptionKey(), event.getClass()
                  .getName(), getName(), getClass().getName(), exception.getClass().getName()));
         }

         openEngineException = new GeneralProcessLevelException(exception, ((ProcessLevelEvent) event).getMessageContext());
      }
      else if (event instanceof MessageLevelEvent)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.step.handle.err.as_message_level", event.getSubscriptionKey(), event.getClass()
                  .getName(), getName(), getClass().getName(), exception.getClass().getName()));
         }

         openEngineException = new GeneralMessageLevelException(exception, ((MessageLevelEvent) event).getMessageContext());
      }
      else if (event instanceof ConversationLevelEvent)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.step.handle.err.as_conversation_level", event.getSubscriptionKey(), event.getClass()
                  .getName(), getName(), getClass().getName(), exception.getClass().getName()));
         }

         openEngineException = new GeneralConversationLevelException(exception, ((ConversationLevelEvent) event).getConversation());
      }
      else if (event instanceof ConnectionLevelEvent)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.step.handle.err.as_connection_level", event.getSubscriptionKey(), event.getClass()
                  .getName(), getName(), getClass().getName(), exception.getClass().getName()));
         }

         openEngineException = new GeneralConnectionLevelException(exception, ((ConnectionLevelEvent) event).getConnection());
      }
      else if (event instanceof EndpointLevelEvent)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.step.handle.err.as_endpoint_level", event.getSubscriptionKey(), event.getClass()
                  .getName(), getName(), getClass().getName(), exception.getClass().getName()));
         }

         openEngineException = new GeneralEndpointLevelException(exception, ((EndpointLevelEvent) event).getEndpoint());
      }
      else if (event instanceof ChannelLevelEvent)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.step.handle.err.as_channel_level", event.getSubscriptionKey(), event.getClass()
                  .getName(), getName(), getClass().getName(), exception.getClass().getName()));
         }

         openEngineException = new GeneralChannelLevelException(exception, ((ChannelLevelEvent) event).getComChannel());
      }
      else
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.step.handle.err.as_exception", event.getSubscriptionKey(), event.getClass().getName(),
                  getName(), getClass().getName(), exception.getClass().getName()));
         }

         openEngineException = new OpenEngineException(exception, event.getOenContext());
      }

      return openEngineException;
   }

   @Override
   public synchronized void registerSubscription(SubscriptionKey subscriptionKey)
   {
      if (isDisposed)
      {
         throw new IllegalStateException(OenCommonI18n.get("oen.step.err.register_subscription.is_disposed", name));
      }

      registeredSubscriptions.add(subscriptionKey);
   }

   @Override
   public synchronized void unregisterSubscription(SubscriptionKey subscriptionKey)
   {
      registeredSubscriptions.remove(subscriptionKey);
   }

   @Override
   public synchronized int subscriptionCount()
   {
      return registeredSubscriptions.size();
   }

   @Override
   public String getName()
   {
      return name;
   }

   @Override
   public void setName(String name)
   {
      this.name = name;
   }

   @Override
   public String getDescription()
   {
      return description;
   }

   public void setDescription(String description)
   {
      this.description = description;
   }

   @Override
   public Long getId()
   {
      return id;
   }

   @Override
   public void setId(Long id)
   {
      this.id = id;
   }

   public StepManager getStepManager(OpenEngineEvent event)
   {
      return event.getOenContext().getStepManager();
   }

   @Override
   public boolean isModified()
   {
      return isModified;
   }

   @Override
   public void setModified(boolean isModified)
   {
      this.isModified = isModified;
   }

   @Override
   public boolean isDisposed()
   {
      return isDisposed;
   }

   @Override
   public synchronized void dispose()
   {
      if (subscriptionCount() > 0)
      {
         throw new IllegalStateException(OenCommonI18n.get("oen.step.err.dispose.has_subscriptions", name, subscriptionCount()));
      }

      this.isDisposed = true;
   }

   @Override
   public int getHandledEventsCount()
   {
      return handledEventsCount.get();
   }

   @Override
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public Set<String> getDirtyProperties(MappingRule... mappingRules)
   {
      return DirtyPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public String toString()
   {
      return getName();
   }
}
