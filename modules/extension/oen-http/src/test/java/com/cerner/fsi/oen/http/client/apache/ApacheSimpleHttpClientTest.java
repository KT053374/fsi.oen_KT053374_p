package com.cerner.fsi.oen.http.client.apache;

import com.cerner.fsi.oen.http.client.HttpClientFactory;
import com.cerner.fsi.oen.http.client.SimpleHttpClientTest;

public class ApacheSimpleHttpClientTest extends SimpleHttpClientTest
{
   @Override
   protected HttpClientFactory getHttpClientFactory()
   {
      return new ApacheHttpClientFactory();
   }

}
