package com.cerner.fsi.oen.plugin.step.core.receiveack;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.nonacknowledgmentreceivedexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.nonacknowledgmentreceivedexception.description")
public class NonacknowledgmentReceivedException extends AcknowledgmentReceivedException
{
   private static final long serialVersionUID = 433802143441147557L;

   public NonacknowledgmentReceivedException(Exception parentException, AckMessageContext ackMessage)
   {
      super(parentException, ackMessage);
   }

   public NonacknowledgmentReceivedException(AckMessageContext ackMessage)
   {
      super(ackMessage);
   }

   public NonacknowledgmentReceivedException(OenContext oenContext)
   {
      super(oenContext);
   }

   public NonacknowledgmentReceivedException(String message, AckMessageContext ackMessage)
   {
      super(message, ackMessage);
   }
}
