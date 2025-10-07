/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.hl7v3.query;

import org.hl7.v3.QueryResponseControlActProcess;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.hl7v3.i18n.OenHl7v3StepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@TypeDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.hl7v3queryresponsetranslated.display")
@TypeDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.hl7v3queryresponsetranslated.description")
public class Hl7v3QueryResponseTranslatedEvent extends BaseMessageLevelEvent
{
   protected QueryResponseControlActProcess queryResponseControlActProcess;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3queryresponsetranslated.responsecode.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3queryresponsetranslated.responsecode.description")
   private String responseCode;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3queryresponsetranslated.disposition.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.properties.hl7v3queryresponsetranslated.disposition.description")
   private String disposition;

   public Hl7v3QueryResponseTranslatedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public Hl7v3QueryResponseTranslatedEvent(AckMessageContext messageContext,
         QueryResponseControlActProcess queryResponseControlActProcess, String responseCode, String disposition)
   {
      super(messageContext);
      this.queryResponseControlActProcess = queryResponseControlActProcess;
      this.responseCode = responseCode;
      this.disposition = disposition;
   }

   @Override
   public AckMessageContext getMessageContext()
   {
      return (AckMessageContext) super.getMessageContext();
   }

   public QueryResponseControlActProcess getQueryResponseControlActProcess()
   {
      return queryResponseControlActProcess;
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
         if (event instanceof Hl7v3QueryResponseTranslatedEvent)
         {
            Hl7v3QueryResponseTranslatedEvent that = (Hl7v3QueryResponseTranslatedEvent) event;

            return (that.responseCode == null || that.responseCode.equals(this.responseCode))
                  && (that.disposition == null || that.disposition.equals(this.disposition));
         }
      }

      return false;
   }
}
