package com.cerner.fsi.oen.plugin.step.core.script;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.generalprocesslevelscriptexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.generalprocesslevelscriptexception.description")
public class GeneralProcessLevelScriptException extends GeneralProcessLevelException
{
   private static final long serialVersionUID = -7066176858532159744L;

   public GeneralProcessLevelScriptException(OenContext oenContext)
   {
      super(oenContext);
   }

   public GeneralProcessLevelScriptException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public GeneralProcessLevelScriptException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public GeneralProcessLevelScriptException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }
}
