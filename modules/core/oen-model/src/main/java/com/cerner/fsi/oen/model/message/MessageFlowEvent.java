package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messageflowevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messageflowevent.description")
public class MessageFlowEvent extends BaseProcessLevelEvent
{
   public MessageFlowEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public MessageFlowEvent(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   @Override
   public FlowMessageContext getMessageContext()
   {
      return (FlowMessageContext) super.getMessageContext();
   }
}
