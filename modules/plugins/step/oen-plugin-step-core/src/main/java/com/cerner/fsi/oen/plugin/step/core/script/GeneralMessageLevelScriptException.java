package com.cerner.fsi.oen.plugin.step.core.script;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.event.GeneralMessageLevelException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.generalmessagelevelscriptexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.generalmessagelevelscriptexception.description")
public class GeneralMessageLevelScriptException extends GeneralMessageLevelException
{
   private static final long serialVersionUID = -2118680785816351273L;

   public GeneralMessageLevelScriptException(OenContext oenContext)
   {
      super(oenContext);
   }
   
   public GeneralMessageLevelScriptException(Exception parentException, MessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public GeneralMessageLevelScriptException(MessageContext messageContext)
   {
      super(messageContext);
   }

   public GeneralMessageLevelScriptException(String message, MessageContext messageContext)
   {
      super(message, messageContext);
   }
}
