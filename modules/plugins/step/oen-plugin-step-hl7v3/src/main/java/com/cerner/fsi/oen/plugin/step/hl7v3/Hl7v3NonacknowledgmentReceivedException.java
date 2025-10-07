package com.cerner.fsi.oen.plugin.step.hl7v3;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.core.receiveack.NonacknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.hl7v3.i18n.OenHl7v3StepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.hl7v3nonacknowledgmentreceivedexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.hl7v3nonacknowledgmentreceivedexception.description")
public class Hl7v3NonacknowledgmentReceivedException extends NonacknowledgmentReceivedException
{
   private static final long serialVersionUID = 5517886775445993323L;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3acknowledgmentreceived.status.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3acknowledgmentreceived.status.description")
   private String status;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3acknowledgmentreceived.disposition.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3acknowledgmentreceived.disposition.description")
   private String disposition;

   public Hl7v3NonacknowledgmentReceivedException(Exception parentException, AckMessageContext acknowledgment, String status,
         String disposition)
   {
      super(parentException, acknowledgment);
      this.status = status;
      this.disposition = disposition;
   }

   public Hl7v3NonacknowledgmentReceivedException(AckMessageContext acknowledgment, String status, String disposition)
   {
      super(acknowledgment);
      this.status = status;
      this.disposition = disposition;
   }

   public Hl7v3NonacknowledgmentReceivedException(OenContext oenContext)
   {
      super(oenContext);
   }

   public Hl7v3NonacknowledgmentReceivedException(String message, AckMessageContext acknowledgment, String status,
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
         if (event instanceof Hl7v3NonacknowledgmentReceivedException)
         {
            Hl7v3NonacknowledgmentReceivedException that = (Hl7v3NonacknowledgmentReceivedException) event;

            return (that.status == null || that.status.equals(this.status))
                  && (that.disposition == null || that.disposition.equals(this.disposition));
         }
      }

      return false;
   }
}