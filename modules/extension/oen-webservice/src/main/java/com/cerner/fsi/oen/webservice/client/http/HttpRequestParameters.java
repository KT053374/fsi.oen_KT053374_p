package com.cerner.fsi.oen.webservice.client.http;

import com.cerner.fsi.oen.webservice.client.RequestParameters;

public class HttpRequestParameters implements RequestParameters
{
   private String endpointAddress;

   private String requestUriPath;

   protected HttpRequestParameters()
   {
   }

   public String getEndpointAddress()
   {
      return endpointAddress;
   }

   public void setEndpointAddress(String endpointAddress)
   {
      this.endpointAddress = endpointAddress;
   }

   public String getRequestUriPath()
   {
      return requestUriPath;
   }

   public void setRequestUriPath(String requestUriPath)
   {
      this.requestUriPath = requestUriPath;
   }

}
