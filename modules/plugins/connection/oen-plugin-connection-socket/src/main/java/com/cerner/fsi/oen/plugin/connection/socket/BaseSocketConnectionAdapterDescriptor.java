package com.cerner.fsi.oen.plugin.connection.socket;

import com.cerner.fsi.oen.model.connection.PersistentConnectionAdapterDescriptor;
import com.cerner.fsi.oen.security.ssl.SslOptions;

public interface BaseSocketConnectionAdapterDescriptor extends PersistentConnectionAdapterDescriptor, SocketOptions, SslOptions
{
   String WILDCARD_ADDRESS = "0.0.0.0";

   int EPHEMERAL_PORT = 0;

   String getLocalHostName();

   int getLocalPort();
}
