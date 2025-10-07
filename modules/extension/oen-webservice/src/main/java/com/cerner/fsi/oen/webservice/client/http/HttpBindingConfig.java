package com.cerner.fsi.oen.webservice.client.http;

import java.util.HashSet;
import java.util.Set;

import javax.xml.ws.WebServiceFeature;
import javax.xml.ws.http.HTTPBinding;

import com.cerner.fsi.oen.webservice.client.BindingConfig;
import com.cerner.fsi.oen.webservice.client.RequestParameters;

public class HttpBindingConfig implements BindingConfig<HttpTransportConfig>
{
   private final HttpTransportConfig transportConfig = new HttpTransportConfig();

   private final Set<WebServiceFeature> features = new HashSet<WebServiceFeature>();

   public HttpBindingConfig()
   {
   }

   public HttpTransportConfig getTransportConfig()
   {
      return transportConfig;
   }

   public RequestParameters createRequestParameters()
   {
      return transportConfig.createRequestParameters();
   }

   public RequestParameters getDefaultRequestParameters()
   {
      return transportConfig.getDefaultRequestParameters();
   }

   public Set<WebServiceFeature> getFeatures()
   {
      return features;
   }

   public String getBindingId()
   {
      return HTTPBinding.HTTP_BINDING;
   }

}
