package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.model.MessageLevelObject;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

public interface ProcessLevelEvent extends ChannelLevelEvent, MessageLevelObject
{
   SourceEndpoint getSourceEndpoint();

   FlowMessageContext getMessageContext();
}
