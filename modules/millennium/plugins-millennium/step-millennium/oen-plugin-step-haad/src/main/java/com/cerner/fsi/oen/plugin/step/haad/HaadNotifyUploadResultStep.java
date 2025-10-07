package com.cerner.fsi.oen.plugin.step.haad;

import https.www_shafafiya_org.v2.UploadTransactionResponse;

import javax.xml.bind.JAXBElement;

import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.GeneralMessageLevelException;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.haad.delegate.HaadNotifyUploadResultDelegate;
import com.cerner.system.code.Codes;
import com.cerner.system.enterprise.client.DomainCallException;

/**
 * Step to notify upload result
 * @author Brad Arndt
 * @author [System Integration]
 *
 */
@HandledEventTypes({ MessageLevelEvent.class})
public class HaadNotifyUploadResultStep extends BaseStep implements HaadMessageHeaderConstants
{
   private MillenniumSupport millenniumSupport = new MillenniumSupport();
   private static final String communicationFailureCdf = "COMMFAILURE";

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      notifyUploadResult(event);
   }

   /**
    * Creates delegate object with information passed in from the event and sends call.
    * @throws GeneralMessageLevelException 
    * 
    * @see HaadNotifyUploadResultDelegate#call(String)
    */
   private void notifyUploadResult(OpenEngineEvent event) throws GeneralMessageLevelException 
   {
      MessageLevelEvent messageEvent = (MessageLevelEvent) event;
      MessageContext messageContext =  messageEvent.getMessageContext();
      String uploadTransactionResult;
      String errorMessage;
      byte[] errorReport = null;
      
      try
      {
         JAXBElement<?> element = messageContext.getMessagePayload().getContent(JAXBElement.class);
            
         if(element != null && UploadTransactionResponse.class.equals(element.getDeclaredType()))
         {
            UploadTransactionResponse response = (UploadTransactionResponse) element.getValue();
            uploadTransactionResult = String.valueOf(response.getUploadTransactionResult());
            errorMessage = response.getErrorMessage(); 
            errorReport = response.getErrorReport();
         }
         else
         {
            uploadTransactionResult = communicationFailureCdf;
            errorMessage = Codes.getCodeSet(Codes.constructCodeSetId(millenniumSupport.getDomain(event.getOenContext()), 4003365)).getCode(uploadTransactionResult).getDisplay(); 
         }
         
         new HaadNotifyUploadResultDelegate((String) messageContext.getMessageHeaders().get(
               HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_AUTH_ID), 
               uploadTransactionResult, errorMessage, errorReport, 
               ((Number) messageContext.getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_NBR)).doubleValue()
               , null)
         .call(millenniumSupport.getDomain(event.getOenContext()));
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralMessageLevelTypeConversionException(e, messageContext);
      }
      catch (DomainCallException e)
      {
         throw new GeneralMessageLevelException (e, messageContext);
      }
   }
}
