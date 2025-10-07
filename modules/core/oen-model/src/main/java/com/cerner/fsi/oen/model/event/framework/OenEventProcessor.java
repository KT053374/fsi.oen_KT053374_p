package com.cerner.fsi.oen.model.event.framework;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.framework.broadcaster.OpenEngineEventBroadcaster;

public interface OenEventProcessor
{
   void submitEvent(OpenEngineEvent event) throws InterruptedException;

   void setEventBroadcaster(OpenEngineEventBroadcaster broadcaster);
}
