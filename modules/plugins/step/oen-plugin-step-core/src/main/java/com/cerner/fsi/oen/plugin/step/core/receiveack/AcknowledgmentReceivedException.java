package com.cerner.fsi.oen.plugin.step.core.receiveack;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.plugin.step.core.BaseAcknowledgmentException;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.acknowledgmentreceivedexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.acknowledgmentreceivedexception.description")
public class AcknowledgmentReceivedException extends BaseAcknowledgmentException
{
   private static final long serialVersionUID = 8979858675409610610L;

   public AcknowledgmentReceivedException(OenContext oenContext)
   {
      super(oenContext);
   }

   public AcknowledgmentReceivedException(AckMessageContext ackMessage)
   {
      super(ackMessage);
   }

   public AcknowledgmentReceivedException(Exception parentException, AckMessageContext ackMessage)
   {
      super(parentException, ackMessage);
   }

   public AcknowledgmentReceivedException(String message, AckMessageContext ackMessage)
   {
      super(message, ackMessage);
   }

   public DestinationMessageContext getAckSubjectMessage()
   {
      return (DestinationMessageContext) super.getAckSubjectMessage();
   }

   public DestinationEndpoint getEndpoint()
   {
      return (DestinationEndpoint) super.getEndpoint();
   }
}
