package com.cerner.fsi.oen.model.comchannel;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseChannelLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.comchannelclosedevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.comchannelclosedevent.description")
public class ComChannelClosedEvent extends BaseChannelLevelEvent
{
   public ComChannelClosedEvent(ComChannel channel)
   {
      super(channel);
   }

   public ComChannelClosedEvent(OenContext oenContext)
   {
      super(oenContext);
   }
}
