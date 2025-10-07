package com.cerner.fsi.oen.plugin.step.haad;

import https.www_shafafiya_org.v2.DownloadTransactionFileResponse;
import https.www_shafafiya_org.v2.SearchTransactionsResponse;
import https.www_shafafiya_org.v2.SetTransactionDownloadedResponse;
import https.www_shafafiya_org.v2.UploadTransactionResponse;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.JAXBElement;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;

import com.cerner.fsi.common.xml.XMLUtilities;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.haad.delegate.HaadPriorAuthorizationDelegate;
import com.cerner.fsi.oen.plugin.step.haad.i18n.OenHaadStepI18n;

/**
 * Step to process responses for the Shafafiya post office service.
 * 
 * @author [System Integration]
 */
@HandledEventTypes(HaadAcknowledgmentReceivedEvent.class)
public class HaadProcessResponseStep extends BaseStep implements HaadMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(HaadProcessResponseStep.class);

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      processResponse(event, event.getMessageContext());
   }

   /**
    * Creates JAXBElement and calls processResponse according to its instance type
    * 
    * @param event
    * @param messageContext
    * @throws GeneralMessageLevelTypeConversionException
    */
   private void processResponse(OpenEngineEvent event, MessageContext messageContext) throws GeneralMessageLevelTypeConversionException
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
         //nothing to process on UploadTransactionResponse.  handled instead by NotifyUploadResultStep
      }
      else if (responseXml.getValue() instanceof SearchTransactionsResponse)
      {
         processResponse(event, messageContext, (SearchTransactionsResponse) responseXml.getValue());
      }
      else if (responseXml.getValue() instanceof DownloadTransactionFileResponse)
      {
         processResponse(event, messageContext, (DownloadTransactionFileResponse) responseXml.getValue());
      }
      else if (responseXml.getValue() instanceof SetTransactionDownloadedResponse)
      {
         //nothing to process on SetTransactionDownloadedResponse.
      }
      else
      {
         throw new IllegalArgumentException(OenHaadStepI18n.get("oen.step.haad.HaadProcessResponseStep.err.unsuppoerted_transaction"));
      }
   }

   /**
    * Sets all file IDs that are found to message headers.
    * 
    * @param event
    * @param messageContext
    * @param response
    */
   public void processResponse(OpenEngineEvent event, MessageContext messageContext, SearchTransactionsResponse response)
   {
      String foundTransactionsXml = response.getFoundTransactions();
      List<String> fileIds = new ArrayList<String>();
      // Check for empty xml file. Empty file is valid, but do not process it.
      if (!StringUtils.isBlank(foundTransactionsXml))
      {
         Document doc = XMLUtilities.getDocument(foundTransactionsXml);
         // Check for null document. Null returned in case of malformed xml
         if (doc != null)
         {
            int numberOfElements = XMLUtilities.getElementCountByName(doc, "/Files/File");

            for (int i = 1; i <= numberOfElements; ++i)
            {
               // Check for null FileID value. 
               String fileId = XMLUtilities.getAttributeValueByName(doc, "/Files/File[" + i + "]", "FileID");
               if (!StringUtils.isBlank(fileId))
               {
                  fileIds.add(fileId);
               }
               else
               {
                  if (log.isWarnEnabled())
                  {
                     log.warn(OenHaadStepI18n.get("oen.step.haad.HaadProcessResponseStep.err.null_file_id"), event, event.getName());
                  }
               }
            }
         }
         else
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenHaadStepI18n.get("oen.step.haad.HaadProcessResponseStep.err.malformed_xml"), event, event.getName());
            }
         }
      }
      MessageHeaders messageExchangeHeaders = messageContext.getMessageExchange().getMessageHeaders();
      // Set all the file ids that are found, even if they do not relate to the current transaction auth id.
      messageExchangeHeaders.set(MESSAGE_HEADER_HAAD_RESPONSE_FILE_IDS, fileIds.toArray(new String[fileIds.size()]));
   }

   /**
    * Stores fileName and file content to message header
    * 
    * @param event
    *           used to get domain name.
    * @param response
    *           used to retrieve file name and file.
    * @see HaadPriorAuthorizationDelegate#call(String)
    */
   private void processResponse(OpenEngineEvent event, MessageContext messageContext, DownloadTransactionFileResponse response)
   {
      String fileName = response.getFileName();
      byte[] file = response.getFile();

      FlowMessageContext context = MessageContextUtils.getSplitMessage(messageContext, HaadCheckDownloadsReadyStep.SPLIT_CONTEXT_LABEL);
      context.getMessageHeaders().set(MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_NAME, fileName);
      context.getMessageHeaders().set(MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_CONTENT, file);
   }
}
