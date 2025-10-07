package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.MessageContext;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalmessagelevelexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalmessagelevelexception.description")
public class GeneralMessageLevelException extends BaseMessageLevelException
{
   private static final long serialVersionUID = -3972344368080961876L;

   public GeneralMessageLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public GeneralMessageLevelException(Exception parentException, MessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public GeneralMessageLevelException(MessageContext messageContext)
   {
      super(messageContext);
   }

   public GeneralMessageLevelException(String message, MessageContext messageContext)
   {
      super(message, messageContext);
   }
}
