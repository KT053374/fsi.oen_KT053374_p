package com.cerner.fsi.oen.model.comchannel;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.locks.Condition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.state.Disposable;
import com.cerner.fsi.oen.common.state.ErrorPropertyChangeListenerAdaptor;
import com.cerner.fsi.oen.common.state.IsModified;
import com.cerner.fsi.oen.common.state.NameableUtils;
import com.cerner.fsi.oen.common.state.SetIdentity;
import com.cerner.fsi.oen.common.state.SetName;
import com.cerner.fsi.oen.common.state.StatePropertyChangeListenerAdaptor;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint.EndpointState;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageProcessor;
import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.subscription.EventSubscription;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;
import com.cerner.fsi.oen.subscription.SubscriptionObject;

public class ComChannelImpl implements ComChannel, IsModified, Disposable, SetIdentity, SetName
{
   private static final Logger log = LoggerFactory.getLogger(ComChannel.class);

   private volatile Long id;

   private volatile String name;

   private volatile String description;

   private volatile String type;

   private volatile String template;

   private volatile boolean modified;

   private volatile boolean disposed;

   private volatile ChannelState channelState = ChannelState.CLOSED;

   private volatile boolean autoStart;

   private volatile int activeEndpointCount;

   private volatile int errorEndpointCount;

   private volatile ComChannelProperties comChannelProperties = new ComChannelPropertiesImpl();

   private volatile ComChannelProperties activeComChannelProperties;

   private volatile Set<SourceEndpoint> sourceEndpoints = new LinkedHashSet<SourceEndpoint>();

   private volatile Set<DestinationEndpoint> destinationEndpoints = new LinkedHashSet<DestinationEndpoint>();

   private volatile MessageProcessor messageProcessor;

   private volatile Router<?> router;

   private final OenContext oenContext;

   private volatile OenEventSubscriptionRegistry subscriptionRegistry;

   private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);

   private final OenLock channelLock = new OenLock(this);

   private final Condition openCondition = channelLock.newCondition();

   private final Condition closingCondition = channelLock.newCondition();

   private final Condition closedCondition = channelLock.newCondition();

   public ComChannelImpl(OenContext oenContext)
   {
      this.oenContext = oenContext;
   }

   @Override
   public void open() throws InterruptedException
   {
      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.comchannel.open", name));
      }

      channelLock.lock();
      try
      {
         assertState(false);

         if (isActive())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.comchannel.err.is_open", name));
            }

            return;
         }

         changeState(ChannelState.OPENING);

         activeComChannelProperties = comChannelProperties.clone();

         if (log.isTraceEnabled())
         {
            log.trace("[activeComChannelProperties = " + activeComChannelProperties + "]");
         }
      }
      finally
      {
         channelLock.unlock();
      }

      final Set<DestinationEndpoint> destinationEndpoints = getDestinationEndpoints();

      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.comchannel.activating_destination_endpoints", name,
               NameableUtils.listNames(destinationEndpoints)));
      }

      activateEndpoints(destinationEndpoints);

      channelLock.lock();
      try
      {
         if (router != null)
         {
            router.activate();
         }

         messageProcessor = oenContext.getDefaultMessageProcessorFactory().create(this);
         messageProcessor.start();
      }
      finally
      {
         channelLock.unlock();
      }

      final Set<SourceEndpoint> sourceEndpoints = getSourceEndpoints();

      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.comchannel.activating_source_endpoints", name, NameableUtils.listNames(sourceEndpoints)));
      }

      activateEndpoints(sourceEndpoints);

      channelLock.lock();
      try
      {
         changeState(ChannelState.OPEN);

         openCondition.signalAll();
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.comchannel.open.success", name));
      }

      oenContext.getStepManager().submitEvent(new ComChannelOpenedEvent(this));
   }

   private void activateEndpoints(Collection<? extends Endpoint> endpoints) throws InterruptedException
   {
      for (Endpoint endpoint : endpoints)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenModelI18n.get("oen.comchannel.registering", name, endpoint));
         }

         OenLock endpointLock = endpoint.getLock();
         endpointLock.lock();
         try
         {
            if (!endpoint.getRegisteredComChannels().contains(this))
            {
               throw new IllegalArgumentException(OenModelI18n.get("oen.comchannel.err.endpoint_not_registered", name,
                     endpoint.getName()));
            }

            endpoint.addStateChangeListener(new ComChannelEndpointStateChangeListener(this));
            endpoint.addErrorChangeListener(new ComChannelEndpointErrorChangeListener(this));

            if (!endpoint.isActive())
            {
               endpoint.activate();
            }
            else
            {
               channelLock.lock();
               try
               {
                  if (log.isDebugEnabled())
                  {
                     log.debug("[activeEndpointCount = " + (activeEndpointCount + 1) + "]");
                  }

                  activeEndpointCount++;
               }
               finally
               {
                  channelLock.unlock();
               }
            }
         }
         finally
         {
            endpointLock.unlock();
         }
      }
   }

   @Override
   public void close() throws InterruptedException
   {
      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.comchannel.close", name));
      }

      channelLock.lock();
      try
      {
         if (isDisposed())
         {
            return;
         }

         assertState(false);

         if (!isActive())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.comchannel.err.not_active", name));
            }

            return;
         }

         if (isOpening())
         {
            pauseUntilOpen(-1);
         }

         changeState(ChannelState.CLOSING);

         closingCondition.signalAll();
      }
      finally
      {
         channelLock.unlock();
      }

      final Set<SourceEndpoint> sourceEndpoints = getSourceEndpoints();

      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.comchannel.inactivating_source_endpoints", name, NameableUtils.listNames(sourceEndpoints)));
      }

      SharedSourceEndpointException sharedSourceEndpointException = null;
      try
      {
         inactivateEndpoints(sourceEndpoints, true);
      }
      catch (SharedSourceEndpointException e)
      {
         sharedSourceEndpointException = e;
      }

      channelLock.lock();
      try
      {
         if (sharedSourceEndpointException != null)
         {
            // Revert to open state.
            changeState(ChannelState.OPEN);

            openCondition.signalAll();

            throw sharedSourceEndpointException;
         }

         messageProcessor.stop();

         if (router != null)
         {
            router.inactivate();
         }
      }
      finally
      {
         channelLock.unlock();
      }

      final Set<DestinationEndpoint> destinationEndpoints = getDestinationEndpoints();

      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.comchannel.inactivating_destination_endpoints", name,
               NameableUtils.listNames(destinationEndpoints)));
      }

      inactivateEndpoints(destinationEndpoints, false);

      channelLock.lock();
      try
      {
         activeComChannelProperties = null;

         changeState(ChannelState.CLOSED);

         closedCondition.signalAll();
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.comchannel.close.success", name));
      }

      oenContext.getStepManager().submitEvent(new ComChannelClosedEvent(this));
   }

   private void inactivateEndpoints(final Collection<? extends Endpoint> endpoints, final boolean isSource)
         throws SharedSourceEndpointException, InterruptedException
   {
      if (isSource)
      {
         for (Endpoint endpoint : endpoints)
         {
            // An endpoint that is being used by multiple comserver channels must be explicitly
            // inactivated before the channel can be closed. This is to prevent any unexpected
            // behavior from occurring around message dispatches; e.g. the endpoint only dispatching
            // a newly received message to one channel but not another.
            if (endpoint.isActive() && endpoint.getRegisteredComChannels().size() > 1)
            {
               throw new SharedSourceEndpointException(OenModelI18n.get("oen.comchannel.err.shared_source_endpoint", name,
                     endpoint.getName()));
            }
         }
      }

      for (Endpoint endpoint : endpoints)
      {
         if (endpoint.isActive() && endpoint.getRegisteredComChannels().size() == 1)
         {
            try
            {
               endpoint.inactivate();
            }
            catch (InterruptedException e)
            {
               Thread.currentThread().interrupt();
               return;
            }
         }
      }
   }

   @Override
   public void process(FlowMessageContext messageContext) throws InterruptedException
   {
      MessageProcessor messageProcessor;
      channelLock.lock();
      try
      {
         assertState(false);

         messageProcessor = this.messageProcessor;
      }
      finally
      {
         channelLock.unlock();
      }

      if (messageProcessor != null)
      {
         messageProcessor.submit(messageContext);
      }
   }

   @Override
   public void addEndpoint(Endpoint endpoint)
   {
      channelLock.lock();
      try
      {
         assertState(true);

         if (endpoint.isSource())
         {
            addEndpoint((SourceEndpoint) endpoint, sourceEndpoints);
         }
         if (endpoint.isDestination())
         {
            addEndpoint((DestinationEndpoint) endpoint, destinationEndpoints);
         }
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public void addEndpoint(SourceEndpoint endpoint)
   {
      channelLock.lock();
      try
      {
         assertState(true);

         addEndpoint(endpoint, sourceEndpoints);
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.comchannel.add_source_endpoint.success", name, endpoint.getName()));
      }
   }

   @Override
   public void addEndpoint(DestinationEndpoint endpoint)
   {
      channelLock.lock();
      try
      {
         assertState(true);

         addEndpoint(endpoint, destinationEndpoints);
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.comchannel.add_destination_endpoint.success", name, endpoint.getName()));
      }
   }

   private <E extends Endpoint> void addEndpoint(E endpoint, Set<E> endpoints)
   {
      assert channelLock.isHeldByCurrentThread() : "Calling thread must hold the channel lock.";

      if (endpoint.getName() == null)
      {
         throw new NullPointerException(OenModelI18n.get("oen.comchannel.err.no_endpoint_name"));
      }

      if (endpoints.contains(endpoint))
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.comchannel.err.endpoint_already_added", name, endpoint.getName()));
         }

         return;
      }

      endpoints.add(endpoint);

      modified = true;
   }

   @Override
   public void removeEndpoint(SourceEndpoint endpoint)
   {
      channelLock.lock();
      try
      {
         assertState(true);

         removeEndpoint(endpoint, true);
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.comchannel.remove_source_endpoint.success", name, endpoint.getName()));
      }
   }

   @Override
   public void removeEndpoint(DestinationEndpoint endpoint)
   {
      channelLock.lock();
      try
      {
         assertState(true);

         removeEndpoint(endpoint, false);
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.comchannel.remove_destination_endpoint.success", name, endpoint.getName()));
      }
   }

   @Override
   public void removeEndpoint(Endpoint endpoint)
   {
      channelLock.lock();
      try
      {
         assertState(true);

         if (sourceEndpoints.contains(endpoint))
         {
            removeEndpoint((SourceEndpoint) endpoint);
         }

         if (destinationEndpoints.contains(endpoint))
         {
            removeEndpoint((DestinationEndpoint) endpoint);
         }
      }
      finally
      {
         channelLock.unlock();
      }
   }

   private <E extends Endpoint> void removeEndpoint(E endpoint, boolean isSource)
   {
      assert channelLock.isHeldByCurrentThread() : "Calling thread must hold the channel lock.";

      assertState(true);

      if (endpoint.getName() == null)
      {
         throw new NullPointerException(OenModelI18n.get("oen.comchannel.err.no_endpoint_name"));
      }

      Set<? extends Endpoint> endpoints = isSource ? sourceEndpoints : destinationEndpoints;

      if (!endpoints.contains(endpoint))
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.comchannel.err.endpoint_already_removed", name, endpoint.getName()));
         }

         return;
      }

      endpoints.remove(endpoint);

      modified = true;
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
   public String getType()
   {
      return type;
   }

   public void setType(String type)
   {
      this.type = type;
   }

   @Override
   public String getTemplate()
   {
      return template;
   }

   public void setTemplate(String template)
   {
      this.template = template;
   }

   @Override
   public boolean isAutoStart()
   {
      return autoStart;
   }

   public void setAutoStart(boolean autoStart)
   {
      this.autoStart = autoStart;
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
   public ComChannelProperties getComChannelProperties()
   {
      channelLock.lock();
      try
      {
         return comChannelProperties.clone();
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public void setComChannelProperties(ComChannelProperties comChannelProperties)
   {
      channelLock.lock();
      try
      {
         if (comChannelProperties != null && !comChannelProperties.equals(this.comChannelProperties))
         {
            this.comChannelProperties = comChannelProperties.clone();
            modified = true;

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.comchannel.properties_modified", name, comChannelProperties));
            }
         }
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public int getMaxWaitingMessages()
   {
      return getDescriptor().getMaxWaitingMessages();
   }

   @Override
   public int getMaxActiveMessages()
   {
      return getDescriptor().getMaxActiveMessages();
   }

   @Override
   public long getTransactionTimeout()
   {
      return getDescriptor().getTransactionTimeout();
   }
   
   /**
    * Gets the EnableMessageThrottle flag for the comserver
    */
   @Override
   public boolean isEnableMessageThrottle()
   {
      return getDescriptor().isEnableMessageThrottle();
   }

   private ComChannelDescriptor getDescriptor()
   {
      return activeComChannelProperties != null ? activeComChannelProperties : comChannelProperties;
   }

   @Override
   public boolean isError()
   {
      return errorEndpointCount > 0;
   }

   @Override
   public ChannelState getState()
   {
      return channelState;
   }

   @Override
   public boolean isOpening()
   {
      return channelState.equals(ChannelState.OPENING);
   }

   @Override
   public boolean isOpen()
   {
      return channelState.equals(ChannelState.OPEN);
   }

   @Override
   public boolean isPartiallyOpened()
   {
      return channelState.equals(ChannelState.PARTIAL_OPEN);
   }

   @Override
   public boolean isClosing()
   {
      return channelState.equals(ChannelState.CLOSING);
   }

   @Override
   public boolean isClosed()
   {
      return channelState.equals(ChannelState.CLOSED);
   }

   @Override
   public boolean isActive()
   {
      return channelState.active;
   }

   @Override
   public int getSubmittedMessagesCount()
   {
      final MessageProcessor messageProcessor = this.messageProcessor;
      return messageProcessor == null ? 0 : messageProcessor.getSubmittedMessagesCount();
   }

   @Override
   public int getActiveMessagesCount()
   {
      final MessageProcessor messageProcessor = this.messageProcessor;
      return messageProcessor == null ? 0 : messageProcessor.getActiveMessagesCount();
   }

   @Override
   public int getProcessedMessagesCount()
   {
      final MessageProcessor messageProcessor = this.messageProcessor;
      return messageProcessor == null ? 0 : messageProcessor.getProcessedMessagesCount();
   }

   @Override
   public long getLastSubmittedMessageTime()
   {
      final MessageProcessor messageProcessor = this.messageProcessor;
      return messageProcessor == null ? INT_VALUE_UNDEFINED : messageProcessor.getLastSubmittedMessageTime();
   }

   @Override
   public long getLastProcessedMessageTime()
   {
      final MessageProcessor messageProcessor = this.messageProcessor;
      return messageProcessor == null ? INT_VALUE_UNDEFINED : messageProcessor.getLastProcessedMessageTime();
   }

   @Override
   public Set<SourceEndpoint> getSourceEndpoints()
   {
      channelLock.lock();
      try
      {
         return Collections.unmodifiableSet(sourceEndpoints);
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public Set<DestinationEndpoint> getDestinationEndpoints()
   {
      channelLock.lock();
      try
      {
         return Collections.unmodifiableSet(destinationEndpoints);
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public Set<Endpoint> getEndpoints()
   {
      channelLock.lock();
      try
      {
         Set<Endpoint> allEndpoints = new HashSet<Endpoint>(sourceEndpoints.size() + destinationEndpoints.size());
         allEndpoints.addAll(sourceEndpoints);
         allEndpoints.addAll(destinationEndpoints);

         return Collections.unmodifiableSet(allEndpoints);
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public Router<?> getRouter()
   {
      return router;
   }

   public void setRouter(Router<?> router)
   {
      channelLock.lock();
      try
      {
         this.router = router;
         if (router != null && name != null)
         {
            if (!equals(router.getComChannel()))
            {
               throw new IllegalArgumentException();
            }
         }
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public OenContext getOenContext()
   {
      return oenContext;
   }

   @Override
   public boolean isModified()
   {
      return modified;
   }

   @Override
   public void setModified(boolean modified)
   {
      this.modified = modified;
   }

   @Override
   public void clear()
   {
      clearSubscriptions();
      sourceEndpoints.clear();
      destinationEndpoints.clear();
   }

   @Override
   public void clearSubscriptions()
   {
      if (subscriptionRegistry != null)
      {
         subscriptionRegistry.clear();
      }
   }

   @Override
   public void dispose()
   {
      channelLock.lock();
      try
      {
         if (isDisposed())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.comchannel.err.is_disposed", getName()));
            }

            return;
         }

         assertState(true);

         for (EventSubscription<Step, OpenEngineEvent> subscription : getSubscriptionRegistry().getAllSubscriptions(false))
         {
            unsubscribe(subscription);
         }

         clear();

         this.disposed = true;
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public boolean isDisposed()
   {
      return disposed;
   }

   @Override
   public OenLock getLock()
   {
      return channelLock;
   }

   @Override
   public boolean pauseUntilOpen(long timeout) throws InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.comchannel.pause_until_open", name, timeout));
      }

      return new LockThreadPauser(channelLock, openCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isOpen() || isPartiallyOpened();
         }
      }.pause(timeout);
   }

   @Override
   public boolean pauseUntilClosing(long timeout) throws InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.comchannel.pause_until_closing", name, timeout));
      }

      return new LockThreadPauser(channelLock, closingCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isClosing() || isClosed();
         }
      }.pause(timeout);
   }

   @Override
   public boolean pauseUntilClosed(long timeout) throws InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.comchannel.pause_until_closed", name, timeout));
      }

      return new LockThreadPauser(channelLock, closingCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isClosed();
         }
      }.pause(timeout);
   }

   private void changeState(ChannelState newState)
   {
      assert channelLock.isHeldByCurrentThread() : "Calling thread must hold the channel lock.";

      ChannelState oldState = channelState;

      assert oldState != newState : "Cannot change to a new state that is the same as the old state.";

      channelState = newState;

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.comchannel.state_change", getName(),
               OenModelI18n.get("oen.comchannel.state." + oldState.name()),
               OenModelI18n.get("oen.comchannel.state." + newState.name())));
      }

      propertyChangeSupport.firePropertyChange(new PropertyChangeEvent(this, "state", oldState, newState));
   }

   private void assertState(boolean assertInactive)
   {
      assert channelLock.isHeldByCurrentThread() : "Calling thread must hold the channel lock.";

      if (assertInactive && isActive())
      {
         throw new IllegalStateException(OenModelI18n.get("oen.comchannel.err.is_active", name));
      }
      if (isDisposed())
      {
         throw new IllegalStateException(OenModelI18n.get("oen.comchannel.err.is_disposed", name));
      }
   }

   @Override
   public boolean isSubscribable(SubscriptionObject<Step, OpenEngineEvent> subscription)
   {
      return getSubscriptionRegistry().isSubscribable(subscription);
   }

   @Override
   public boolean subscribe(SubscriptionObject<Step, OpenEngineEvent> subscription)
   {
      channelLock.lock();
      try
      {
         assertState(true);

         boolean success = getSubscriptionRegistry().subscribe(subscription);

         if (success)
         {
            modified = true;
         }

         return success;
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public boolean subscribe(EventSubscriptionFacet<Step, OpenEngineEvent> facet, boolean insert)
   {
      channelLock.lock();
      try
      {
         assertState(true);

         boolean success = getSubscriptionRegistry().subscribe(facet, insert);

         if (success)
         {
            modified = true;
         }

         return success;
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public boolean unsubscribe(SubscriptionObject<Step, OpenEngineEvent> subscription)
   {
      channelLock.lock();
      try
      {
         assertState(true);

         boolean success = getSubscriptionRegistry().unsubscribe(subscription);

         if (success)
         {
            modified = true;
         }

         return success;
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public EventSubscription<Step, OpenEngineEvent> getSubscription(OpenEngineEvent event)
   {
      return getSubscriptionRegistry().getSubscription(event);
   }

   @Override
   public Collection<EventSubscription<Step, OpenEngineEvent>> getAllSubscriptions(boolean includeParents)
   {
      return getSubscriptionRegistry().getAllSubscriptions(includeParents);
   }

   @Override
   public Class<? extends OpenEngineEvent> getEventClass()
   {
      return getSubscriptionRegistry().getEventClass();
   }

   private synchronized OenEventSubscriptionRegistry getSubscriptionRegistry()
   {
      if (subscriptionRegistry == null)
      {
         subscriptionRegistry = oenContext.getSubscriptionRegistryFactory().createEventSubscriptionRegistry(
               ChannelLevelEvent.class, this);
      }

      return subscriptionRegistry;
   }

   public void addPropertyChangeListener(PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.addPropertyChangeListener(propertyChangeListener);
   }

   public void removePropertyChangeListener(PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.removePropertyChangeListener(propertyChangeListener);
   }

   @Override
   public void addStateChangeListener(StateChangeListener<ChannelState> stateChangeListener)
   {
      propertyChangeSupport.addPropertyChangeListener(new StatePropertyChangeListenerAdaptor<ChannelState>(stateChangeListener));
   }

   @Override
   public void removeStateChangeListener(StateChangeListener<ChannelState> stateChangeListener)
   {
      propertyChangeSupport.removePropertyChangeListener(new StatePropertyChangeListenerAdaptor<ChannelState>(stateChangeListener));
   }

   @Override
   public void addErrorChangeListener(ErrorChangeListener errorChangeListener)
   {
      propertyChangeSupport.addPropertyChangeListener(new ErrorPropertyChangeListenerAdaptor(errorChangeListener));
   }

   @Override
   public void removeErrorChangeListener(ErrorChangeListener errorChangeListener)
   {
      propertyChangeSupport.removePropertyChangeListener(new ErrorPropertyChangeListenerAdaptor(errorChangeListener));
   }

   @Override
   public boolean equals(Object obj)
   {
      if (obj == this)
      {
         return true;
      }

      if (obj instanceof ComChannel)
      {
         ComChannel that = (ComChannel) obj;
         return name.equals(that.getName());
      }

      return false;
   }

   @Override
   public int hashCode()
   {
      return 17 + name != null ? name.hashCode() : null;
   }

   @Override
   public String toString()
   {
      return "ComChannel [id=" + id + ", name=" + name + ", description=" + description + ", type=" + type + ", isModified="
            + modified + ", isDisposed=" + disposed + ", channelState=" + channelState + ", autoStart=" + autoStart
            + ", activeEndpointCount=" + activeEndpointCount + ", errorEndpointCount=" + errorEndpointCount
            + ", comChannelProperties=" + comChannelProperties + ", activeComChannelProperties=" + activeComChannelProperties
            + ", sourceEndpoints=" + sourceEndpoints + ", destinationEndpoints=" + destinationEndpoints + ", messageProcessor="
            + messageProcessor + ", router=" + router + ", oenContext=" + oenContext.getName() + ", channelLock=" + channelLock
            + "]";
   }

   private static class ComChannelEndpointStateChangeListener implements StateChangeListener<EndpointState>
   {
      private final ComChannelImpl channel;

      ComChannelEndpointStateChangeListener(ComChannelImpl channel)
      {
         this.channel = channel;
      }

      @Override
      public void stateChanged(StateChangeEvent<EndpointState> stateChangeEvent)
      {
         if (EndpointState.ACTIVE.equals(stateChangeEvent.getNewState()))
         {
            channel.channelLock.lock();
            try
            {
               if (log.isDebugEnabled())
               {
                  log.debug("[activeEndpointCount = " + (channel.activeEndpointCount + 1) + "]");
               }

               ++channel.activeEndpointCount;

               if (channel.channelState.equals(ChannelState.PARTIAL_OPEN)
                     && (channel.activeEndpointCount == (channel.sourceEndpoints.size() + channel.destinationEndpoints.size())))
               {
                  channel.changeState(ChannelState.OPEN);
               }
            }
            finally
            {
               channel.channelLock.unlock();
            }
         }
         else if (EndpointState.INACTIVE.equals(stateChangeEvent.getNewState()))
         {
            channel.channelLock.lock();
            try
            {
               if (log.isDebugEnabled())
               {
                  log.debug("[activeEndpointCount = " + (channel.activeEndpointCount - 1) + "]");
               }

               --channel.activeEndpointCount;

               if (channel.channelState.equals(ChannelState.OPEN))
               {
                  channel.changeState(ChannelState.PARTIAL_OPEN);
               }
            }
            finally
            {
               channel.channelLock.unlock();
            }
         }
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = 1;
         result = prime * result + ((channel == null) ? 0 : channel.hashCode());
         return result;
      }

      @Override
      public boolean equals(Object obj)
      {
         if (this == obj)
         {
            return true;
         }
         if (obj == null)
         {
            return false;
         }
         if (!(obj instanceof ComChannelEndpointStateChangeListener))
         {
            return false;
         }
         ComChannelEndpointStateChangeListener other = (ComChannelEndpointStateChangeListener) obj;
         if (channel == null)
         {
            if (other.channel != null)
            {
               return false;
            }
         }
         else if (!channel.equals(other.channel))
         {
            return false;
         }
         return true;
      }
   }

   private static class ComChannelEndpointErrorChangeListener implements ErrorChangeListener
   {
      private final ComChannelImpl channel;

      ComChannelEndpointErrorChangeListener(ComChannelImpl channel)
      {
         this.channel = channel;
      }

      @Override
      public void errorChanged(ErrorChangeEvent errorChangeEvent)
      {
         if (errorChangeEvent.isError())
         {
            channel.channelLock.lock();
            try
            {
               ++channel.errorEndpointCount;

               if (log.isTraceEnabled())
               {
                  log.trace("[errorEndpointCount = " + channel.errorEndpointCount + "]");
               }
            }
            finally
            {
               channel.channelLock.unlock();
            }
         }
         else
         {
            channel.channelLock.lock();
            try
            {
               --channel.errorEndpointCount;

               if (log.isTraceEnabled())
               {
                  log.trace("[errorEndpointCount = " + channel.errorEndpointCount + "]");
               }
            }
            finally
            {
               channel.channelLock.unlock();
            }
         }
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = 1;
         result = prime * result + ((channel == null) ? 0 : channel.hashCode());
         return result;
      }

      @Override
      public boolean equals(Object obj)
      {
         if (this == obj)
         {
            return true;
         }
         if (obj == null)
         {
            return false;
         }
         if (!(obj instanceof ComChannelEndpointErrorChangeListener))
         {
            return false;
         }
         ComChannelEndpointErrorChangeListener other = (ComChannelEndpointErrorChangeListener) obj;
         if (channel == null)
         {
            if (other.channel != null)
            {
               return false;
            }
         }
         else if (!channel.equals(other.channel))
         {
            return false;
         }
         return true;
      }
   }

   private class SharedSourceEndpointException extends IllegalStateException
   {
      private static final long serialVersionUID = -9179155647537466863L;

      public SharedSourceEndpointException(String s)
      {
         super(s);
      }
   }
}
