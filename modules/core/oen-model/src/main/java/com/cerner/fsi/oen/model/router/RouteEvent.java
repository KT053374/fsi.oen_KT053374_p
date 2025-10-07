package com.cerner.fsi.oen.model.router;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.routeevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.routeevent.description")
public class RouteEvent extends BaseProcessLevelEvent
{
   public RouteEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public RouteEvent(FlowMessageContext messageContext)
   {
      super(messageContext);
   }
}
