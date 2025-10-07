package com.cerner.fsi.oen.plugin.connection.webservice.client;

import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionAdapterDescriptor;
import com.cerner.fsi.oen.security.ssl.TlsClientConfig;

public interface WebserviceClientConnectionAdapterDescriptor extends MultiConnectionConnectionAdapterDescriptor, TlsClientConfig
{
   long DEFAULT_CONNECTION_TIMEOUT = 45000;

   long DEFAULT_RECEIVE_TIMEOUT = 95000;

   String getEndpointAddress();

   String getNamespace();

   String getServiceName();

   String getPortName();

   long getConnectionTimeout();

   long getReceiveTimeout();

   boolean isKeepAlive();

   int getConnectionTimeToLive();

   boolean isMultiplex();
}
