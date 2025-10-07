package com.cerner.fsi.oen.plugin.step.core.receiveack;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes( { AcknowledgmentReceivedEvent.class, NonacknowledgmentReceivedException.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.relayacknowledgmentstep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.relayacknowledgmentstep.description")
public class RelayAcknowledgmentStep extends BaseStep
{
   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      AckMessageContext messageContext;

      if (event instanceof AcknowledgmentReceivedEvent)
      {
         messageContext = ((AcknowledgmentReceivedEvent) event).getMessageContext();
      }
      else if (event instanceof NonacknowledgmentReceivedException)
      {
         messageContext = ((NonacknowledgmentReceivedException) event).getMessageContext();
      }
      else
      {
         throw new IllegalArgumentException(event.toString());
      }

      relayAck(messageContext);
   }

   /**
    * @param ackMessage
    */
   private void relayAck(AckMessageContext ackMessage)
   {
      SourceMessageContext sourceMessageContext = MessageContextUtils.getSourceMessage(ackMessage);
      sourceMessageContext.transformAckMessagePayload(MessagePayloadBuilder.copy(ackMessage.getMessagePayload()));
   }

}
