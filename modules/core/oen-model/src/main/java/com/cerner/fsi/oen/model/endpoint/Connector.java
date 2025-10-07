package com.cerner.fsi.oen.model.endpoint;

import com.cerner.fsi.oen.model.EndpointLevelObject;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.subscription.SubscribableEventHandler;

public interface Connector extends EndpointLevelObject, SubscribableEventHandler<OpenEngineEvent>, Runnable
{
   void activate() throws InterruptedException;

   void inactivate() throws InterruptedException;

   boolean isActive();

   ConnectionAdapter<?> getConnectionAdapter();
}
