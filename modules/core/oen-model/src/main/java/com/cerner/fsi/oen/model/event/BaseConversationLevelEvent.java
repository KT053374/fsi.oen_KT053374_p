package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.OenContext;

public abstract class BaseConversationLevelEvent extends BaseConnectionLevelEvent implements ConversationLevelEvent
{
   private Conversation conversation;

   public BaseConversationLevelEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseConversationLevelEvent(Conversation<?> conversation)
   {
      super(conversation.getConnection());
      this.conversation = conversation;
   }

   @Override
   public Conversation<?> getConversation()
   {
      return conversation;
   }

   @Override
   public Nameable getLevelObject()
   {
      return getConversation();
   }

}
