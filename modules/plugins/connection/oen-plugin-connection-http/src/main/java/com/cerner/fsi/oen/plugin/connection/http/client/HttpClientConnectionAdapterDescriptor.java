package com.cerner.fsi.oen.plugin.connection.http.client;

import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionAdapterDescriptor;
import com.cerner.fsi.oen.security.ssl.TlsClientConfig;

public interface HttpClientConnectionAdapterDescriptor extends TlsClientConfig, MultiConnectionConnectionAdapterDescriptor
{
   String WILDCARD_ADDRESS = "0.0.0.0";

   String DEFAULT_REQUEST_URI = "http://*:0/*";

   int DEFAULT_HTTP_PORT = 80;

   String DEFAULT_REQUEST_METHOD = "POST";

   int DEFAULT_CONNECTION_TIMEOUT = 15000;

   boolean DEFAULT_KEEP_ALIVE = true;
   
   long DEFAULT_CONNECTION_TIME_TO_LIVE = 90000;

   int DEFAULT_MAX_CONNECTIONS = 5;

   String getRequestUri();

   String getRequestMethod();

   int getConnectionTimeout();

   boolean isKeepAlive();

   int getSocketBufferSize();

   int getSoTimeout();

   int getSoLinger();

   boolean isSoKeepAlive();

   boolean isTcpNoDelay();

   Integer getMinChunkSize();

   long getConnectionTimeToLive();

   String getUserAgent();

   boolean isStrictTransferEncoding();

   boolean isUseExpectContinue();

   long getWaitForContinueTimeout();

   Boolean getChunked();
   
   String getFormParameters();

   boolean isCanonicalizeHost();

}
