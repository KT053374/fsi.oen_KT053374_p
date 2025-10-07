package com.cerner.fsi.oen.plugin.connection.socket;

public interface SocketConnectionAdapterDescriptor extends BaseSocketConnectionAdapterDescriptor, SocketOptions
{
   String getRemoteHostName();

   int getRemotePort();

   int getConnectTimeout();
}
