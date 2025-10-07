package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;

public class BaseChannelLevelEvent extends BaseOpenEngineEvent implements ChannelLevelEvent
{
   private ComChannel channel;

   public BaseChannelLevelEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseChannelLevelEvent(ComChannel channel)
   {
      super(channel.getOenContext());
      this.channel = channel;
   }

   @Override
   public ComChannel getComChannel()
   {
      return channel;
   }

   public void setComChannel(ComChannel channel)
   {
      this.channel = channel;
   }

   @Override
   public Nameable getLevelObject()
   {
      return getComChannel();
   }
}
