package com.cerner.fsi.oen.http.client;

public interface HttpClientFactory
{
   String OEN_HTTP_CLIENT_FACTORY_NAME = "oenHttpClientFactory";

   HttpClient createHttpClient();
}
