package com.cerner.fsi.oen.http.server;

public class HttpServerException extends Exception
{
   private static final long serialVersionUID = 3917937557124349215L;
   
   private HttpServer httpServer;

   public HttpServerException(HttpServer httpServer)
   {
      super();
   }

   public HttpServerException(String message, Throwable cause, HttpServer httpServer)
   {
      super(message, cause);
   }

   public HttpServerException(String message, HttpServer httpServer)
   {
      super(message);
   }

   public HttpServerException(Throwable cause, HttpServer httpServer)
   {
      super(cause);
   }
   
   public HttpServer getHttpServer()
   {
      return httpServer;
   }
}
