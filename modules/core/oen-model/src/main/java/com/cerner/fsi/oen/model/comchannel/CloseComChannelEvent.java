package com.cerner.fsi.oen.model.comchannel;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseChannelLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.closecomchannelevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.closecomchannelevent.description")
public class CloseComChannelEvent extends BaseChannelLevelEvent
{
   public CloseComChannelEvent(ComChannel channel)
   {
      super(channel);
   }

   public CloseComChannelEvent(OenContext oenContext)
   {
      super(oenContext);
   }
}
