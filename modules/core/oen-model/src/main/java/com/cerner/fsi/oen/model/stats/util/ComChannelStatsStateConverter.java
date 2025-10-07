package com.cerner.fsi.oen.model.stats.util;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.stats.ComChannelStats.ChannelState;

public class ComChannelStatsStateConverter
{
   public static int convertComChannelState(ComChannel comChannel)
   {
      switch (comChannel.getState())
      {
         case CLOSED:
            return ChannelState.CLOSED.ordinal();
         case OPENING:
            return ChannelState.OPENING.ordinal();
         case OPEN:
            return ChannelState.OPEN.ordinal();
         case PARTIAL_OPEN:
            return ChannelState.PARTIAL_OPEN.ordinal();
         case CLOSING:
            return ChannelState.CLOSING.ordinal();
         default:
            return -1;
      }
   }
}
