package com.cerner.fsi.oen.model;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.comchannel.ComChannel;

public interface ChannelLevelObject extends Nameable
{
   ComChannel getComChannel();
}
