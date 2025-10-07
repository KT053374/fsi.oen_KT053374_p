package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.model.MessageLevelObject;
import com.cerner.fsi.oen.model.message.MessageContext;

public interface MessageLevelEvent extends ConversationLevelEvent, MessageLevelObject
{
   MessageContext getMessageContext();
}
