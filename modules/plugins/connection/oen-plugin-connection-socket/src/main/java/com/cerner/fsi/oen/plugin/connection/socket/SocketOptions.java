package com.cerner.fsi.oen.plugin.connection.socket;

public interface SocketOptions extends ServerSocketOptions
{
   int getSendBufferSize();

   int getSoLinger();

   boolean isKeepAlive();

   boolean isTcpNoDelay();
}
