package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.OenContext;

public abstract class BaseConversationLevelException extends BaseConnectionLevelException implements ConversationLevelEvent
{
   private static final long serialVersionUID = -511243790389757049L;

   protected Conversation conversation;

   public BaseConversationLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseConversationLevelException(Exception parentException, Conversation conversation)
   {
      super(parentException, conversation.getConnection());
      this.conversation = conversation;
   }

   public BaseConversationLevelException(String message, Conversation conversation)
   {
      super(message, conversation.getConnection());
      this.conversation = conversation;
   }

   public BaseConversationLevelException(Conversation conversation)
   {
      super(conversation.getConnection());
      this.conversation = conversation;
   }

   @Override
   public Conversation getConversation()
   {
      return conversation;
   }

   @Override
   public Nameable getLevelObject()
   {
      return getConversation();
   }
}
