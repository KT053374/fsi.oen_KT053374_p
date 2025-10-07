package com.cerner.fsi.oen.kernel;

import java.util.Collection;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.model.work.OenWorkManager;

public interface OenKernel extends Nameable, OenContextual
{
   void start() throws Exception;

   void stop();

   void addComChannels(Collection<ComChannel> comChannels);

   void addComChannel(ComChannel comChannel);

   void removeComChannels(Collection<ComChannel> comChannels);

   void removeComChannel(ComChannel comChannel);

   void clearComChannels();

   Collection<ComChannel> getComChannels();

   boolean isStarted();

   OenWorkManager getOenWorkManager();
}