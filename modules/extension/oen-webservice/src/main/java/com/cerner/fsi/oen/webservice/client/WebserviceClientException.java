
package com.cerner.fsi.oen.webservice.client;

public class WebserviceClientException extends Exception
{
   private static final long serialVersionUID = -1476478432929822392L;
   
   private transient WebserviceClient webserviceClient;

   public WebserviceClientException(WebserviceClient webserviceClient)
   {
      this.webserviceClient = webserviceClient;
   }

   public WebserviceClientException(String message, Throwable cause, WebserviceClient webserviceClient)
   {
      super(message, cause);
      this.webserviceClient = webserviceClient;
   }

   public WebserviceClientException(String message, WebserviceClient webserviceClient)
   {
      super(message);
      this.webserviceClient = webserviceClient;
   }

   public WebserviceClientException(Throwable cause, WebserviceClient webserviceClient)
   {
      super(cause);
      this.webserviceClient = webserviceClient;
   }
   
   public WebserviceClient getWebserviceClient()
   {
      return webserviceClient;
   }
}
