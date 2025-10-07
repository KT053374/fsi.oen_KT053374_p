package com.cerner.fsi.oen.http.server;

public interface HttpServerFactory
{
   String OEN_HTTP_SERVER_FACTORY_NAME = "oenHttpServerFactory";

   HttpServer createHttpServer() throws HttpServerException;
}
