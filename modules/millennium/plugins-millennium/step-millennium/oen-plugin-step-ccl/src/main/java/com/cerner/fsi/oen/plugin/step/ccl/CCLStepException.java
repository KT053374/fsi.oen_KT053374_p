package com.cerner.fsi.oen.plugin.step.ccl;

import com.cerner.fsi.oen.common.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.MessageContext;

@SuppressWarnings("serial")
@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.cclstepexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.cclstepexception.description")
public class CCLStepException extends BaseMessageLevelException {

   public CCLStepException (Exception e, MessageContext messageContext)
   {
      super(e, messageContext);
   }
   
   public CCLStepException(MessageContext messageContext)
   {
      super(messageContext);
   }

}
