package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.model.endpoint.Endpoint;

public abstract class BaseAsynchronousConnectionAdapter<P extends AsynchronousConnectionProperties> extends
      BasePushBasedConnectionAdapter<P> implements AsynchronousConnectionAdapter<P>
{
   public BaseAsynchronousConnectionAdapter()
   {
   }

   public BaseAsynchronousConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   public void notifyError()
   {
      super.notifyError();
   }

   @Override
   public P getConnectionProperties()
   {
      return (P) super.getConnectionProperties();
   }
}
