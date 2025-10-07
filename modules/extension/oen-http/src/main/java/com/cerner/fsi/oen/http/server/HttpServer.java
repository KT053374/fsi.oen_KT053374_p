package com.cerner.fsi.oen.http.server;

import java.util.List;
import java.util.regex.Pattern;

import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServerConnectionKey;
import com.cerner.fsi.oen.work.Work;

public interface HttpServer
{
   String DEFAULT_SERVER_NAME = "oen-http";
   
   String DEFAULT_HOST = "127.0.0.1";

   int DEFAULT_PORT = 80;

   String DEFAULT_SERVLET_PATH = "/";

   void start() throws HttpServerException;

   void stop() throws HttpServerException;

   HttpServerConnection accept() throws InterruptedException;

   HttpServerConnection get(HttpServerConnectionKey key);
   
   List<HttpServerConnectionKey> getAllConnections();

   String getServerName();

   void setServerName(String serverName);

   String getHost();

   void setHost(String host);

   int getPort();

   void setPort(int port);

   String getServletPath();

   void setServletPath(String servletPath);

   boolean isSslEnabled();

   void setSslEnabled(boolean sslEnabled);

   String getKeystore();

   void setKeystore(String keystore);

   String getKeyPassword();

   void setKeyPassword(String keyPassword);

   String getTruststore();

   void setTruststore(String truststore);

   String getTrustPassword();

   void setTrustPassword(String trustPassword);

   boolean isAuthenticateClient();

   void setAuthenticateClient(boolean authenticateClient);

   void setConnectWork(Work connectWork);

   Pattern getServletMappingPattern();

   List<String> getServletMappingParameters();

   void setTraceMethodAllowed(boolean traceMethodAllowed);

   void setOptionsMethodAllowed(boolean optionsMethodAllowed);
}
