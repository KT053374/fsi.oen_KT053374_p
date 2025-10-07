package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;

@HandledEventTypes({ ProcessLevelEvent.class, MessageLevelEvent.class })
public class HaadRefreshTransactionStatusStep extends BaseStep implements HaadMessageHeaderConstants
{
   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      refreshTransactionStatus(event, event.getMessageContext());
   }

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      refreshTransactionStatus(event, event.getMessageContext());
   }

   private void refreshTransactionStatus(OpenEngineEvent event, MessageContext messageContext)
   {
      SiHaadTransaction transaction = SiHaadTransactionDBManager.getInstance(
            new MillenniumSupport().getDomain(event.getOenContext())).retrieveSiHaadTransaction(
            ((Number) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID)).longValue());

      messageContext.getMessageExchange()
            .getMessageHeaders()
            .set(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, transaction.getStatusCode().getMeaning());
   }
}
