package com.cerner.fsi.oen.model.event.framework.broadcaster;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;

public interface OpenEngineEventBroadcaster
{
   void broadcastEvent(OpenEngineEvent event);
   
   void setSource(Object source);
}
