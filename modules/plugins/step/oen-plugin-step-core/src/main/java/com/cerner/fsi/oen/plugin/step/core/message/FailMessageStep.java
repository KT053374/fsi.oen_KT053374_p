package com.cerner.fsi.oen.plugin.step.core.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes({ ProcessLevelEvent.class, MessageLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.failmessagestep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.failmessagestep.description")
public class FailMessageStep extends BaseStep
{
   @Override
   protected void handleEvent(ProcessLevelEvent event)
   {
      failMessage(event.getMessageContext());
   }

   @Override
   protected void handleEvent(MessageLevelEvent event)
   {
      failMessage(event.getMessageContext());
   }

   private void failMessage(MessageContext messageContext)
   {
      SourceMessageContext sourceMessage = MessageContextUtils.getSourceMessage(messageContext);
      sourceMessage.fail();
   }
}
