/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.hl7v3.query;

import java.util.List;

import javax.xml.bind.JAXBElement;

import org.hl7.v3.MFMIMT700711UV01QueryAck;
import org.hl7.v3.QueryMessageResponse;
import org.hl7.v3.QueryResponseControlActProcess;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3Constants;
import com.cerner.fsi.oen.plugin.step.hl7v3.i18n.OenHl7v3StepI18n;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes(Hl7v3AcknowledgmentReceivedEvent.class)
public class Hl7v3TranslateQueryResponseStep extends BaseStep implements Hl7v3QueryMessageHeaderConstants, Hl7v3Constants
{
   private static final Logger log = LoggerFactory.getLogger(Hl7v3TranslateQueryResponseStep.class);

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3translatequeryresponse.responsecodes.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3translatequeryresponse.responsecodes.description")
   @PropertyRequired
   private List<String> responseCodes;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3translatequeryresponse.success.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3translatequeryresponse.success.description")
   @PropertyRequired
   private boolean success = true;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3translatequeryresponse.disposition.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.propertieshl7v3translatequeryresponse.disposition.description")
   @PropertyRequired
   private String disposition;

   public Hl7v3TranslateQueryResponseStep()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.MessageLevelEvent)
    */
   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      final AckMessageContext messageContext = ((Hl7v3AcknowledgmentReceivedEvent) event).getMessageContext();
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final Hl7v3AcknowledgmentReceivedEvent ackEvent = (Hl7v3AcknowledgmentReceivedEvent) event;

      // Short-circuit determining the disposition if it's already been determined.
      if (messageHeaders.isHeaderSet(MESSAGE_HEADER_HL7V3_QUERY_RESPONSE_DISPOSITION))
      {
         return;
      }

      final QueryResponseControlActProcess queryResponseControlActProcess = translateHl7v3QueryResponse(ackEvent, messageContext);

      final String responseCode = (String) messageHeaders.get(MESSAGE_HEADER_HL7V3_QUERY_RESPONSE_CODE);

      if (log.isTraceEnabled())
      {
         log.trace("[responseCode = " + responseCode + "]");
      }

      if (queryResponseControlActProcess == null)
      {
         throw new Hl7v3QueryResponseTranslationException(messageContext);
      }
      if (responseCode == null)
      {
         throw new Hl7v3QueryResponseTranslationException(messageContext);
      }

      final List<String> responseCodes = getResponseCodes();
      final boolean success = isSuccess();

      String disposition = getDisposition();
      if (disposition == null)
      {
         disposition = success ? "success" : "failure";
      }

      if (responseCodes == null || responseCodes.contains(responseCode))
      {
         messageHeaders.set(MESSAGE_HEADER_HL7V3_QUERY_RESPONSE_DISPOSITION, disposition);

         if (log.isTraceEnabled())
         {
            log.trace("[success = " + success + "], [disposition = " + disposition + "]");
         }

         getStepManager(event).submitEvent(
               success ? new Hl7v3QueryResponseTranslatedEvent(messageContext, queryResponseControlActProcess, responseCode,
                     disposition) : new Hl7v3NegativeQueryResponseTranslatedException(messageContext, responseCode, disposition));
      }
   }

   private QueryResponseControlActProcess translateHl7v3QueryResponse(final Hl7v3AcknowledgmentReceivedEvent event,
         final AckMessageContext messageContext) throws GeneralMessageLevelTypeConversionException,
         Hl7v3QueryResponseTranslationException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final JAXBElement<?> hl7Xml;
      try
      {
         hl7Xml = (JAXBElement<?>) messageContext.getMessagePayload().getContent(JAXBElement.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralMessageLevelTypeConversionException(e, messageContext);
      }

      if (!(hl7Xml.getValue() instanceof QueryMessageResponse))
      {
         throw new Hl7v3QueryResponseTranslationException(messageContext);
      }

      @SuppressWarnings("unchecked")
      final QueryMessageResponse<QueryResponseControlActProcess> hl7QueryMessageResponse = (QueryMessageResponse<QueryResponseControlActProcess>) hl7Xml.getValue();

      final QueryResponseControlActProcess hl7QueryResponseControlActProcess = hl7QueryMessageResponse.getControlActProcess();

      // Short-circuit processing the response if it's already been processed.
      if (!messageHeaders.isHeaderSet(MESSAGE_HEADER_HL7V3_QUERY_RESPONSE_CODE))
      {
         if (hl7QueryResponseControlActProcess != null)
         {
            MFMIMT700711UV01QueryAck queryAck = hl7QueryResponseControlActProcess.getQueryAck();
            if (queryAck != null)
            {
               if (queryAck.getQueryResponseCode() != null)
               {
                  String responseCode = queryAck.getQueryResponseCode().getCode();
                  if (responseCode != null)
                  {
                     messageHeaders.set(MESSAGE_HEADER_HL7V3_QUERY_RESPONSE_CODE, responseCode);
                  }
               }
            }
         }
      }

      return hl7QueryResponseControlActProcess;
   }

   public List<String> getResponseCodes()
   {
      return responseCodes;
   }

   public void setResponseCodes(List<String> responseCodes)
   {
      this.responseCodes = responseCodes;
   }

   public boolean isSuccess()
   {
      return success;
   }

   public void setSuccess(boolean success)
   {
      this.success = success;
   }

   public String getDisposition()
   {
      return disposition;
   }

   public void setDisposition(String disposition)
   {
      this.disposition = disposition;
   }

}
