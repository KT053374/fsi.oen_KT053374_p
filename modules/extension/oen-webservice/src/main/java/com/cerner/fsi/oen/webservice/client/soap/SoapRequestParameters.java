package com.cerner.fsi.oen.webservice.client.soap;

import com.cerner.fsi.oen.webservice.client.RequestParameters;
import com.cerner.fsi.oen.webservice.client.TransportConfig;
import com.cerner.fsi.oen.webservice.security.WsSecurityParameters;

public class SoapRequestParameters implements RequestParameters
{
   private String action;

   private final RequestParameters transportRequestParameters;

   private final WsSecurityParameters wsSecurityParameters;

   protected SoapRequestParameters(TransportConfig transportConfig)
   {
      this.wsSecurityParameters = new WsSecurityParameters();
      this.transportRequestParameters = transportConfig.createRequestParameters();
   }

   protected SoapRequestParameters(WsSecurityParameters wsSecurityParameters, TransportConfig transportConfig)
   {
      this.wsSecurityParameters = wsSecurityParameters;
      this.transportRequestParameters = transportConfig.createRequestParameters();
   }

   public String getAction()
   {
      return action;
   }

   public void setAction(String action)
   {
      this.action = action;
   }

   public RequestParameters getTransportRequestParameters()
   {
      return transportRequestParameters;
   }

   public WsSecurityParameters getWsSecurityParameters()
   {
      return wsSecurityParameters;
   }
}
