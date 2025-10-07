package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.context.OenContext;

public abstract class BaseConnectionLevelException extends BaseEndpointLevelException implements ConnectionLevelEvent
{
   private static final long serialVersionUID = 4653194636487310009L;

   private Connection<?> connection;

   public BaseConnectionLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseConnectionLevelException(Exception parentException, Connection<?> connection)
   {
      super(parentException, connection.getEndpoint());
      this.connection = connection;
   }

   public BaseConnectionLevelException(String message, Connection<?> connection)
   {
      super(message, connection.getEndpoint());
      this.connection = connection;
   }

   public BaseConnectionLevelException(Connection<?> connection)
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
