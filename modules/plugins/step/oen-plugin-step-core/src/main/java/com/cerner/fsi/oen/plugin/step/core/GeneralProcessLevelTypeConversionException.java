package com.cerner.fsi.oen.plugin.step.core;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.generalprocessleveltypeconversionexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.generalprocessleveltypeconversionexception.description")
public class GeneralProcessLevelTypeConversionException extends GeneralProcessLevelException
{
   private static final long serialVersionUID = -5363406285644964329L;

   public GeneralProcessLevelTypeConversionException(OenContext oenContext)
   {
      super(oenContext);
   }

   public GeneralProcessLevelTypeConversionException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public GeneralProcessLevelTypeConversionException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public GeneralProcessLevelTypeConversionException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }
}
