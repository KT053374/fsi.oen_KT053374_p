package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalchannellevelexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalchannellevelexception.description")
public class GeneralChannelLevelException extends BaseChannelLevelException
{
   private static final long serialVersionUID = -836322882344971801L;

   public GeneralChannelLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public GeneralChannelLevelException(Exception parentException, ComChannel channel)
   {
      super(parentException, channel);
   }

   public GeneralChannelLevelException(ComChannel channel)
   {
      super(channel);
   }

   public GeneralChannelLevelException(String message, ComChannel channel)
   {
      super(message, channel);
   }
}
