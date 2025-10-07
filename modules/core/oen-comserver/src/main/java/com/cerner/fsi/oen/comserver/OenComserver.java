package com.cerner.fsi.oen.comserver;

import com.cerner.fsi.oen.common.state.Describable;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.work.OenWork;
import com.cerner.fsi.oen.work.WorkManager;

public interface OenComserver extends OenEventSubscriptionRegistry, OenContextual, Nameable, Describable
{
   void load() throws Exception;

   void start() throws Exception;

   void stop() throws Exception;

   void clear();

   boolean isLoaded();

   boolean isLoading();

   boolean isStarting();

   boolean isStarted();

   boolean isStopping();

   boolean isStopped();

   boolean isError();

   boolean isRemotingEnabled();

   WorkManager<OenWork> getWorkManager();
}