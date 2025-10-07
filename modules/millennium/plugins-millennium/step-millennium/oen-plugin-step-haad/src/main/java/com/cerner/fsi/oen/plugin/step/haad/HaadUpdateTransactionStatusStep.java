package com.cerner.fsi.oen.plugin.step.haad;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.haad.i18n.OenHaadStepI18n;
import com.cerner.system.code.Codes;

@HandledEventTypes({ ProcessLevelEvent.class, MessageLevelEvent.class })
public class HaadUpdateTransactionStatusStep extends BaseStep implements HaadMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(HaadUpdateTransactionStatusStep.class);
   
   @Property
   private volatile String statusCodeCDF;

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      updateTransactionStatus(event, event.getMessageContext());
   }

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      updateTransactionStatus(event, event.getMessageContext());
   }

   private void updateTransactionStatus(OpenEngineEvent event, MessageContext messageContext)
   {
      if(MessageContextUtils.getFlowMessage(messageContext).isSkipped())
      {
         if(log.isDebugEnabled())
         {
            log.debug(OenHaadStepI18n.get("oen.step.haad.HaadUpdateTransactionStatusStep.message_skipped"), messageContext);
         }
         return;
      }
      
      String domain = new MillenniumSupport().getDomain(event.getOenContext());
      
      SiHaadTransaction.Builder siHaadTractionBuilder = new SiHaadTransaction.Builder()
                                       .siHaadTransactionId(((Number)messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID)).longValue())
                                       .statusCode(Codes.getCodeSet(Codes.constructCodeSetId(domain, 4003346)).getCode(statusCodeCDF));
      
      if(statusCodeCDF.equals("UPLOADED"))
      {
         siHaadTractionBuilder.uploadDtTm(new Date());
      }    
      else if(statusCodeCDF.equals("COMPLETED") || statusCodeCDF.equals("UPLD_FAILED"))
      {
         siHaadTractionBuilder.completedDtTm(new Date());
      }
      
      SiHaadTransactionDBManager.getInstance(domain)
            .updateSiHaadTransaction(siHaadTractionBuilder.build());

      messageContext.getMessageExchange().getMessageHeaders().set(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, statusCodeCDF);
   }

   public String getStatusCodeCDF()
   {
      return statusCodeCDF;
   }

   public void setStatusCodeCDF(String statusCodeCDF)
   {
      this.statusCodeCDF = statusCodeCDF;
   }
}
