package com.cerner.fsi.oen.plugin.connection.socket;

public interface SocketConnectionDescriptor
{
   String getLocalInetSocketAddress();

   String getRemoteInetSocketAddress();
}
