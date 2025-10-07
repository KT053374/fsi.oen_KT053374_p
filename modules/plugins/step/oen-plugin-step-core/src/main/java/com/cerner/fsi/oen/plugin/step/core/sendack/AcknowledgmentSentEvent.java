package com.cerner.fsi.oen.plugin.step.core.sendack;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.core.BaseAcknowledgmentEvent;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.acknowledgmentsentevent.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.acknowledgmentsentevent.description")
public class AcknowledgmentSentEvent extends BaseAcknowledgmentEvent
{
   public AcknowledgmentSentEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public AcknowledgmentSentEvent(AckMessageContext messageContext)
   {
      super(messageContext);
   }
}
