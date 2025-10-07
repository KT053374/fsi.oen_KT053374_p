package com.cerner.fsi.oen.plugin.step.xml.ebxml;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;

@HandledEventTypes(AcknowledgmentReceivedEvent.class)
@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.ebxmlacknowledgmentreceived.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.ebxmlacknowledgmentreceived.description")
public class EbXmlAcknowledgmentReceivedStep extends BaseEbXmlProcessRegistryResponseStep
{
   private static final Logger log = LoggerFactory.getLogger(EbXmlAcknowledgmentReceivedStep.class);

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlacknowledgmentreceived.statuses.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlacknowledgmentreceived.statuses.description")
   @PropertyRequired
   private List<String> statuses;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlacknowledgmentreceived.errorcodes.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlacknowledgmentreceived.errorcodes.description")
   @PropertyRequired
   private List<String> errorCodes;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlacknowledgmentreceived.success.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlacknowledgmentreceived.success.description")
   @PropertyRequired
   private boolean success = true;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlacknowledgmentreceived.disposition.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlacknowledgmentreceived.disposition.description")
   @PropertyRequired
   private String disposition;

   public EbXmlAcknowledgmentReceivedStep()
   {
   }

   @Override
   protected void processResponse(AcknowledgmentReceivedEvent ackEvent, AckMessageContext messageContext, String status,
         String[] errorCodes) throws OpenEngineException, InterruptedException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      boolean dispositionDetermined = false;

      final List<String> statuses = getStatuses();
      final boolean success = isSuccess();

      String disposition = getDisposition();
      if (disposition == null)
      {
         disposition = success ? "success" : "failure";
      }

      if (statuses == null || statuses.contains(status))
      {
         List<String> matchErrorCodes = getErrorCodes();
         if (matchErrorCodes != null)
         {
            if (errorCodes != null)
            {
               for (String errorCode1 : matchErrorCodes)
               {
                  for (String errorCode2 : errorCodes)
                  {
                     if (errorCode1.equals(errorCode2))
                     {
                        dispositionDetermined = true;
                        break;
                     }
                  }
               }
            }
         }
         else
         {
            dispositionDetermined = true;
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[dispositionDetermined = " + dispositionDetermined + "]");
      }

      if (dispositionDetermined)
      {
         messageHeaders.set(MESSAGE_HEADER_EBXML_RESPONSE_DISPOSITION, disposition);

         if (log.isTraceEnabled())
         {
            log.trace("[success = " + success + "], [disposition = " + disposition + "]");
         }

         messageHeaders.set(MESSAGE_HEADER_EBXML_RESPONSE_SUCCESS, success);

         getStepManager(ackEvent).submitEvent(
               success ? new EbXmlAcknowledgmentReceivedEvent(messageContext, status, disposition)
                     : new EbXmlNonacknowledgmentReceivedException(constructErrorMessage(messageContext), messageContext, status,
                           disposition));
      }
   }

   private static String constructErrorMessage(MessageContext messageContext)
   {
      String[] errorCodes = (String[]) messageContext.getMessageHeaders().get(MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODES);
      String[] errorCodeContexts = (String[]) messageContext.getMessageHeaders().get(
            MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODE_CONTEXTS);
      StringBuilder errorMessage = new StringBuilder(300);
      if (errorCodes != null)
      {
         for (int i = 0; i < errorCodes.length; i++)
         {
            errorMessage.append(errorCodes[i]);
            errorMessage.append(": ");
            if (errorCodeContexts != null && errorCodeContexts.length > i)
               errorMessage.append(errorCodeContexts[i]);
            if (i < errorCodes.length - 1)
               errorMessage.append("\n");
         }
      }
      return errorMessage.toString();
   }

   public List<String> getStatuses()
   {
      return statuses;
   }

   public void setStatuses(List<String> statuses)
   {
      this.statuses = statuses;
   }

   public List<String> getErrorCodes()
   {
      return errorCodes;
   }

   public void setErrorCodes(List<String> errorCodes)
   {
      this.errorCodes = errorCodes;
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
