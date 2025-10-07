package com.cerner.fsi.oen.model.connection;

public interface AsynchronousConnectionProperties extends ConnectionProperties, AsynchronousConnectionAdapterDescriptor
{
   long DEFAULT_WAIT_TIME = INT_VALUE_UNDEFINED;

   void setWaitTime(long waitTime);
}
