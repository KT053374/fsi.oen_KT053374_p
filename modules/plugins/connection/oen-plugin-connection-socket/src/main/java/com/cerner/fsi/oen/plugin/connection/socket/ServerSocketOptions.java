package com.cerner.fsi.oen.plugin.connection.socket;

public interface ServerSocketOptions
{
   int getReceiveBufferSize();
   
   boolean isReuseAddress();
   
   int getSoTimeout();
}
