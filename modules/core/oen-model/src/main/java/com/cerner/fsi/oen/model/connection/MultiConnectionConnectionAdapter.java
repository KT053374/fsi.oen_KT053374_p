package com.cerner.fsi.oen.model.connection;

public interface MultiConnectionConnectionAdapter<P extends MultiConnectionConnectionProperties> extends ConnectionAdapter<P>,
      MultiConnectionConnectionAdapterDescriptor
{
   P getConnectionProperties();
}
