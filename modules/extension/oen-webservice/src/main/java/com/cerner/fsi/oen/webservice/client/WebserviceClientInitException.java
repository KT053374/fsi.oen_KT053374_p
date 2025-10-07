package com.cerner.fsi.oen.webservice.client;

public class WebserviceClientInitException extends WebserviceClientException
{
   private static final long serialVersionUID = -1476478432929822392L;

   public WebserviceClientInitException(String message, Throwable cause, WebserviceClient webserviceClient)
   {
      super(message, cause, webserviceClient);
   }

   public WebserviceClientInitException(String message, WebserviceClient webserviceClient)
   {
      super(message, webserviceClient);
   }

   public WebserviceClientInitException(Throwable cause, WebserviceClient webserviceClient)
   {
      super(cause, webserviceClient);
   }

   public WebserviceClientInitException(WebserviceClient webserviceClient)
   {
      super(webserviceClient);
   }

}
