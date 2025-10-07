package com.cerner.fsi.oen.plugin.step.core;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.event.GeneralMessageLevelException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.generalmessageleveltypeconversionexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.generalmessageleveltypeconversionexception.description")
public class GeneralMessageLevelTypeConversionException extends GeneralMessageLevelException
{
   private static final long serialVersionUID = -3443220804802857954L;

   public GeneralMessageLevelTypeConversionException(OenContext oenContext)
   {
      super(oenContext);
   }
   
   public GeneralMessageLevelTypeConversionException(Exception parentException, MessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public GeneralMessageLevelTypeConversionException(MessageContext messageContext)
   {
      super(messageContext);
   }

   public GeneralMessageLevelTypeConversionException(String message, MessageContext messageContext)
   {
      super(message, messageContext);
   }
}
