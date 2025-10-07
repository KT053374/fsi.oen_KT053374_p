package com.cerner.fsi.oen.plugin.step.core.message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes({ ProcessLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.splitmessagestep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.splitmessagestep.description")
public class SplitMessageStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(SplitMessageStep.class);

   @Property
   private volatile String splitLabel;

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws InterruptedException
   {
      splitMessage(event, event.getMessageContext());
   }

   private void splitMessage(OpenEngineEvent event, FlowMessageContext messageContext) throws InterruptedException
   {
      if (messageContext.isSkipped())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenCoreStepI18n.get("oen.step.split_message.skip_message", event, messageContext));
         }

         return;
      }

      String splitLabel = getSplitLabel();

      FlowMessageContext splitMessage = messageContext.split(splitLabel);

      if (log.isDebugEnabled())
      {
         log.debug("[splitMessage = " + splitMessage + "]");
      }

      getStepManager(event).submitEvent(new MessageSplitEvent(splitMessage));
   }

   public String getSplitLabel()
   {
      return splitLabel;
   }

   public void setSplitLabel(String splitLabel)
   {
      this.splitLabel = splitLabel;
   }
}
