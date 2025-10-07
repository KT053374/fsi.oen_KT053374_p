package com.cerner.fsi.oen.http.client.apache;

import com.cerner.fsi.oen.http.client.HttpClient;
import com.cerner.fsi.oen.http.client.HttpClientFactory;

public class ApacheHttpClientFactory implements HttpClientFactory
{
   public HttpClient createHttpClient()
   {
      return new ApacheHttpClient();
   }
}
