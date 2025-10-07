package com.cerner.fsi.oen.http.client;

import java.io.IOException;

public interface HttpClientRequest
{
   HttpClientResponse execute() throws IOException;

   RequestMethod getMethod();

   void setMethod(RequestMethod method);

   HttpRequestEntity getEntity();

   HttpRequestParameters getParameters();

   HttpClientConfig getConfig();

   public enum RequestMethod
   {
      GET,
      HEAD,
      POST,
      PUT,
      DELETE,
      TRACE,
      OPTIONS;
   }
}
