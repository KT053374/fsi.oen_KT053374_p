package com.cerner.fsi.oen.plugin.step.esi;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.esi.i18n.OenEsiStepI18n;

@TypeDisplay(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.event.millenniumloginstepexception.display")
@TypeDescription(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.event.millenniumloginstepexception.description")
public class MillenniumLoginStepException extends BaseProcessLevelException
{
   private static final long serialVersionUID = 8507090470148149130L;

   public MillenniumLoginStepException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public MillenniumLoginStepException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public MillenniumLoginStepException(OenContext oenContext)
   {
      super(oenContext);
   }

   public MillenniumLoginStepException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }
}
