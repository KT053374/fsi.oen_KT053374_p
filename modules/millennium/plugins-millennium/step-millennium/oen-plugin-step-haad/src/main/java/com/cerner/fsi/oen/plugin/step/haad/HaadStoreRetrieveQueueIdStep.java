package com.cerner.fsi.oen.plugin.step.haad;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.connection.comchannel.ComChannelMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.haad.i18n.OenHaadStepI18n;

@HandledEventTypes({ MessageLevelEvent.class })
public class HaadStoreRetrieveQueueIdStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(HaadStoreRetrieveQueueIdStep.class);

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      updateTransactionComChannelQueueId(event, event.getMessageContext());
   }

   private void updateTransactionComChannelQueueId(OpenEngineEvent event, MessageContext messageContext)
         throws InterruptedException
   {
      String domain = new MillenniumSupport().getDomain(event.getOenContext());


         Number[] queueIds = (Number[]) messageContext.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS);

         if (queueIds != null && queueIds.length > 0)
         {
            try
            {
               
               SiHaadTransactionDBManager.getInstance(domain)
                     .updateSiHaadTransaction(
                           new SiHaadTransaction.Builder().siHaadTransactionId(
                                 ((Number) messageContext.getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID)).longValue())
                                 .retrieveQueueId(
                                       ((Number[]) messageContext.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue())
                                 .build());
            }
            catch (Exception e)
            {
               getStepManager(event).submitEvent(
                     new HaadUpdateTroubleshootingInfoException(e, MessageContextUtils.getFlowMessage(messageContext)));
            }
         }
         else
         {
            if (log.isErrorEnabled())
            {
               log.error(OenHaadStepI18n.get("oen.step.haad.HaadStoreRetrieveQueueIdStep.no_queue_id"), messageContext);
            }

            getStepManager(event).submitEvent(new HaadUpdateTroubleshootingInfoException(
                  OenHaadStepI18n.get("oen.step.haad.HaadStoreRetrieveQueueIdStep.no_queue_id"),
                  MessageContextUtils.getFlowMessage(messageContext)));
         }
   }
}
