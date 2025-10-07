package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public class HaadAcknowledgmentReceivedEvent extends AcknowledgmentReceivedEvent
{
   @Property
   private Integer resultCode;

   @Property
   private String disposition;

   @Property
   private String requestType;

   public HaadAcknowledgmentReceivedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public HaadAcknowledgmentReceivedEvent(AckMessageContext ackMessage, Integer resultCode, String disposition)
   {
      super(ackMessage);
      this.resultCode = resultCode;
      this.disposition = disposition;

      this.requestType = (String) ackMessage.getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_TYPE);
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

   public String getRequestType()
   {
      return requestType;
   }

   public void setRequestType(String requestType)
   {
      this.requestType = requestType;
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof HaadAcknowledgmentReceivedEvent)
         {
            HaadAcknowledgmentReceivedEvent that = (HaadAcknowledgmentReceivedEvent) event;

            return (that.resultCode == null || that.resultCode.equals(this.resultCode))
                  && (that.disposition == null || that.disposition.equals(this.disposition))
                  && (that.requestType == null || that.requestType.equals(this.requestType));
         }
      }

      return false;
   }
}
