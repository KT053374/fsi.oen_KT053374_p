package com.cerner.fsi.oen.model.comchannel;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseChannelLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.comchannelopenedevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.comchannelopenedevent.description")
public class ComChannelOpenedEvent extends BaseChannelLevelEvent
{
   public ComChannelOpenedEvent(ComChannel channel)
   {
      super(channel);
   }

   public ComChannelOpenedEvent(OenContext oenContext)
   {
      super(oenContext);
   }
}
