package com.cerner.fsi.oen.webservice.client;

public interface ServiceTransportConfig
{
   int DEFAULT_MAX_CONNECTIONS = 16;

   int getMaxConnections();

   void setMaxConnections(int maxConnections);
}
