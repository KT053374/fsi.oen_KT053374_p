package com.cerner.fsi.oen.plugin.step.core;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public abstract class BaseAcknowledgmentEvent extends BaseMessageLevelEvent
{
   @Property
   protected Boolean isNack;

   public BaseAcknowledgmentEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseAcknowledgmentEvent(AckMessageContext ackMessage)
   {
      super(ackMessage);
      init(ackMessage);
   }

   private void init(AckMessageContext ackMessage)
   {
      this.isNack = ackMessage.isNacked();
   }

   @Override
   public AckMessageContext getMessageContext()
   {
      return (AckMessageContext) super.getMessageContext();
   }

   public MessageContext getAckSubjectMessage()
   {
      return messageContext != null ? getMessageContext().getAckSubjectMessage() : null;
   }

   public Boolean isNack()
   {
      return isNack;
   }

   public void setNack(Boolean isNack)
   {
      if (messageContext != null)
      {
         if (isNack != null && getMessageContext().isNacked() != isNack)
         {
            throw new IllegalArgumentException("[isNack = " + isNack + "]");
         }
      }

      this.isNack = isNack;
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof BaseAcknowledgmentEvent)
         {
            BaseAcknowledgmentEvent that = (BaseAcknowledgmentEvent) event;

            return (that.isNack == null || that.isNack.equals(this.isNack));
         }
      }

      return false;
   }
}
