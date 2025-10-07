package com.cerner.fsi.oen.plugin.step.haad;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.ArrayUtils;

import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.haad.delegate.HaadPriorAuthorizationDelegate;
import com.cerner.system.code.Codes;
import com.cerner.system.enterprise.client.DomainCallException;

@HandledEventTypes({ HaadDownloadReadyStatusEvent.class })
public class HaadSaveDownloadStep extends BaseStep implements HaadMessageHeaderConstants
{
   private MillenniumSupport millenniumSupport = new MillenniumSupport();

   @Override
   public void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      HaadDownloadReadyStatusEvent downloadReadyStatusEvent = (HaadDownloadReadyStatusEvent) event;

      FlowMessageContext messageContext = downloadReadyStatusEvent.getMessageContext();
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      
      String fileName = (String) messageHeaders.get(MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_NAME);
      byte[] file = (byte[]) messageHeaders.get(MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_CONTENT);
      String fileId = downloadReadyStatusEvent.getFileId();
      double siHaadFilePollId = (((messageHeaders.get(MESSAGE_HEADER_FILE_POLL_ID)) == null) ? 0
            : ((Number) messageHeaders.get(MESSAGE_HEADER_FILE_POLL_ID)).doubleValue());

      if (StringUtils.isBlank(fileName)|| ArrayUtils.isEmpty(file))
      {
         //if the download failed, don't call the EJS
         return;
      }

      try
      {
         // if delegate returns false
         if(!new HaadPriorAuthorizationDelegate(fileName, file, fileId, siHaadFilePollId, null).call(millenniumSupport.getDomain(event.getOenContext())))
         {
            // throw new HaadSaveDownloadException
        	 
            String domain = new MillenniumSupport().getDomain(event.getOenContext());
        	 
            SiHaadTransaction.Builder siHaadTractionBuilder = new SiHaadTransaction.Builder()
                    .siHaadTransactionId(((Number)messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID)).longValue())
                    .statusCode(Codes.getCodeSet(Codes.constructCodeSetId(domain, 4003346)).getCode("ROUTE_ERROR"));
        	 
            SiHaadTransactionDBManager.getInstance(domain).updateSiHaadTransaction(siHaadTractionBuilder.build());
        	 
            messageContext.getMessageExchange().getMessageHeaders().set(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, "ROUTE_ERROR");
            throw new HaadSaveDownloadException(messageContext);
         }
      }
      catch (DomainCallException e)
      {
         throw new HaadSaveDownloadException(e, messageContext);
      }

      getStepManager(event).submitEvent(new HaadDownloadSavedEvent(messageContext, fileId));
   }
}
