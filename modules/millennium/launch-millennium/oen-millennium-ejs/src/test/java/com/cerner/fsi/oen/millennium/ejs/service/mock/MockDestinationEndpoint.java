///**
// * 
// */
//package com.cerner.fsi.oen.millennium.ejs.service.mock;
//
//import java.beans.PropertyChangeListener;
//import java.util.Collection;
//import java.util.Map;
//import java.util.Set;
//
//import org.junit.Assert;
//
//import com.cerner.fsi.oen.common.lock.OenLock;
//import com.cerner.fsi.oen.model.comchannel.ComChannel;
//import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
//import com.cerner.fsi.oen.model.connection.ConnectionProperties;
//import com.cerner.fsi.oen.model.context.OenContext;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpointProperties;
//import com.cerner.fsi.oen.model.endpoint.EndpointProperties;
//import com.cerner.fsi.oen.model.event.OpenEngineEvent;
//import com.cerner.fsi.oen.model.message.FlowMessageContext;
//import com.cerner.fsi.oen.model.message.MessageNotSentException;
//import com.cerner.fsi.oen.model.message.SendException;
//import com.cerner.fsi.oen.model.protocol.Protocol;
//import com.cerner.fsi.oen.model.step.Step;
//import com.cerner.fsi.oen.subscription.EventSubscription;
//import com.cerner.fsi.oen.subscription.SubscriptionObject;
//import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;
//
///**
// * @author SS6485
// */
//public class MockDestinationEndpoint implements DestinationEndpoint
//{
//   private final ConnectionAdapter<ConnectionProperties> connectionAdapter;
//   private final String name;
//   private final String description;
//   private final long id;
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#register(com.cerner.fsi.oen.model.comchannel.ComChannel)
//    */
//   @Override
//   public void register(ComChannel channel)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#unregister(com.cerner.fsi.oen.model.comchannel.ComChannel)
//    */
//   @Override
//   public void unregister(ComChannel channel)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#activate()
//    */
//   @Override
//   public void activate() throws InterruptedException
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#inactivate()
//    */
//   @Override
//   public void inactivate() throws InterruptedException
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#setEndpointProperties(com.cerner.fsi.oen.model.endpoint.EndpointProperties)
//    */
//   @Override
//   public void setEndpointProperties(EndpointProperties endpointProperties)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#getEndpointMetadata()
//    */
//   @Override
//   public Map<String, String> getEndpointMetadata()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#isActive()
//    */
//   @Override
//   public boolean isActive()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#isInactivating()
//    */
//   @Override
//   public boolean isInactivating()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#isInactive()
//    */
//   @Override
//   public boolean isInactive()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#getRegisteredComChannels()
//    */
//   @Override
//   public Set<ComChannel> getRegisteredComChannels()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#getActiveProtocol()
//    */
//   @Override
//   public Protocol getActiveProtocol()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#getProtocol()
//    */
//   @Override
//   public Protocol getProtocol()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#setProtocol(com.cerner.fsi.oen.model.protocol.Protocol)
//    */
//   @Override
//   public void setProtocol(Protocol protocol)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#getConnectionAdapter()
//    */
//   @Override
//   public ConnectionAdapter<?> getConnectionAdapter()
//   {
//      return this.connectionAdapter;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#getErrorNotifier()
//    */
//   @Override
//   public EndpointLevelErrorNotifier getErrorNotifier()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#getLock()
//    */
//   @Override
//   public OenLock getLock()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#pauseUntilInactivating(long)
//    */
//   @Override
//   public boolean pauseUntilInactivating(long timeout) throws InterruptedException
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#pauseUntilInactive(long)
//    */
//   @Override
//   public boolean pauseUntilInactive(long timeout) throws InterruptedException
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#addPropertyChangeListener(java.beans.PropertyChangeListener)
//    */
//   @Override
//   public void addPropertyChangeListener(PropertyChangeListener listener)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.Endpoint#removePropertyChangeListener(java.beans.PropertyChangeListener)
//    */
//   @Override
//   public void removePropertyChangeListener(PropertyChangeListener listener)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.EndpointDescriptor#isAcknowledgmentDriven()
//    */
//   @Override
//   public boolean isAcknowledgmentDriven()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.EndpointDescriptor#getAcknowledgment()
//    */
//   @Override
//   public String getAcknowledgment()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.EndpointDescriptor#getNegativeAcknowledgment()
//    */
//   @Override
//   public String getNegativeAcknowledgment()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.EndpointDescriptor#getAcknowledgmentTimeout()
//    */
//   @Override
//   public long getAcknowledgmentTimeout()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.EndpointDescriptor#isAuditSendsEnabled()
//    */
//   @Override
//   public boolean isAuditSendsEnabled()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.EndpointDescriptor#isAuditReceivesEnabled()
//    */
//   @Override
//   public boolean isAuditReceivesEnabled()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.EndpointReference#isSource()
//    */
//   @Override
//   public boolean isSource()
//   {
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.EndpointReference#isDestination()
//    */
//   @Override
//   public boolean isDestination()
//   {
//      return true;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.EndpointReference#isDedicated()
//    */
//   @Override
//   public boolean isDedicated()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.EndpointReference#isExclusionary()
//    */
//   @Override
//   public boolean isExclusionary()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Nameable#getName()
//    */
//   @Override
//   public String getName()
//   {
//      return this.name;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContextual#getOenContext()
//    */
//   @Override
//   public OenContext getOenContext()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry#isSubscribable(com.cerner.fsi.oen.subscription.SubscriptionObject)
//    */
//   @Override
//   public boolean isSubscribable(SubscriptionObject<Step, OpenEngineEvent> subscription)
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry#subscribe(com.cerner.fsi.oen.subscription.SubscriptionObject)
//    */
//   @Override
//   public boolean subscribe(SubscriptionObject<Step, OpenEngineEvent> subscription)
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry#boolean subscribe(EventSubscriptionFacet<Step, OpenEngineEvent> facet, boolean insert)
//    */
//   @Override
//   public boolean subscribe(EventSubscriptionFacet<Step, OpenEngineEvent> facet, boolean insert)
//   {
//      Assert.fail();
//      return false;
//   }
//   
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry#unsubscribe(com.cerner.fsi.oen.subscription.SubscriptionObject)   
//    */
//   @Override
//   public boolean unsubscribe(SubscriptionObject<Step, OpenEngineEvent> subscription)
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry#getAllSubscriptions(boolean)
//    */
//   @Override
//   public Collection<EventSubscription<Step, OpenEngineEvent>> getAllSubscriptions(boolean includeParents)
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry#getSubscription(com.cerner.fsi.oen.model.event.OpenEngineEvent)
//    */
//   @Override
//   public EventSubscription<Step, OpenEngineEvent> getSubscription(OpenEngineEvent event)
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry#getEventClass()
//    */
//   @Override
//   public Class<? extends OpenEngineEvent> getEventClass()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry#clear()
//    */
//   @Override
//   public void clear()
//   {
//      Assert.fail();
//   }
//   
//   @Override
//   public void clearSubscriptions()
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Describable#getDescription()
//    */
//   @Override
//   public String getDescription()
//   {
//      return this.description;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Identifiable#getId()
//    */
//   @Override
//   public Long getId()
//   {
//      return this.id;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Stateful#getState()
//    */
//   @Override
//   public EndpointState getState()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Stateful#addStateChangeListener(com.cerner.fsi.oen.common.state.Stateful.StateChangeListener)
//    */
//   @Override
//   public void addStateChangeListener(
//         com.cerner.fsi.oen.common.state.Stateful.StateChangeListener<EndpointState> stateChangeListener)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Stateful#removeStateChangeListener(com.cerner.fsi.oen.common.state.Stateful.StateChangeListener)
//    */
//   @Override
//   public void removeStateChangeListener(
//         com.cerner.fsi.oen.common.state.Stateful.StateChangeListener<EndpointState> stateChangeListener)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Errorable#isError()
//    */
//   @Override
//   public boolean isError()
//   {
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Errorable#addErrorChangeListener(com.cerner.fsi.oen.common.state.Errorable.ErrorChangeListener)
//    */
//   @Override
//   public void addErrorChangeListener(ErrorChangeListener errorChangeListener)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Errorable#removeErrorChangeListener(com.cerner.fsi.oen.common.state.Errorable.ErrorChangeListener)
//    */
//   @Override
//   public void removeErrorChangeListener(ErrorChangeListener errorChangeListener)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.DestinationEndpoint#getActiveSendingCount()
//    */
//   @Override
//   public int getActiveSendingCount()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.DestinationEndpoint#getLastSentTimestamp()
//    */
//   @Override
//   public long getLastSentTimestamp()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.DestinationEndpoint#send(com.cerner.fsi.oen.model.message.FlowMessageContext)
//    */
//   @Override
//   public void send(FlowMessageContext messageContext) throws SendException, MessageNotSentException, InterruptedException
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.endpoint.DestinationEndpoint#getEndpointProperties()
//    */
//   @Override
//   public DestinationEndpointProperties getEndpointProperties()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   public MockDestinationEndpoint(ConnectionAdapter<ConnectionProperties> connectionAdapter, String name, String description,
//         long id)
//   {
//      super();
//      this.connectionAdapter = connectionAdapter;
//      this.name = name;
//      this.description = description;
//      this.id = id;
//   }
//}
