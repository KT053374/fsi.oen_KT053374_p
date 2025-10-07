package com.cerner.fsi.oen.http.client;

import java.io.IOException;

public interface HttpClientResponse
{
   int getStatusCode();

   NameValuePair[] getHeaders();

   HttpEntity getEntity();

   public class NameValuePair
   {
      public String name;
      public String value;
   }

   void dispose() throws IOException;
}
