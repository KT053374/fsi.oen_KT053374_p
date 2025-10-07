package com.cerner.fsi.oen.plugin.step.core.message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageNotSentException;
import com.cerner.fsi.oen.model.message.SendException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.core.receiveack.ReceiveAcknowledgmentException;

@HandledEventTypes({ ReceiveAcknowledgmentException.class, AcknowledgmentReceivedException.class, SendException.class,
      ResendMessageException.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.resendmessagestep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.resendmessagestep.description")
public class ResendMessageStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(ResendMessageStep.class);

   @Override
   protected void handleEvent(MessageLevelEvent event) throws ResendMessageException, MessageNotSentException, InterruptedException
   {
      if (event instanceof SendException)
      {
         SendException sendMessageException = (SendException) event;

         resendMessage(event, sendMessageException.getEndpoint(), sendMessageException.getMessageContext());
      }
      else if (event instanceof ResendMessageException)
      {
         ResendMessageException resendMessageException = (ResendMessageException) event;

         resendMessage(event, resendMessageException.getEndpoint(), resendMessageException.getMessageContext());
      }
      else if (event instanceof ReceiveAcknowledgmentException)
      {
         ReceiveAcknowledgmentException receiveAckException = (ReceiveAcknowledgmentException) event;

         resendMessage(event, receiveAckException.getEndpoint(), receiveAckException.getMessageContext().getFlowMessage());
      }
      else if (event instanceof AcknowledgmentReceivedException)
      {
         AcknowledgmentReceivedException ackReceivedException = (AcknowledgmentReceivedException) event;

         resendMessage(event, ackReceivedException.getEndpoint(), ((AcknowledgmentReceivedException) event).getAckSubjectMessage()
               .getFlowMessage());
      }
      else
      {
         throw new IllegalArgumentException(event.toString());
      }
   }

   private void resendMessage(OpenEngineEvent event, DestinationEndpoint destinationEndpoint, FlowMessageContext messageContext)
         throws ResendMessageException, MessageNotSentException, InterruptedException
   {
      try
      {
         destinationEndpoint.send(messageContext);
      }
      catch (MessageNotSentException e)
      {
         throw e;
      }
      catch (SendException e)
      {
         ResendMessageException resendMessageException = new ResendMessageException(e, destinationEndpoint, messageContext);
         resendMessageException.getExceptionCascade().add(e);

         throw resendMessageException;
      }
   }
}
