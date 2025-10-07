package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.context.OenContext;

public abstract class BaseConnectionLevelEvent extends BaseEndpointLevelEvent implements ConnectionLevelEvent
{
   private Connection<?> connection;

   public BaseConnectionLevelEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseConnectionLevelEvent(Connection<?> connection)
   {
      super(connection.getEndpoint());
      this.connection = connection;
   }

   @Override
   public Connection<?> getConnection()
   {
      return connection;
   }

   @Override
   public Nameable getLevelObject()
   {
      return getConnection();
   }
}
