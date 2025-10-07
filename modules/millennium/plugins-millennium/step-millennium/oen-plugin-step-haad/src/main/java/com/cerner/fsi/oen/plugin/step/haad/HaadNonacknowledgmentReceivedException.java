package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.core.receiveack.NonacknowledgmentReceivedException;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public class HaadNonacknowledgmentReceivedException extends NonacknowledgmentReceivedException
{
   private static final long serialVersionUID = 7793425933188951794L;

   @Property
   private Integer resultCode;

   @Property
   private String disposition;
   
   public HaadNonacknowledgmentReceivedException(Exception parentException, AckMessageContext acknowledgment, Integer resultCode,
         String disposition)
   {
      super(parentException, acknowledgment);
      this.resultCode = resultCode;
      this.disposition = disposition;
   }
   
   public HaadNonacknowledgmentReceivedException(OenContext oenContext)
   {
      super(oenContext);
   }

   public HaadNonacknowledgmentReceivedException(String errorMessage, AckMessageContext acknowledgment, Integer resultCode,
         String disposition)
   {
      super("["+ resultCode + ": " + errorMessage + "]", acknowledgment);
      this.resultCode = resultCode;
      this.disposition = disposition;
   }

   public Integer getResultCode()
   {
      return resultCode;
   }

   public void setResultCode(Integer resultCode)
   {
      this.resultCode = resultCode;
   }

   public String getDisposition()
   {
      return disposition;
   }

   public void setDisposition(String disposition)
   {
      this.disposition = disposition;
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof HaadNonacknowledgmentReceivedException)
         {
            HaadNonacknowledgmentReceivedException that = (HaadNonacknowledgmentReceivedException) event;

            return (that.resultCode == null || that.resultCode.equals(this.resultCode))
                  && (that.disposition == null || that.disposition.equals(this.disposition));
         }
      }

      return false;
   }
}