package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.model.connection.conversation.Conversation;

public interface ConversationLevelEvent extends ConnectionLevelEvent
{
   Conversation getConversation();
}
