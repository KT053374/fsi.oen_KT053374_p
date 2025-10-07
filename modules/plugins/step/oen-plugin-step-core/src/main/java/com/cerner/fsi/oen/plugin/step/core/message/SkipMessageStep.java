package com.cerner.fsi.oen.plugin.step.core.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes({ ProcessLevelEvent.class, MessageLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.skipmessagestep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.skipmessagestep.description")
public class SkipMessageStep extends BaseStep
{
   protected void handleEvent(ProcessLevelEvent event)
   {
      skipMessage(event.getMessageContext());
   }

   protected void handleEvent(MessageLevelEvent event)
   {
      skipMessage(event.getMessageContext());
   }

   private void skipMessage(MessageContext messageContext)
   {
      if (messageContext != null)
      {
         FlowMessageContext flowMessage = MessageContextUtils.getFlowMessage(messageContext);
         if (flowMessage != null)
         {
            flowMessage = flowMessage.getRootSplitParentMessage();
            flowMessage.skip();
         }
      }
   }
}
