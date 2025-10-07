package com.cerner.fsi.oen.http.client.test;

import java.net.URI;
import java.net.URISyntaxException;

public class HttpClientTestUtils
{
   protected int serverPort;

   protected int serverHttpsPort;

   public HttpClientTestUtils(int serverPort)
   {
      this.serverPort = serverPort;
   }

   public HttpClientTestUtils(int serverPort, int serverHttpsPort)
   {
      this.serverPort = serverPort;
      this.serverHttpsPort = serverHttpsPort;
   }

   public static URI createRequestURI(boolean https, int port, String userinfo, String path, String query, String fragment)
   {
      try
      {
         return new URI(https ? "https" : "http", userinfo, "localhost", port, path, query, fragment);
      }
      catch (URISyntaxException e)
      {
         throw new RuntimeException(e);
      }
   }

   public class URIRequestBuilder
   {
      boolean https;

      String userinfo;

      String path;

      String query;

      String fragment;

      public URIRequestBuilder https(boolean https)
      {
         this.https = https;
         return this;
      }

      public URIRequestBuilder userinfo(String userinfo)
      {
         this.userinfo = userinfo;
         return this;
      }

      public URIRequestBuilder path(String path)
      {
         this.path = path;
         return this;
      }

      public URIRequestBuilder query(String query)
      {
         this.query = query;
         return this;
      }

      public URIRequestBuilder fragment(String fragment)
      {
         this.fragment = fragment;
         return this;
      }

      public URI build()
      {
         return createRequestURI(https, https ? serverHttpsPort : serverPort, userinfo, path, query, fragment);
      }
   }
}
