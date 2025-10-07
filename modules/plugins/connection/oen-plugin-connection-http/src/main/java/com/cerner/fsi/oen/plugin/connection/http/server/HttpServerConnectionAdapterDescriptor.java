package com.cerner.fsi.oen.plugin.connection.http.server;

import java.util.List;

import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionAdapterDescriptor;
import com.cerner.fsi.oen.model.connection.PersistentConnectionAdapterDescriptor;
import com.cerner.fsi.oen.security.ssl.SslOptions;

public interface HttpServerConnectionAdapterDescriptor extends MultiConnectionConnectionAdapterDescriptor,
      PersistentConnectionAdapterDescriptor, SslOptions
{
   String WILDCARD_ADDRESS = "0.0.0.0";

   int DEFAULT_HTTP_PORT = 80;

   String getHost();

   int getPort();

   String getServletPath();

   int getNackHttpStatusCode();

   boolean isSslEnabled();

   String getSslProtocol();

   String getKeystore();

   String getKeyPassword();

   String getTruststore();

   String getTrustPassword();

   List<String> getIncludeCypherFilters();

   List<String> getExcludeCypherFilters();

   boolean isAuthenticateClient();

   boolean isTraceMethodAllowed();

   boolean isOptionsMethodAllowed();
}
