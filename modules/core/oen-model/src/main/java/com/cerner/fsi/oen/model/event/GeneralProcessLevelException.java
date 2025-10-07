package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalprocesslevelexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalprocesslevelexception.description")
public class GeneralProcessLevelException extends BaseProcessLevelException
{
   private static final long serialVersionUID = -7776201800769130172L;

   public GeneralProcessLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public GeneralProcessLevelException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public GeneralProcessLevelException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public GeneralProcessLevelException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }
}
