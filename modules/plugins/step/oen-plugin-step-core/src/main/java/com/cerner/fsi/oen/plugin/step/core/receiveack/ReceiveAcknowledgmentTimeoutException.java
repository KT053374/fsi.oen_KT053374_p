package com.cerner.fsi.oen.plugin.step.core.receiveack;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.receiveacknowledgmenttimeoutexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.receiveacknowledgmenttimeoutexception.description")
public class ReceiveAcknowledgmentTimeoutException extends ReceiveAcknowledgmentException
{
   private static final long serialVersionUID = 3791357291963164938L;

   public ReceiveAcknowledgmentTimeoutException(DestinationMessageContext sentMessage)
   {
      super(sentMessage);
   }

   public ReceiveAcknowledgmentTimeoutException(Exception parentException, DestinationMessageContext sentMessage)
   {
      super(parentException, sentMessage);
   }

   public ReceiveAcknowledgmentTimeoutException(OenContext oenContext)
   {
      super(oenContext);
   }

   public ReceiveAcknowledgmentTimeoutException(String message, DestinationMessageContext sentMessage)
   {
      super(message, sentMessage);
   }
}
