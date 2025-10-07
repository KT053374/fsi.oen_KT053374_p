package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;

public abstract class BaseChannelLevelException extends OpenEngineException implements ChannelLevelEvent
{
   private static final long serialVersionUID = 543588410589656108L;

   private ComChannel channel;

   public BaseChannelLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseChannelLevelException(Exception parentException, ComChannel channel)
   {
      super(parentException, channel.getOenContext());
      this.channel = channel;
   }

   public BaseChannelLevelException(String message, ComChannel channel)
   {
      super(message, channel.getOenContext());
      this.channel = channel;
   }

   public BaseChannelLevelException(ComChannel channel)
   {
      super(channel.getOenContext());
      this.channel = channel;
   }

   @Override
   public ComChannel getComChannel()
   {
      return channel;
   }

   @Override
   public Nameable getLevelObject()
   {
      return getComChannel();
   }
}
