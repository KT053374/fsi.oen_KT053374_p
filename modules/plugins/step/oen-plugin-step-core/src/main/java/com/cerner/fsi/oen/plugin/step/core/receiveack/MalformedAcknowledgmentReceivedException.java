package com.cerner.fsi.oen.plugin.step.core.receiveack;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.malformedacknowledgmentreceivedexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.malformedacknowledgmentreceivedexception.description")
public class MalformedAcknowledgmentReceivedException extends AcknowledgmentReceivedException
{
   private static final long serialVersionUID = 8979858675409610610L;

   public MalformedAcknowledgmentReceivedException(Exception parentException, AckMessageContext ackMessage)
   {
      super(parentException, ackMessage);
   }

   public MalformedAcknowledgmentReceivedException(AckMessageContext ackMessage)
   {
      super(ackMessage);
   }

   public MalformedAcknowledgmentReceivedException(OenContext oenContext)
   {
      super(oenContext);
   }

   public MalformedAcknowledgmentReceivedException(String message, AckMessageContext ackMessage)
   {
      super(message, ackMessage);
   }
}
