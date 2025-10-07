
package com.cerner.fsi.oen.plugin.step.core.message;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes({ ProcessLevelEvent.class, MessageLevelEvent.class })
public class DeferMessageStep extends BaseStep
{
   public static final long DEFAULT_DEFER_TIME = 10000; //10 seconds
   
   //TODO: even though OE Manager can't display these yet, adding the i18n for when it can
   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "com.cerner.fsi.oen.plugin.step.core.message.DeferMessageStep.deferTime.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "com.cerner.fsi.oen.plugin.step.core.message.DeferMessageStep.deferTime.description")
   @PropertyRequired(false)
   private volatile Long deferTime = checkSystemPropertyOverride(DEFAULT_DEFER_TIME);
   
   protected void handleEvent(ProcessLevelEvent event)
   {
      deferMessage(event.getMessageContext());
   }

   protected void handleEvent(MessageLevelEvent event)
   {
      deferMessage(event.getMessageContext());
   }
   
   private void deferMessage(MessageContext messageContext)
   {
      if (messageContext != null)
      {
         SourceMessageContext sourceMessage = MessageContextUtils.getSourceMessage(messageContext);
         
         sourceMessage.defer(deferTime);
      }
   }
   
   public Long getDeferTime()
   {
      return this.deferTime;
   }
   
   public void setDeferTime(Long deferTime)
   {
      this.deferTime = checkSystemPropertyOverride(deferTime);
   }
   
   private static Long checkSystemPropertyOverride(Long setValue)
   {
      String propVal = System.getProperty("com.cerner.fsi.oen.plugin.step.core.message.DeferMessageStep.deferTime");
      if(propVal != null)
      {
         try
         {
            long value = Long.parseLong(propVal);
            return value;
         }
         catch(NumberFormatException e)
         {
            e.printStackTrace();
         }
      }
      
      return setValue;
   }
}
