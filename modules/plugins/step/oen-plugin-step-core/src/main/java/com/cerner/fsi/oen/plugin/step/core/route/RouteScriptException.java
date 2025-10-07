package com.cerner.fsi.oen.plugin.step.core.route;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.core.script.GeneralProcessLevelScriptException;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.routescriptexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.routescriptexception.description")
public class RouteScriptException extends GeneralProcessLevelScriptException
{
   private static final long serialVersionUID = -4354466098078842676L;

   public RouteScriptException(OenContext oenContext)
   {
      super(oenContext);
   }

   public RouteScriptException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public RouteScriptException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public RouteScriptException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }
}
