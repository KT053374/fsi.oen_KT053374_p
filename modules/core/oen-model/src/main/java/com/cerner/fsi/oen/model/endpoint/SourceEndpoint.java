package com.cerner.fsi.oen.model.endpoint;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageReceiver;

/**
 * Interface for an {@link Endpoint} that serves as a source for received {@link MessageContext}s. When activated, these endpoints
 * start up {@link MessageReceiver}s that handle the work of receiving messages and dispatching them to the endpoint's associated
 * {@link ComChannel}(s) for processing.
 */
public interface SourceEndpoint extends Endpoint
{
   int getActiveReceivingCount();

   long getLastReceivedTimestamp();

   @Override
   SourceEndpointProperties getEndpointProperties();
}
