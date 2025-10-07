package com.cerner.fsi.oen.plugin.step.core.receiveack;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.plugin.step.core.BaseAcknowledgmentEvent;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.acknowledgmentreceivedevent.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.acknowledgmentreceivedevent.description")
public class AcknowledgmentReceivedEvent extends BaseAcknowledgmentEvent
{
   public AcknowledgmentReceivedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public AcknowledgmentReceivedEvent(AckMessageContext ackMessage)
   {
      super(ackMessage);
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
