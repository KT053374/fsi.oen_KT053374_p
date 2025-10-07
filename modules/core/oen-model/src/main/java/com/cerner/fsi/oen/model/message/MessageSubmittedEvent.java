package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messagesubmittedevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messagesubmittedevent.description")
public class MessageSubmittedEvent extends BaseProcessLevelEvent
{
   public MessageSubmittedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public MessageSubmittedEvent(FlowMessageContext messageContext)
   {
      super(messageContext);
   }
}
