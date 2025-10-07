package com.cerner.fsi.oen.plugin.step.core.translate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.message.model.Message;
import com.cerner.fsi.message.model.hl7.HL7MessageParser;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

/**
 * This class implements the translation of HL7 text message to HL7 object. This is the intermediate
 * step executed after modify original and before modify object.
 */
@HandledEventTypes(ProcessLevelEvent.class)
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.translate.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.translate.description")
public class TranslateStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(TranslateStep.class);

   private HL7MessageParser messageParser = new HL7MessageParser();

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.translate.usedotbreakescape.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.translate.usedotbreakescape.description")
   @PropertyRequired(false)
   private boolean useDotBreakEscape = false;

   public TranslateStep()
   {
   }

   protected void handleEvent(final ProcessLevelEvent event) throws OpenEngineException
   {
      final FlowMessageContext messageContext = event.getMessageContext();
      final MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      final String payload;
      final Message message;
      try
      {
         payload = messagePayload.getContent(String.class);

         message = messageParser.parseMessage(payload);
         message.setUseDotBrEscape(useDotBreakEscape);
      }
      catch (Exception e)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenCoreStepI18n.get("oen.step.translate.err", event.getSubscriptionKey(), TranslateStep.this.getName()));
         }

         throw new TranslationException(messageContext, e);
      }

      messageContext.transformMessagePayload(MessagePayloadBuilder.createMessageObjectPayload(message));

      if (log.isDebugEnabled())
      {
         log.debug(OenCoreStepI18n.get("oen.step.translate.success", event.getSubscriptionKey(), TranslateStep.this.getName(),
               message.getName()));
      }
   }

   public boolean isUseDotBreakEscape()
   {
      return useDotBreakEscape;
   }

   public void setUseDotBreakEscape(boolean useDotBreakEscape)
   {
      this.useDotBreakEscape = useDotBreakEscape;
   }
}
