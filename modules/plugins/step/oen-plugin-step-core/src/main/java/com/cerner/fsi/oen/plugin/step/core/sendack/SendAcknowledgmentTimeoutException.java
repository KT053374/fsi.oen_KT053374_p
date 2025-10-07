package com.cerner.fsi.oen.plugin.step.core.sendack;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.sendacknowledgmenttimeoutexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.sendacknowledgmenttimeoutexception.description")
public class SendAcknowledgmentTimeoutException extends SendAcknowledgmentException
{
   private static final long serialVersionUID = 4781367091412199909L;

   public SendAcknowledgmentTimeoutException(OenContext oenContext)
   {
      super(oenContext);
   }

   public SendAcknowledgmentTimeoutException(AckMessageContext acknowledgment)
   {
      super(acknowledgment);
   }

   public SendAcknowledgmentTimeoutException(Exception parentException, AckMessageContext acknowledgment)
   {
      super(parentException, acknowledgment);
   }

   public SendAcknowledgmentTimeoutException(String message, AckMessageContext acknowledgment)
   {
      super(message, acknowledgment);
   }
}
