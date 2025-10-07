package com.cerner.fsi.oen.plugin.step.hl7v3;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.hl7v3.i18n.OenHl7v3StepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

@TypeDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.hl7v3acknowledgmentreceived.display")
@TypeDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.hl7v3acknowledgmentreceived.description")
public class Hl7v3AcknowledgmentReceivedEvent extends AcknowledgmentReceivedEvent
{
   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3acknowledgmentreceived.acknowledgmentTypeCode.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3acknowledgmentreceived.acknowledgmentTypeCode.description")
   private String acknowledgmentTypeCode;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3acknowledgmentreceived.disposition.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3acknowledgmentreceived.disposition.description")
   private String disposition;

   public Hl7v3AcknowledgmentReceivedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public Hl7v3AcknowledgmentReceivedEvent(AckMessageContext ackMessage, String acknowledgmentTypeCode, String disposition)
   {
      super(ackMessage);
      this.acknowledgmentTypeCode = acknowledgmentTypeCode;
      this.disposition = disposition;
   }

   public String getAcknowledgmentTypeCode()
   {
      return acknowledgmentTypeCode;
   }

   public void setAcknowledgmentTypeCode(String acknowledgmentTypeCode)
   {
      this.acknowledgmentTypeCode = acknowledgmentTypeCode;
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
         if (event instanceof Hl7v3AcknowledgmentReceivedEvent)
         {
            Hl7v3AcknowledgmentReceivedEvent that = (Hl7v3AcknowledgmentReceivedEvent) event;

            return (that.acknowledgmentTypeCode == null || that.acknowledgmentTypeCode.equals(this.acknowledgmentTypeCode))
                  && (that.disposition == null || that.disposition.equals(this.disposition));
         }
      }

      return false;
   }
}
