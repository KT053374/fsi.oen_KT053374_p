package com.cerner.fsi.oen.model.comchannel;

import java.util.Set;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.state.Describable;
import com.cerner.fsi.oen.common.state.Errorable;
import com.cerner.fsi.oen.common.state.Identifiable;
import com.cerner.fsi.oen.common.state.Stateful;
import com.cerner.fsi.oen.model.comchannel.ComChannel.ChannelState;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.router.Router;

public interface ComChannel extends OenEventSubscriptionRegistry, ComChannelDescriptor, ComChannelReference, Describable,
      Identifiable, Stateful<ChannelState>, Errorable
{
   int INT_VALUE_UNDEFINED = -1;

   public enum ChannelState
   {
      CLOSED(false),
      OPENING(true),
      OPEN(true),
      PARTIAL_OPEN(true),
      CLOSING(false);

      boolean active;

      ChannelState(boolean active)
      {
         this.active = active;
      }
   }

   void open() throws InterruptedException;

   void close() throws InterruptedException;

   void process(FlowMessageContext messageContext) throws InterruptedException;

   void addEndpoint(Endpoint endpoint);

   void addEndpoint(SourceEndpoint endpoint);

   void addEndpoint(DestinationEndpoint endpoint);

   void removeEndpoint(Endpoint endpoint);

   void removeEndpoint(SourceEndpoint endpoint);

   void removeEndpoint(DestinationEndpoint endpoint);

   Set<Endpoint> getEndpoints();

   @Override
   Set<SourceEndpoint> getSourceEndpoints();

   @Override
   Set<DestinationEndpoint> getDestinationEndpoints();

   boolean isOpen();

   boolean isOpening();

   boolean isPartiallyOpened();

   boolean isClosing();

   boolean isClosed();

   boolean isActive();

   String getType();

   String getTemplate();

   boolean isAutoStart();

   ComChannelProperties getComChannelProperties();

   void setComChannelProperties(ComChannelProperties comChannelProperties);

   int getSubmittedMessagesCount();

   int getActiveMessagesCount();

   int getProcessedMessagesCount();

   long getLastSubmittedMessageTime();

   long getLastProcessedMessageTime();

   Router<?> getRouter();

   boolean pauseUntilOpen(long timeout) throws InterruptedException;

   boolean pauseUntilClosing(long timeout) throws InterruptedException;

   boolean pauseUntilClosed(long timeout) throws InterruptedException;

   OenLock getLock();
}