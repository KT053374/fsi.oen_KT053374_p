package com.cerner.fsi.oen.model.connection;

public interface PersistentConnectionAdapter<P extends PersistentConnectionProperties> extends ConnectionAdapter<P>,
      PersistentConnectionAdapterDescriptor
{
   P getConnectionProperties();
}
