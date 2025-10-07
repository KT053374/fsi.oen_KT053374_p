package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction.Builder;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.audit.AuditMessageHeaderConstants;

@HandledEventTypes({ MessageLevelEvent.class })
public class HaadStoreUploadMessageLogIdStep extends BaseStep implements AuditMessageHeaderConstants, HaadMessageHeaderConstants
{
   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      updateTransactionMessageLogIds(event, event.getMessageContext());
   }

   private void updateTransactionMessageLogIds(OpenEngineEvent event, MessageContext messageContext) throws InterruptedException
   {
      String domain = new MillenniumSupport().getDomain(event.getOenContext());
      Builder siHaadTractionBuilder = new SiHaadTransaction.Builder();
      
      final MessageHeaders messageHeaders;
      final MessageHeaders ackMessageHeaders;

      final AckMessageContext ackMessageContext = getAck(messageContext);
      if (ackMessageContext != null)
      {
         messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
         ackMessageHeaders = ackMessageContext.getMessageHeaders();
      }
      else
      {
         messageHeaders = messageContext.getMessageHeaders();
         ackMessageHeaders = null;
      }
      
      // retrieve request si_message_log id if exists
      Long requestSiMessageLogId = (messageHeaders.get(MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
               null : ((Number) messageHeaders.get(MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());
      
      // retrieve response si_message_log id if exists    
      Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
            ((Number) ackMessageHeaders.get(MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
      
      if (requestSiMessageLogId != null)
      {
         siHaadTractionBuilder.submitMsgLogId(requestSiMessageLogId);
      }
     
      if (responseSiMessageLogId!= null)
      {
         siHaadTractionBuilder.submitRespMsgLogId(responseSiMessageLogId);
      }
      
      if(requestSiMessageLogId != null || responseSiMessageLogId != null)
      {
         siHaadTractionBuilder.siHaadTransactionId(((Number) messageContext.getMessageHeaders().get(
               MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID)).longValue());
         
         try
         {
            SiHaadTransactionDBManager.getInstance(domain).updateSiHaadTransaction(siHaadTractionBuilder.build());
         }
         catch(Exception e)
         {
            getStepManager(event).submitEvent(new HaadUpdateTroubleshootingInfoException(e, MessageContextUtils.getFlowMessage(messageContext)));
         }
      }
   }
   
   private AckMessageContext getAck(MessageContext messageContext)
   {
      AckMessageContext ack = null;

      if (messageContext instanceof AckMessageContext)
      {
         ack = (AckMessageContext) messageContext;
      }
      else if (messageContext instanceof DestinationMessageContext)
      {
         ack = ((DestinationMessageContext) messageContext).getAckMessageContext();
      }

      return ack;
   }
}
