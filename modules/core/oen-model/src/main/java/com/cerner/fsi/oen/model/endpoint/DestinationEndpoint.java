package com.cerner.fsi.oen.model.endpoint;

import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageNotSentException;
import com.cerner.fsi.oen.model.message.MessageSender;
import com.cerner.fsi.oen.model.message.SendException;

/**
 * Interface for an {@link Endpoint} that serves as a destination for sent {@link MessageContext}s. When activated, these endpoints
 * can be invoked to send a message to their target via a {@link MessageSender}.
 */
public interface DestinationEndpoint extends Endpoint
{
   int getActiveSendingCount();

   long getLastSentTimestamp();

   void send(FlowMessageContext messageContext) throws SendException, MessageNotSentException, InterruptedException;

   @Override
   DestinationEndpointProperties getEndpointProperties();
}
