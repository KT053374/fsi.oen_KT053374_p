package com.cerner.fsi.oen.http.client;

public class HttpClientException extends Exception
{
   private static final long serialVersionUID = 433799964688205608L;

   public HttpClientException()
   {
   }

   public HttpClientException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public HttpClientException(String message)
   {
      super(message);
   }

   public HttpClientException(Throwable cause)
   {
      super(cause);
   }
}
