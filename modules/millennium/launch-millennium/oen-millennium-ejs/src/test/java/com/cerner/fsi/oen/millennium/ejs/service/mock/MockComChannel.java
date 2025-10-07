///**
// * 
// */
//package com.cerner.fsi.oen.millennium.ejs.service.mock;
//
//import java.util.Collection;
//import java.util.Set;
//
//import org.junit.Assert;
//
//import com.cerner.fsi.oen.common.lock.OenLock;
//import com.cerner.fsi.oen.model.comchannel.ComChannel;
//import com.cerner.fsi.oen.model.comchannel.ComChannelProperties;
//import com.cerner.fsi.oen.model.context.OenContext;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
//import com.cerner.fsi.oen.model.endpoint.Endpoint;
//import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
//import com.cerner.fsi.oen.model.event.OpenEngineEvent;
//import com.cerner.fsi.oen.model.message.FlowMessageContext;
//import com.cerner.fsi.oen.model.router.Router;
//import com.cerner.fsi.oen.model.step.Step;
//import com.cerner.fsi.oen.subscription.EventSubscription;
//import com.cerner.fsi.oen.subscription.SubscriptionObject;
//import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;
//
///**
// * @author SS6485
// */
//public class MockComChannel implements ComChannel
//{
//   private final String name;
//   private final String description;
//   private final long id;
//   private final OenContext context;
//   private final Set<SourceEndpoint> sourceEndpoints;
//   private final Set<DestinationEndpoint> destinationEndpoints;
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
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannelDescriptor#getMaxWaitingMessages()
//    */
//   @Override
//   public int getMaxWaitingMessages()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannelDescriptor#getMaxActiveMessages()
//    */
//   @Override
//   public int getMaxActiveMessages()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannelDescriptor#getTransactionTimeout()
//    */
//   @Override
//   public long getTransactionTimeout()
//   {
//      Assert.fail();
//      return 0;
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
//      return this.context;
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
//   public ChannelState getState()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Stateful#addStateChangeListener(com.cerner.fsi.oen.common.state.Stateful.StateChangeListener)
//    */
//   @Override
//   public void addStateChangeListener(com.cerner.fsi.oen.common.state.Stateful.StateChangeListener<ChannelState> stateChangeListener)
//   {
//      Assert.fail();
//
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Stateful#removeStateChangeListener(com.cerner.fsi.oen.common.state.Stateful.StateChangeListener)
//    */
//   @Override
//   public void removeStateChangeListener(
//         com.cerner.fsi.oen.common.state.Stateful.StateChangeListener<ChannelState> stateChangeListener)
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
//      // TODO Auto-generated method stub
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
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#open()
//    */
//   @Override
//   public void open() throws InterruptedException
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#close()
//    */
//   @Override
//   public void close() throws InterruptedException
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#process(com.cerner.fsi.oen.model.message.FlowMessageContext)
//    */
//   @Override
//   public void process(FlowMessageContext messageContext) throws InterruptedException
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#addEndpoint(com.cerner.fsi.oen.model.endpoint.Endpoint)
//    */
//   @Override
//   public void addEndpoint(Endpoint endpoint)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#addEndpoint(com.cerner.fsi.oen.model.endpoint.SourceEndpoint)
//    */
//   @Override
//   public void addEndpoint(SourceEndpoint endpoint)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#addEndpoint(com.cerner.fsi.oen.model.endpoint.DestinationEndpoint)
//    */
//   @Override
//   public void addEndpoint(DestinationEndpoint endpoint)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#removeEndpoint(com.cerner.fsi.oen.model.endpoint.Endpoint)
//    */
//   @Override
//   public void removeEndpoint(Endpoint endpoint)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#removeEndpoint(com.cerner.fsi.oen.model.endpoint.SourceEndpoint)
//    */
//   @Override
//   public void removeEndpoint(SourceEndpoint endpoint)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#removeEndpoint(com.cerner.fsi.oen.model.endpoint.DestinationEndpoint)
//    */
//   @Override
//   public void removeEndpoint(DestinationEndpoint endpoint)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getEndpoints()
//    */
//   @Override
//   public Set<Endpoint> getEndpoints()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getSourceEndpoints()
//    */
//   @Override
//   public Set<SourceEndpoint> getSourceEndpoints()
//   {
//      return this.sourceEndpoints;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getDestinationEndpoints()
//    */
//   @Override
//   public Set<DestinationEndpoint> getDestinationEndpoints()
//   {
//      // TODO Auto-generated method stub
//      return this.destinationEndpoints;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#isOpen()
//    */
//   @Override
//   public boolean isOpen()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#isOpening()
//    */
//   @Override
//   public boolean isOpening()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#isPartiallyOpened()
//    */
//   @Override
//   public boolean isPartiallyOpened()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#isClosing()
//    */
//   @Override
//   public boolean isClosing()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#isClosed()
//    */
//   @Override
//   public boolean isClosed()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#isActive()
//    */
//   @Override
//   public boolean isActive()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getType()
//    */
//   @Override
//   public String getType()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getTemplate()
//    */
//   @Override
//   public String getTemplate()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#isAutoStart()
//    */
//   @Override
//   public boolean isAutoStart()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getComChannelProperties()
//    */
//   @Override
//   public ComChannelProperties getComChannelProperties()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#setComChannelProperties(com.cerner.fsi.oen.model.comchannel.ComChannelProperties)
//    */
//   @Override
//   public void setComChannelProperties(ComChannelProperties comChannelProperties)
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getSubmittedMessagesCount()
//    */
//   @Override
//   public int getSubmittedMessagesCount()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getActiveMessagesCount()
//    */
//   @Override
//   public int getActiveMessagesCount()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getProcessedMessagesCount()
//    */
//   @Override
//   public int getProcessedMessagesCount()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getLastSubmittedMessageTime()
//    */
//   @Override
//   public long getLastSubmittedMessageTime()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getLastProcessedMessageTime()
//    */
//   @Override
//   public long getLastProcessedMessageTime()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getRouter()
//    */
//   @Override
//   public Router<?> getRouter()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#pauseUntilOpen(long)
//    */
//   @Override
//   public boolean pauseUntilOpen(long timeout) throws InterruptedException
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#pauseUntilClosing(long)
//    */
//   @Override
//   public boolean pauseUntilClosing(long timeout) throws InterruptedException
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#pauseUntilClosed(long)
//    */
//   @Override
//   public boolean pauseUntilClosed(long timeout) throws InterruptedException
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.comchannel.ComChannel#getLock()
//    */
//   @Override
//   public OenLock getLock()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   public MockComChannel(String name, String description, long id, OenContext context, Set<SourceEndpoint> sourceEndpoints,
//         Set<DestinationEndpoint> destinationEndpoints)
//   {
//      super();
//      this.name = name;
//      this.description = description;
//      this.id = id;
//      this.context = context;
//      this.sourceEndpoints = sourceEndpoints;
//      this.destinationEndpoints = destinationEndpoints;
//   }
//
//}
