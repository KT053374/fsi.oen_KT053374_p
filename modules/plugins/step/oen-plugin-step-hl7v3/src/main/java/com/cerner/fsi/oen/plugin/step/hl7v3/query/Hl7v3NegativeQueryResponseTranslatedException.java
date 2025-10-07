package com.cerner.fsi.oen.plugin.step.hl7v3.query;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.hl7v3.i18n.OenHl7v3StepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

@TypeDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.hl7v3negativequeryresponsetranslatedexception.display")
@TypeDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.hl7v3negativequeryresponsetranslatedexception.description")
public class Hl7v3NegativeQueryResponseTranslatedException extends Hl7v3QueryResponseTranslationException
{
   private static final long serialVersionUID = -8815529944662652807L;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3negativequeryresponsetranslatedexception.responsecode.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3negativequeryresponsetranslatedexception.responsecode.description")
   private String responseCode;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3negativequeryresponsetranslatedexception.disposition.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3negativequeryresponsetranslatedexception.disposition.description")
   private String disposition;

   public Hl7v3NegativeQueryResponseTranslatedException(Exception parentException, AckMessageContext acknowledgment,
         String responseCode, String disposition)
   {
      super(parentException, acknowledgment);
      this.responseCode = responseCode;
      this.disposition = disposition;
   }

   public Hl7v3NegativeQueryResponseTranslatedException(AckMessageContext acknowledgment, String responseCode, String disposition)
   {
      super(acknowledgment);
      this.responseCode = responseCode;
      this.disposition = disposition;
   }

   public Hl7v3NegativeQueryResponseTranslatedException(OenContext oenContext)
   {
      super(oenContext);
   }

   public Hl7v3NegativeQueryResponseTranslatedException(String message, AckMessageContext acknowledgment, String responseCode,
         String disposition)
   {
      super(message, acknowledgment);
      this.responseCode = responseCode;
      this.disposition = disposition;
   }

   public String getResponseCode()
   {
      return responseCode;
   }

   public void setResponseCode(String responseCode)
   {
      this.responseCode = responseCode;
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
         if (event instanceof Hl7v3NegativeQueryResponseTranslatedException)
         {
            Hl7v3NegativeQueryResponseTranslatedException that = (Hl7v3NegativeQueryResponseTranslatedException) event;

            return (that.responseCode == null || that.responseCode.equals(this.responseCode))
                  && (that.disposition == null || that.disposition.equals(this.disposition));
         }
      }

      return false;
   }
}