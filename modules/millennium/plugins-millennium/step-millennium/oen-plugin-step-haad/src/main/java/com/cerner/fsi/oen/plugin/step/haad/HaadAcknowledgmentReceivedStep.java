package com.cerner.fsi.oen.plugin.step.haad;

import https.www_shafafiya_org.v2.DownloadTransactionFileResponse;
import https.www_shafafiya_org.v2.SearchTransactionsResponse;
import https.www_shafafiya_org.v2.SetTransactionDownloadedResponse;
import https.www_shafafiya_org.v2.UploadTransactionResponse;

import javax.xml.bind.JAXBElement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.GeneralMessageLevelException;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.haad.i18n.OenHaadStepI18n;

@HandledEventTypes(AcknowledgmentReceivedEvent.class)
public class HaadAcknowledgmentReceivedStep extends BaseStep implements HaadMessageHeaderConstants, HaadSchemaConstants
{
   private static final Logger log = LoggerFactory.getLogger(HaadAcknowledgmentReceivedStep.class);

   protected void handleEvent(final MessageLevelEvent event) throws InterruptedException, GeneralMessageLevelException
   {

      final AcknowledgmentReceivedEvent ackEvent = (AcknowledgmentReceivedEvent) event;
      final AckMessageContext messageContext = ackEvent.getMessageContext();
      String disposition = null;
      boolean success = true;

      ResponseResultOutput resultOutput = processResponse(messageContext);
      int resultCode = resultOutput.getResultCode();
      
      if (log.isTraceEnabled())
      {
         log.trace("[resultCode = " + resultCode + "]");
      }

      if (resultCode < 0)
      {
         disposition = "failure";
         success = false;
      }
      else if (resultCode == 0)
      {
         disposition = "success";
      }
      else
      {
         disposition = "warning";
      }

      if (log.isTraceEnabled())
      {
         log.trace("[success = " + success + "], [disposition = " + disposition + "]");
      }

      getStepManager(event).submitEvent(
            success ? new HaadAcknowledgmentReceivedEvent(messageContext, resultCode, disposition)
                  : new HaadNonacknowledgmentReceivedException(resultOutput.getErrorMessage(), messageContext, resultCode, disposition));
   }

   /**
    * Creates JAXBElement of UploadTransactionResponse and returns resultCode
    * 
    * @param messageContext
    * @return resultCode
    * @throws GeneralMessageLevelTypeConversionException
    */
   private ResponseResultOutput processResponse(MessageContext messageContext) throws GeneralMessageLevelTypeConversionException
   {
      // Get the response payload.
      JAXBElement<?> responseXml;
      try
      {
         responseXml = messageContext.getMessagePayload().getContent(JAXBElement.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralMessageLevelTypeConversionException(e, messageContext);
      }

      if (responseXml.getValue() instanceof UploadTransactionResponse)
      {
         return new ResponseResultOutput(((UploadTransactionResponse) responseXml.getValue()).getUploadTransactionResult(), ((UploadTransactionResponse) responseXml.getValue()).getErrorMessage());
         
      }
      else if (responseXml.getValue() instanceof SearchTransactionsResponse)
      {
         return new ResponseResultOutput(((SearchTransactionsResponse) responseXml.getValue()).getSearchTransactionsResult(), ((SearchTransactionsResponse) responseXml.getValue()).getErrorMessage());
      }
      else if (responseXml.getValue() instanceof DownloadTransactionFileResponse)
      {
         return new ResponseResultOutput(((DownloadTransactionFileResponse) responseXml.getValue()).getDownloadTransactionFileResult(), ((DownloadTransactionFileResponse) responseXml.getValue()).getErrorMessage());
      }
      else if (responseXml.getValue() instanceof SetTransactionDownloadedResponse)
      {
         return new ResponseResultOutput(((SetTransactionDownloadedResponse) responseXml.getValue()).getSetTransactionDownloadedResult(), ((SetTransactionDownloadedResponse) responseXml.getValue()).getErrorMessage());
      }
      else
      {
         throw new IllegalArgumentException(OenHaadStepI18n.get("oen.step.haad.HaadAcknowledgmentReceivedStep.err.unsuppoerted_transaction"));
      }
   }
   
   private static class ResponseResultOutput
   {
      int resultCode;
      String errorMessage;
      
      private ResponseResultOutput(int resultCode, String errorMessage)
      {
         this.resultCode = resultCode;
         this.errorMessage = errorMessage;
      }
      
      private int getResultCode()
      {
         return this.resultCode;
      }
      
      private String getErrorMessage()
      {
         return this.errorMessage;
      }
   }
}
