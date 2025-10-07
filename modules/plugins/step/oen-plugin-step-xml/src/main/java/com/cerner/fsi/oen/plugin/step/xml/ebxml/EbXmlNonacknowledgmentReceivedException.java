package com.cerner.fsi.oen.plugin.step.xml.ebxml;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.core.receiveack.NonacknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.nonacknowledgmentreceivedexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.nonacknowledgmentreceivedexception.description")
public class EbXmlNonacknowledgmentReceivedException extends NonacknowledgmentReceivedException
{
   private static final long serialVersionUID = -6141900529769587959L;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.status.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.status.description")
   private String status;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.disposition.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.disposition.description")
   private String disposition;

   public EbXmlNonacknowledgmentReceivedException(Exception parentException, AckMessageContext acknowledgment, String status,
         String disposition)
   {
      super(parentException, acknowledgment);
      this.status = status;
      this.disposition = disposition;
   }

   public EbXmlNonacknowledgmentReceivedException(AckMessageContext acknowledgment, String status, String disposition)
   {
      super(acknowledgment);
      this.status = status;
      this.disposition = disposition;
   }

   public EbXmlNonacknowledgmentReceivedException(OenContext oenContext)
   {
      super(oenContext);
   }

   public EbXmlNonacknowledgmentReceivedException(String message, AckMessageContext acknowledgment, String status,
         String disposition)
   {
      super(message, acknowledgment);
      this.status = status;
      this.disposition = disposition;
   }

   public String getStatus()
   {
      return status;
   }

   public void setStatus(String status)
   {
      this.status = status;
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
         if (event instanceof EbXmlNonacknowledgmentReceivedException)
         {
            EbXmlNonacknowledgmentReceivedException that = (EbXmlNonacknowledgmentReceivedException) event;

            return (that.status == null || that.status.equals(this.status))
                  && (that.disposition == null || that.disposition.equals(this.disposition));
         }
      }

      return false;
   }
}