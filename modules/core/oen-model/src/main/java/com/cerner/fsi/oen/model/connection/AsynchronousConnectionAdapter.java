package com.cerner.fsi.oen.model.connection;

public interface AsynchronousConnectionAdapter<P extends AsynchronousConnectionProperties> extends PushBasedConnectionAdapter<P>,
      AsynchronousConnectionAdapterDescriptor
{
   P getConnectionProperties();

   void notifyError();
}
