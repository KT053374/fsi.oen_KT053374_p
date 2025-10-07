package com.cerner.fsi.oen.plugin.step.core.confirmack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.DisconnectException;
import com.cerner.fsi.oen.model.connection.ReleaseConnectionException;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.conversation.ReadException;
import com.cerner.fsi.oen.model.event.ConversationLevelEvent;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.core.receiveack.ReceiveAcknowledgmentException;

@HandledEventTypes({ AcknowledgmentReceivedException.class, ReceiveAcknowledgmentException.class, ReadException.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.cancelacknowledgment.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.cancelacknowledgment.description")
public class CancelAcknowledgmentStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(CancelAcknowledgmentStep.class);

   public CancelAcknowledgmentStep()
   {
   }

   @Override
   protected void handleEvent(ConversationLevelEvent event) throws OpenEngineException, InterruptedException
   {
      cancelAcknowledgment(event, event.getConversation());
   }

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      cancelAcknowledgment(event, event.getConversation());
   }

   private void cancelAcknowledgment(OpenEngineEvent event, Conversation<?> conversation) throws CloseConversationException,
         DisconnectException, ReleaseConnectionException, InterruptedException
   {
      conversation.cancelAcknowledgment();
      conversation.clearAcknowledgmentFlags();

      if (log.isDebugEnabled())
      {
         log.debug(OenCoreStepI18n.get("oen.step.core.ack_cancelled", event.getName(), conversation.getName()));
      }

      conversation.getConnection().release();
   }
}
