package com.cerner.fsi.oen.plugin.connection.comservice;

import com.cerner.fsi.oen.model.connection.ConnectionAdapterDescriptor;

public interface ComServiceListenerConnectionAdapterDescriptor extends ConnectionAdapterDescriptor
{
   String getServiceClass();

   String getServiceType();

   String getServiceSubType();

}