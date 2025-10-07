package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaderConstants;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public abstract class BaseMessageLevelEvent extends BaseConversationLevelEvent implements MessageLevelEvent
{
   protected MessageContext messageContext;

   @Property
   protected String messageClass;

   public BaseMessageLevelEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseMessageLevelEvent(MessageContext messageContext)
   {
      super(messageContext.getConversation());
      init(messageContext);
   }

   private void init(MessageContext messageContext)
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
         if (event instanceof BaseMessageLevelEvent)
         {
            BaseMessageLevelEvent that = (BaseMessageLevelEvent) event;
            return (that.messageClass == null || that.messageClass.equals(this.messageClass));
         }
      }

      return false;
   }
}
