package com.cerner.fsi.oen.model.endpoint;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Condition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.HasDescribedProperties;
import com.cerner.fsi.oen.common.state.Disposable;
import com.cerner.fsi.oen.common.state.ErrorPropertyChangeListenerAdaptor;
import com.cerner.fsi.oen.common.state.IsModified;
import com.cerner.fsi.oen.common.state.NameableUtils;
import com.cerner.fsi.oen.common.state.SetIdentity;
import com.cerner.fsi.oen.common.state.SetName;
import com.cerner.fsi.oen.common.state.StatePropertyChangeListenerAdaptor;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.model.EndpointLevelObject;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.protocol.NullProtocol;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.subscription.EventSubscription;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;
import com.cerner.fsi.oen.subscription.SubscriptionObject;

public abstract class BaseEndpoint implements Endpoint, IsModified, Disposable, SetIdentity, SetName, HasDescribedProperties
{
   protected static final Logger log = LoggerFactory.getLogger(Endpoint.class);

   protected volatile String name;

   protected volatile String description;

   private volatile boolean init;

   private volatile boolean modified;

   private volatile boolean disposed;

   private volatile boolean error;

   private volatile Long id;

   private volatile EndpointState endpointState = EndpointState.INACTIVE;

   protected volatile EndpointProperties endpointProperties;

   protected volatile EndpointProperties activeEndpointProperties;

   private final Map<String, String> endpointMetadata = new ConcurrentHashMap<String, String>();

   private volatile boolean isDedicated = true;

   private volatile boolean isExclusionary;

   private final OenLock endpointLock = new OenLock(this);

   private final Condition inactivatingCondition = endpointLock.newCondition();

   private final Condition inactivatedCondition = endpointLock.newCondition();

   private final Set<ComChannel> registeredComChannels = Collections.synchronizedSet(new HashSet<ComChannel>(1));

   private OenEventSubscriptionRegistry subscriptionRegistry;

   protected final EndpointLevelErrorNotifier endpointLevelErrorNotifier;

   protected volatile ConnectionAdapter<?> connectionAdapter;

   protected volatile Connector connector;

   protected volatile Protocol protocol;

   protected volatile Protocol activeProtocol;

   private final OenContext oenContext;

   private final boolean isSource = this instanceof SourceEndpoint;

   private final boolean isDestination = this instanceof DestinationEndpoint;

   protected final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);

   public BaseEndpoint(OenContext oenContext)
   {
      this.oenContext = oenContext;

      endpointLevelErrorNotifier = new EndpointLevelErrorNotifierImpl(this);
      endpointProperties = initEndpointProperties();
   }

   protected abstract EndpointProperties initEndpointProperties();

   public void init() throws Exception
   {
      endpointLock.lock();
      try
      {
         if (isDisposed())
         {
            throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.is_disposed", name));
         }
         if (name == null)
         {
            throw new NullPointerException(OenModelI18n.get("oen.endpoint.err.init.no_name"));
         }
         if (connectionAdapter == null)
         {
            throw new NullPointerException(OenModelI18n.get("oen.endpoint.err.init.no_connection_adapter", name));
         }

         connectionAdapter.init();

         connector = initConnector();
         assert connector != null
               && ((isSource && connector instanceof SourceConnector) || (isDestination && connector instanceof DestinationConnector)) : "Connector was illegally instantiated.";

         doInit();

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.endpoint.init.success", name));
         }

         if (log.isTraceEnabled())
         {
            log.trace("[endpoint = " + this + "]");
         }

         init = true;
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   protected abstract Connector initConnector();

   protected abstract void doInit();

   public boolean isInit()
   {
      return init;
   }

   @Override
   public void register(ComChannel channel)
   {
      endpointLock.lock();
      try
      {
         assertState(true);

         if (registeredComChannels.contains(channel))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.endpoint.err.register.already_registered", name, channel.getName()));
            }

            return;
         }

         if (isDedicated && registeredComChannels.size() > 0)
         {
            throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.register.is_dedicated", name, channel.getName(),
                  registeredComChannels.iterator().next().getName()));
         }

         registeredComChannels.add(channel);

         if (log.isInfoEnabled())
         {
            log.info(OenModelI18n.get("oen.endpoint.register.success", name, channel.getName()));
         }

         if (log.isTraceEnabled())
         {
            log.trace("[registeredChannels = " + registeredComChannels + "]");
         }

         propertyChangeSupport.fireIndexedPropertyChange("registeredComChannels", registeredComChannels.size() - 1, null, channel);

         if (!channel.getEndpoints().contains(this))
         {
            channel.addEndpoint(this);
         }
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public void unregister(ComChannel channel)
   {
      endpointLock.lock();
      try
      {
         assertState(true);

         if (!registeredComChannels.contains(channel))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.endpoint.err.unregister.not_registered", name, channel.getName()));
            }

            return;
         }

         registeredComChannels.remove(channel);

         if (log.isInfoEnabled())
         {
            log.info(OenModelI18n.get("oen.endpoint.unregister.success", name, channel.getName()));
         }

         if (log.isTraceEnabled())
         {
            log.trace("[registeredChannels = " + registeredComChannels + "]");
         }

         propertyChangeSupport.fireIndexedPropertyChange("registeredComChannels", registeredComChannels.size() + 1, channel, null);

         if (channel.getEndpoints().contains(this))
         {
            channel.removeEndpoint(this);
         }
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public void activate() throws InterruptedException
   {
      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.endpoint.activate", name));
      }

      endpointLock.lock();
      try
      {
         assertState(false);

         assert connectionAdapter != null : "Connection adapter must have been set before endpoint could be initialized.";

         if (!isInactive())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.endpoint.err.activate.is_active", name));
            }

            return;
         }

         if (getRegisteredComChannels().size() == 0)
         {
            throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.activate.no_registered_channels, name"));
         }

         activeProtocol = getProtocol().clone();

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.endpoint.activate.protocol", name, protocol.getClass().getSimpleName()));
         }

         if (log.isTraceEnabled())
         {
            log.trace("[activeProtocol = " + activeProtocol + "]");
         }

         activeEndpointProperties = initActiveEndpointProperties();

         if (log.isTraceEnabled())
         {
            log.trace("[activeEndpointProperties = " + activeEndpointProperties + "]");
         }

         doActivate();

         changeState(EndpointState.ACTIVE);

         connector.activate();

         if (log.isInfoEnabled())
         {
            log.info(OenModelI18n.get("oen.endpoint.activate.success", name));
         }
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   private EndpointProperties initActiveEndpointProperties()
   {
      assert endpointLock.isHeldByCurrentThread() : "Calling thread must hold the endpoint lock.";

      EndpointProperties props = getEndpointProperties().clone();

      if (props.isAcknowledgmentDriven())
      {
         if (connectionAdapter.getConnectionAdapterProfile().acknowledgable())
         {
            initAckNackProperties(props, getActiveProtocol());
         }
         else
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.endpoint.err.activate.not_ackable", getName(), connectionAdapter.getName()));
            }

            props.setAcknowledgmentDriven(false);
            props.setAcknowledgment(null);
            props.setAcknowledgmentTimeout(INT_VALUE_NOT_SET);
         }
      }

      return props;
   }

   protected abstract void initAckNackProperties(EndpointProperties props, Protocol activeProtocol);

   protected abstract void doActivate();

   private Protocol createDefaultProtocol()
   {
      Protocol defaultProtocol = null;

      if (connectionAdapter != null)
      {
         final Class<? extends Protocol> defaultProtocolClass = connectionAdapter.getConnectionAdapterProfile().defaultProtocol();

         if (defaultProtocolClass != null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.endpoint.default_protocol", name, defaultProtocolClass.getSimpleName()));
            }

            try
            {
               defaultProtocol = defaultProtocolClass.newInstance();
            }
            catch (Exception e)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenModelI18n.get("oen.endpoint.err.default_protocol", name, defaultProtocolClass.getSimpleName()), e);
               }
            }
         }
      }

      if (defaultProtocol == null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.endpoint.default_protocol", name, NullProtocol.class.getSimpleName()));
         }

         defaultProtocol = new NullProtocol();
      }

      return defaultProtocol;
   }

   @Override
   public void inactivate() throws InterruptedException
   {
      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.endpoint.inactivate", name));
      }

      final ConnectionAdapter<?> connectionAdapter;

      endpointLock.lock();
      try
      {
         if (isDisposed())
         {
            return;
         }

         assertState(false);

         connectionAdapter = this.connectionAdapter;

         assert connectionAdapter != null : "Connection adapter must have been set before endpoint could be initialized.";

         if (!isActive())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.endpoint.err.inactivate.not_active", name));
            }

            return;
         }

         changeState(EndpointState.INACTIVATING);

         inactivatingCondition.signalAll();

         doInactivate();
      }
      finally
      {
         endpointLock.unlock();
      }

      connector.inactivate();

      endpointLock.lock();
      try
      {
         // TODO pause until connection adapter fully inactivated?

         activeEndpointProperties = null;

         changeState(EndpointState.INACTIVE);

         inactivatedCondition.signalAll();

         if (log.isInfoEnabled())
         {
            log.info(OenModelI18n.get("oen.endpoint.inactivate.success", name));
         }
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   protected abstract void doInactivate() throws InterruptedException;

   @Override
   public String getName()
   {
      return name;
   }

   @Override
   public void setName(String name)
   {
      endpointLock.lock();
      try
      {
         if (this.name != null)
         {
            throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.set_name", this.name, name));
         }
         this.name = name;
      }
      finally
      {
         endpointLock.unlock();
      }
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
      endpointLock.lock();
      try
      {
         if (this.id != null && !isDisposed())
         {
            throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.set_id", name, this.id, id));
         }
         this.id = id;
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public boolean isModified()
   {
      endpointLock.lock();
      try
      {
         return modified || (connectionAdapter == null ? false : ((IsModified) connectionAdapter).isModified());
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public void setModified(boolean modified)
   {
      endpointLock.lock();
      try
      {
         this.modified = modified;

         if (connectionAdapter != null)
         {
            ((IsModified) connectionAdapter).setModified(modified);
         }
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public boolean isDedicated()
   {
      return isDedicated;
   }

   public void setDedicated(boolean isDedicated)
   {
      endpointLock.lock();
      try
      {
         if (isActive())
         {
            throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.is_active", name));
         }

         if (connectionAdapter != null)
         {
            if (!isDedicated && connectionAdapter.getConnectionAdapterProfile().dedicated())
            {
               throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.set_dedicated.dedicated_connection_adapter",
                     name, connectionAdapter.getName()));
            }
         }

         this.isDedicated = isDedicated;
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public boolean isExclusionary()
   {
      return isExclusionary;
   }

   public void setExclusionary(boolean isExclusionary)
   {
      endpointLock.lock();
      try
      {
         if (isActive())
         {
            throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.is_active", name));
         }

         if (connectionAdapter != null)
         {
            if (!isExclusionary && connectionAdapter.getConnectionAdapterProfile().exclusionary())
            {
               throw new IllegalStateException(OenModelI18n.get(
                     "oen.endpoint.err.set_exclusionary.exclusionary_connection_adapter", name, connectionAdapter.getName()));
            }
         }

         this.isExclusionary = isExclusionary;
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public EndpointProperties getEndpointProperties()
   {
      endpointLock.lock();
      try
      {
         return this.endpointProperties.clone();
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public void setEndpointProperties(EndpointProperties endpointProperties)
   {
      endpointLock.lock();
      try
      {
         if (endpointProperties != null && !endpointProperties.equals(this.endpointProperties))
         {
            this.endpointProperties = endpointProperties.clone();
            modified = true;

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.endpoint.properties_modified", name, endpointProperties));
            }
         }
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public boolean isAcknowledgmentDriven()
   {
      return getDescriptor().isAcknowledgmentDriven();
   }

   @Override
   public String getAcknowledgment()
   {
      return getDescriptor().getAcknowledgment();
   }

   @Override
   public String getNegativeAcknowledgment()
   {
      return getDescriptor().getNegativeAcknowledgment();
   }

   @Override
   public long getAcknowledgmentTimeout()
   {
      return getDescriptor().getAcknowledgmentTimeout();
   }

   @Override
   public boolean isAuditSendsEnabled()
   {
      return getDescriptor().isAuditSendsEnabled();
   }

   @Override
   public boolean isAuditReceivesEnabled()
   {
      return getDescriptor().isAuditReceivesEnabled();
   }

   protected EndpointDescriptor getDescriptor()
   {
      return activeEndpointProperties != null ? activeEndpointProperties : endpointProperties;
   }

   @Override
   public DescribedProperties getDescribedProperties()
   {
      return getEndpointProperties();
   }

   @Override
   public Map<String, String> getEndpointMetadata()
   {
      return endpointMetadata;
   }

   @Override
   public EndpointState getState()
   {
      return endpointState;
   }

   @Override
   public boolean isActive()
   {
      return endpointState.active;
   }

   @Override
   public boolean isInactivating()
   {
      return endpointState.equals(EndpointState.INACTIVATING);
   }

   @Override
   public boolean isInactive()
   {
      return endpointState.equals(EndpointState.INACTIVE);
   }

   @Override
   public boolean isError()
   {
      return error;
   }

   private void setError(boolean error)
   {
      assert endpointLock.isHeldByCurrentThread() : "Calling thread must hold the endpoint lock.";

      // Not changing the error state.
      if (this.error == error)
      {
         return;
      }

      if (log.isDebugEnabled())
      {
         log.debug(error ? OenModelI18n.get("oen.endpoint.is_error", getName()) : OenModelI18n.get("oen.endpoint.not_error",
               getName()));
      }

      propertyChangeSupport.firePropertyChange(new PropertyChangeEvent(this, "error", this.error, this.error = error));
   }

   @Override
   public void dispose()
   {
      endpointLock.lock();
      try
      {
         if (isDisposed())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.endpoint.err.is_disposed", getName()));
            }

            return;
         }

         assertState(true);

         for (ComChannel channel : registeredComChannels)
         {
            unregister(channel);
         }

         for (EventSubscription<Step, OpenEngineEvent> subscription : getSubscriptionRegistry().getAllSubscriptions(false))
         {
            unsubscribe(subscription);
         }

         doDispose();

         clear();

         this.disposed = true;
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   protected abstract void doDispose();

   @Override
   public boolean isDisposed()
   {
      return disposed;
   }

   @Override
   public Set<ComChannel> getRegisteredComChannels()
   {
      endpointLock.lock();
      try
      {
         return new HashSet<ComChannel>(registeredComChannels);
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public ConnectionAdapter<?> getConnectionAdapter()
   {
      return connectionAdapter;
   }

   public void setConnectionAdapter(ConnectionAdapter<?> connectionAdapter)
   {
      endpointLock.lock();
      try
      {
         if (isActive())
         {
            throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.is_active", name));
         }
         if (isInit())
         {
            throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.is_init", name));
         }
         if (isDisposed())
         {
            throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.is_disposed", name));
         }

         if (connectionAdapter == null)
         {
            throw new NullPointerException("connectionAdapter");
         }

         if (connectionAdapter.getEndpoint() != null && connectionAdapter.getEndpoint() != this)
         {
            throw new IllegalStateException(OenModelI18n.get(
                  "oen.endpoint.err.set_connection_adapter.connection_adapter_has_endpoint", name, connectionAdapter.getName(),
                  connectionAdapter.getEndpoint().getName()));
         }

         if (!isDedicated && connectionAdapter.getConnectionAdapterProfile().dedicated())
         {
            throw new IllegalStateException(OenModelI18n.get(
                  "oen.endpoint.err.set_connection_adapter.dedicated_connection_adapter", name, connectionAdapter.getName()));
         }

         if (!isExclusionary && connectionAdapter.getConnectionAdapterProfile().exclusionary())
         {
            throw new IllegalStateException(OenModelI18n.get(
                  "oen.endpoint.err.set_connection_adapter.exclusionary_connection_adapter", name, connectionAdapter.getName()));
         }

         this.connectionAdapter = connectionAdapter;

         ((IsModified) connectionAdapter).setModified(isModified());
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public Protocol getActiveProtocol()
   {
      Protocol activeProtocol = this.activeProtocol;
      return activeProtocol != null ? activeProtocol.clone() : getProtocol().clone();
   }

   @Override
   public Protocol getProtocol()
   {
      endpointLock.lock();
      try
      {
         if (protocol == null)
         {
            protocol = createDefaultProtocol();
         }
         return protocol.clone();
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public void setProtocol(Protocol protocol)
   {
      endpointLock.lock();
      try
      {
         boolean modified = false;

         if (protocol != null)
         {
            if (!protocol.equals(this.protocol))
            {
               this.protocol = protocol.clone();
               modified = true;
            }
         }
         else
         {
            this.protocol = null;
            modified = true;
         }

         if (modified)
         {
            this.modified = modified;

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.endpoint.protocol_modified", name));
            }

            if (log.isTraceEnabled())
            {
               log.trace("[protocol = " + protocol + "]");
            }
         }
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public OenContext getOenContext()
   {
      return oenContext;
   }

   @Override
   public boolean isSource()
   {
      return isSource;
   }

   @Override
   public boolean isDestination()
   {
      return isDestination;
   }

   @Override
   public EndpointLevelErrorNotifier getErrorNotifier()
   {
      return endpointLevelErrorNotifier;
   }

   @Override
   public OenLock getLock()
   {
      return endpointLock;
   }

   @Override
   public boolean pauseUntilInactivating(final long timeout) throws InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.endpoint.pause_until_inactivating", name, timeout));
      }

      return new LockThreadPauser(endpointLock, inactivatingCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isInactivating() || isInactive();
         }
      }.pause(timeout);
   }

   @Override
   public boolean pauseUntilInactive(final long timeout) throws InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.endpoint.pause_until_inactive", name, timeout));
      }

      return new LockThreadPauser(endpointLock, inactivatedCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isInactive();
         }
      }.pause(timeout);
   }

   private void changeState(EndpointState newState)
   {
      assert endpointLock.isHeldByCurrentThread() : "Calling thread must hold the endpoint lock.";

      EndpointState oldState = endpointState;

      assert oldState != newState : "Cannot change to a new state that is the same as the old state.";

      endpointState = newState;

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.endpoint.state_change", getName(),
               OenModelI18n.get("oen.endpoint.state." + oldState.name()), OenModelI18n.get("oen.endpoint.state." + newState.name())));
      }

      propertyChangeSupport.firePropertyChange(new PropertyChangeEvent(this, "state", oldState, newState));
   }

   private void assertState(boolean assertInactive)
   {
      assert endpointLock.isHeldByCurrentThread() : "Calling thread must hold the endpoint lock.";

      if (assertInactive && isActive())
      {
         throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.is_active", name));
      }
      if (!isInit())
      {
         throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.not_init", name));
      }
      if (isDisposed())
      {
         throw new IllegalStateException(OenModelI18n.get("oen.endpoint.err.is_disposed", name));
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
      boolean success;

      endpointLock.lock();
      try
      {
         assertState(true);

         success = getSubscriptionRegistry().subscribe(subscription);

         if (success)
         {
            modified = true;
         }
      }
      finally
      {
         endpointLock.unlock();
      }

      return success;
   }

   @Override
   public boolean subscribe(EventSubscriptionFacet<Step, OpenEngineEvent> facet, boolean insert)
   {
      boolean success;

      endpointLock.lock();
      try
      {
         assertState(true);

         success = getSubscriptionRegistry().subscribe(facet, insert);

         if (success)
         {
            modified = true;
         }
      }
      finally
      {
         endpointLock.unlock();
      }

      return success;
   }

   @Override
   public boolean unsubscribe(SubscriptionObject<Step, OpenEngineEvent> subscription)
   {
      boolean success;

      endpointLock.lock();
      try
      {
         assertState(true);

         success = getSubscriptionRegistry().unsubscribe(subscription);

         if (success)
         {
            modified = true;
         }
      }
      finally
      {
         endpointLock.unlock();
      }

      return success;
   }

   @Override
   public Collection<EventSubscription<Step, OpenEngineEvent>> getAllSubscriptions(boolean includeParents)
   {
      return getSubscriptionRegistry().getAllSubscriptions(includeParents);
   }

   @Override
   public EventSubscription<Step, OpenEngineEvent> getSubscription(OpenEngineEvent event)
   {
      return getSubscriptionRegistry().getSubscription(event);
   }

   @Override
   public Class<? extends OpenEngineEvent> getEventClass()
   {
      return getSubscriptionRegistry().getEventClass();
   }

   @Override
   public void clear()
   {
      clearSubscriptions();
   }

   @Override
   public void clearSubscriptions()
   {
      if (subscriptionRegistry != null)
      {
         subscriptionRegistry.clear();
      }
   }

   private OenEventSubscriptionRegistry getSubscriptionRegistry()
   {
      endpointLock.lock();
      try
      {
         if (subscriptionRegistry == null)
         {
            subscriptionRegistry = oenContext.getSubscriptionRegistryFactory().createEventSubscriptionRegistry(
                  EndpointLevelEvent.class, this);
         }
         return subscriptionRegistry;
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   public void addPropertyChangeListener(String propertyName, PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.addPropertyChangeListener(propertyName, propertyChangeListener);
   }

   public void removePropertyChangeListener(String propertyName, PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.removePropertyChangeListener(propertyName, propertyChangeListener);
   }

   @Override
   public void addPropertyChangeListener(PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.addPropertyChangeListener(propertyChangeListener);
   }

   @Override
   public void removePropertyChangeListener(PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.removePropertyChangeListener(propertyChangeListener);
   }

   @Override
   public void addStateChangeListener(StateChangeListener<EndpointState> stateChangeListener)
   {
      propertyChangeSupport.addPropertyChangeListener(new StatePropertyChangeListenerAdaptor<EndpointState>(stateChangeListener));
   }

   @Override
   public void removeStateChangeListener(StateChangeListener<EndpointState> stateChangeListener)
   {
      propertyChangeSupport.removePropertyChangeListener(new StatePropertyChangeListenerAdaptor<EndpointState>(stateChangeListener));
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

      if (obj instanceof Endpoint)
      {
         BaseEndpoint that = (BaseEndpoint) obj;
         if (name != null)
         {
            return name.equals(that.name);
         }
      }

      return false;
   }

   @Override
   public int hashCode()
   {
      return 17 + name != null ? name.hashCode() : 0;
   }

   @Override
   public String toString()
   {
      return "Endpoint [name=" + name + ", description=" + description + ", init=" + init + ", modified=" + modified
            + ", disposed=" + disposed + ", error=" + error + ", id=" + id + ", endpointState=" + endpointState
            + ", endpointProperties=" + endpointProperties + ", activeEndpointProperties=" + activeEndpointProperties
            + ", endpointMetadata=" + endpointMetadata + ", isDedicated=" + isDedicated + ", isExclusionary=" + isExclusionary
            + ", endpointLock=" + endpointLock + ", registeredChannels=" + NameableUtils.listNames(registeredComChannels)
            + ", subscriptionRegistry=" + subscriptionRegistry + ", connectionAdapter=" + connectionAdapter + ", protocol="
            + protocol + ", activeProtocol=" + activeProtocol + ", oenContext=" + oenContext.getName() + ", isSource=" + isSource
            + ", isDestination=" + isDestination + "]";
   }

   private static class EndpointLevelErrorNotifierImpl implements EndpointLevelErrorNotifier
   {
      private final BaseEndpoint endpoint;

      private final Set<EndpointLevelObject> errorSources = Collections.synchronizedSet(new HashSet<EndpointLevelObject>());

      EndpointLevelErrorNotifierImpl(BaseEndpoint endpoint)
      {
         this.endpoint = endpoint;
      }

      @Override
      public void notifyError(EndpointLevelObject source)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.endpoint.notify_error", endpoint.getName(), source.getName()));
         }

         endpoint.endpointLock.lock();
         try
         {
            errorSources.add(source);

            if (log.isTraceEnabled())
            {
               log.trace("[errorSources = " + NameableUtils.listNames(errorSources) + "]");
            }

            if (errorSources.size() > 0)
            {
               endpoint.setError(true);
            }
         }
         finally
         {
            endpoint.endpointLock.unlock();
         }
      }

      @Override
      public void notifyErrorRecovery(EndpointLevelObject source)
      {
         endpoint.endpointLock.lock();
         try
         {
            if (errorSources.remove(source))
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.endpoint.notify_error_recovery", endpoint.getName(), source.getName()));
               }

               if (log.isTraceEnabled())
               {
                  log.trace("[errorSources = " + errorSources + "]");
               }

               if (errorSources.size() == 0)
               {
                  endpoint.setError(false);
               }
            }
         }
         finally
         {
            endpoint.endpointLock.unlock();
         }
      }

      @Override
      public Set<EndpointLevelObject> getErrorSources()
      {
         return Collections.unmodifiableSet(errorSources);
      }
   }
}
