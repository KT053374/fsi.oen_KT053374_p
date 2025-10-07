package com.cerner.fsi.oen.webservice.client;

import java.util.Collection;

import javax.xml.ws.WebServiceFeature;

public interface BindingConfig<T extends TransportConfig>
{
   T getTransportConfig();

   RequestParameters createRequestParameters();

   RequestParameters getDefaultRequestParameters();

   Collection<WebServiceFeature> getFeatures();

   String getBindingId();
}
