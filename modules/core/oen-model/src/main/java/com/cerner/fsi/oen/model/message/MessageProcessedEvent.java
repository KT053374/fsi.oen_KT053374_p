package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messageprocessedevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messageprocessedevent.description")
public class MessageProcessedEvent extends BaseProcessLevelEvent
{
   public MessageProcessedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public MessageProcessedEvent(FlowMessageContext messageContext)
   {
      super(messageContext);
   }
}
