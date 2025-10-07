package com.cerner.fsi.oen.plugin.connection.http.client;

import java.net.URI;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.http.client.HttpClient;
import com.cerner.fsi.oen.model.connection.BaseConnection;

public class HttpClientConnection extends BaseConnection<HttpClientConnectionAdapter>
{
   private final HttpClient httpClient;

   private final boolean wildcardHost;

   private final boolean wildcardPath;

   private final URI requestUri;

   public HttpClientConnection(HttpClient httpClient, boolean wildcardHost, boolean wildcardPath, URI requestUri,
         HttpClientConnectionAdapter connectionAdapter)
   {
      super(connectionAdapter);

      this.httpClient = httpClient;
      this.wildcardHost = wildcardHost;
      this.wildcardPath = wildcardPath;
      this.requestUri = requestUri;
   }

   @Override
   protected HttpClientConversation initConversation(OenLock connectionLock)
   {
      return new HttpClientConversation(this, connectionLock);
   }

   @Override
   protected boolean doConnect() throws Exception
   {
      return true;
   }

   @Override
   protected void doDisconnect() throws Exception
   {
   }

   public HttpClient getHttpClient()
   {
      return httpClient;
   }

   public boolean isWildcardHost()
   {
      return wildcardHost;
   }

   public boolean isWildcardPath()
   {
      return wildcardPath;
   }

   public URI getRequestUri()
   {
      return requestUri;
   }

}
