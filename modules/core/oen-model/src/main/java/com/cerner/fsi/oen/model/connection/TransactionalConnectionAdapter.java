package com.cerner.fsi.oen.model.connection;

public interface TransactionalConnectionAdapter<P extends TransactionalConnectionProperties> extends ConnectionAdapter<P>,
      TransactionalConnectionAdapterDescriptor
{
   P getConnectionProperties();
}
