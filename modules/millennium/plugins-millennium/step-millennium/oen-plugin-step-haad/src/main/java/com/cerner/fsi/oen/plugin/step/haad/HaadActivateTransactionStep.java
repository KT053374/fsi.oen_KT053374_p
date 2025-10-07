package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextCallback;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.haad.broker.HaadTransactionBroker;

@HandledEventTypes(ProcessLevelEvent.class)
public class HaadActivateTransactionStep extends BaseStep implements HaadMessageHeaderConstants
{
   private volatile HaadTransactionBroker haadTransactionBroker;

   public HaadActivateTransactionStep()
   {
   }

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      FlowMessageContext messageContext = event.getMessageContext();

      // Do not start a HAAD transaction if the message was skipped.
      if (messageContext.isSkipped())
      {
         return;
      }

      // Do not start HAAD transaction if the message not in polling status
      if(!"POLLING".equals(messageContext.getMessageExchange().getMessageHeaders().get(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS).toString()))
      {
         return;
      }

      haadTransactionBroker = getHaadTransactionBroker(event);

      final String account_name = (String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_LOGIN);
      final String facility_id = (String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_FACILITY_ID);

      if (haadTransactionBroker.addTransaction(account_name, facility_id))
      {
         MessageContextCallback callback = new MessageContextCallback(){
            
            @Override
            public void onProcessed()
            {
               haadTransactionBroker.removeTransaction(account_name, facility_id);
            }
         };
         
         event.getMessageContext().addMessageContextCallback(callback);
         
         getStepManager(event).submitEvent(new HaadTransactionActivatedEvent(event.getMessageContext()));
      }
   }

   private synchronized HaadTransactionBroker getHaadTransactionBroker(OpenEngineEvent event)
   {
      if (haadTransactionBroker == null)
      {
         haadTransactionBroker = event.getOenContext().getObject(HaadTransactionBroker.class);
      }
      return haadTransactionBroker;
   }
}
