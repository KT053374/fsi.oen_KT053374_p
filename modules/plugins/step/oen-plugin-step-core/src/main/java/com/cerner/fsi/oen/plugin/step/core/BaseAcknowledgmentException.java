package com.cerner.fsi.oen.plugin.step.core;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public abstract class BaseAcknowledgmentException extends BaseMessageLevelException
{
   private static final long serialVersionUID = -3216810037026952529L;

   @Property
   protected Boolean isNack;

   public BaseAcknowledgmentException(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseAcknowledgmentException(AckMessageContext ackMessage)
   {
      super(ackMessage);
      init(ackMessage);
   }

   public BaseAcknowledgmentException(Exception parentException, AckMessageContext ackMessage)
   {
      super(parentException, ackMessage);
      init(ackMessage);
   }

   public BaseAcknowledgmentException(String message, AckMessageContext ackMessage)
   {
      super(message, ackMessage);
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
         if (event instanceof BaseAcknowledgmentException)
         {
            BaseAcknowledgmentException that = (BaseAcknowledgmentException) event;

            return (that.isNack == null || that.isNack.equals(this.isNack));
         }
      }

      return false;
   }
}
