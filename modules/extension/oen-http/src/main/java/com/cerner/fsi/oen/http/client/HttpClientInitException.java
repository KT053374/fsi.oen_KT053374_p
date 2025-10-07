package com.cerner.fsi.oen.http.client;

public class HttpClientInitException extends HttpClientException
{
   private static final long serialVersionUID = 4688437484460385973L;

   public HttpClientInitException()
   {
   }

   public HttpClientInitException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public HttpClientInitException(String message)
   {
      super(message);
   }

   public HttpClientInitException(Throwable cause)
   {
      super(cause);
   }

}
