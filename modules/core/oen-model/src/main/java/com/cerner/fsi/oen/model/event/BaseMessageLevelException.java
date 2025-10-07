package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaderConstants;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public abstract class BaseMessageLevelException extends BaseConversationLevelException implements MessageLevelEvent
{
   private static final long serialVersionUID = 5824265977587135111L;

   protected MessageContext messageContext;

   @Property
   protected String messageClass;

   public BaseMessageLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseMessageLevelException(MessageContext messageContext)
   {
      super(messageContext.getConversation());
      init(messageContext.getConversation(), messageContext);
   }

   public BaseMessageLevelException(Exception parentException, MessageContext messageContext)
   {
      super(parentException, messageContext.getConversation());
      init(messageContext.getConversation(), messageContext);
   }

   public BaseMessageLevelException(String message, MessageContext messageContext)
   {
      super(message, messageContext.getConversation());
      init(messageContext.getConversation(), messageContext);
   }

   private void init(Conversation conversation, MessageContext messageContext)
   {
      this.messageContext = messageContext;
      this.messageClass = (String) messageContext.getMessageHeaders().get(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_CLASS);
   }

   @Override
   public MessageContext getMessageContext()
   {
      return messageContext;
   }

   @Override
   public Nameable getLevelObject()
   {
      return getMessageContext();
   }

   public String getMessageClass()
   {
      return messageClass;
   }

   public void setMessageClass(String messageClass)
   {
      this.messageClass = messageClass;
   }

   @Override
   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof BaseMessageLevelException)
         {
            BaseMessageLevelException that = (BaseMessageLevelException) event;
            return (that.messageClass == null || that.messageClass.equals(this.messageClass));
         }
      }

      return false;
   }
}
