package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.model.ChannelLevelObject;
import com.cerner.fsi.oen.model.comchannel.ComChannel;

public interface ChannelLevelEvent extends OpenEngineEvent, ChannelLevelObject
{
   ComChannel getComChannel();
}
