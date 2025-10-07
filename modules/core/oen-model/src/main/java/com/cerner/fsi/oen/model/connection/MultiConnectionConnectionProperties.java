package com.cerner.fsi.oen.model.connection;

public interface MultiConnectionConnectionProperties extends ConnectionProperties, MultiConnectionConnectionAdapterDescriptor
{
   int DEFAULT_MAX_CONNECTIONS = INT_VALUE_UNDEFINED;

   void setMaxConnections(int maxConnections);
}
