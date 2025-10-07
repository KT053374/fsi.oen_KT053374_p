package com.cerner.fsi.oen.model.connection;

public interface ConnectionAdapterDescriptor
{
   int INT_VALUE_UNDEFINED = -1;

   long getPrepareConnectionTimeout();

   long getCloseConversationTimeout();

   int getMaxConnections();
}
