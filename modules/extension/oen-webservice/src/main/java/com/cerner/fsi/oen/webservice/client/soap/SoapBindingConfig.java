package com.cerner.fsi.oen.webservice.client.soap;

import java.util.Collection;
import java.util.LinkedList;

import javax.xml.ws.WebServiceFeature;
import javax.xml.ws.soap.SOAPBinding;

import com.cerner.fsi.oen.webservice.client.BindingConfig;
import com.cerner.fsi.oen.webservice.client.TransportConfig;
import com.cerner.fsi.oen.webservice.client.http.HttpTransportConfig;
import com.cerner.fsi.oen.webservice.security.WsSecurityConfig;
import com.cerner.fsi.oen.webservice.security.WsSecurityParameters;

public class SoapBindingConfig<T extends TransportConfig> implements BindingConfig<T>
{
   public enum Version
   {
      SOAP11,
      SOAP12
   }

   private final T transportConfig;

   private final WsSecurityConfig wsSecurityConfig = new WsSecurityConfig();

   private final SoapRequestParameters defaultRequestParameters;

   private Version version;

   private boolean mtom;

   private final Collection<WebServiceFeature> features = new LinkedList<WebServiceFeature>();

   public SoapBindingConfig(T transportConfig)
   {
      this.transportConfig = transportConfig;
      this.defaultRequestParameters = new SoapRequestParameters(transportConfig);
   }

   public SoapBindingConfig(T transportConfig, Version version, boolean mtom, boolean addressing)
   {
      this.transportConfig = transportConfig;
      this.defaultRequestParameters = new SoapRequestParameters(transportConfig);

      this.version = version;
      this.mtom = mtom;
   }

   public T getTransportConfig()
   {
      return transportConfig;
   }

   public WsSecurityConfig getWsSecurityConfig()
   {
      return wsSecurityConfig;
   }

   public SoapRequestParameters createRequestParameters()
   {
      return new SoapRequestParameters(wsSecurityConfig.isWsSecurityEnabled() ? new WsSecurityParameters() : null, transportConfig);
   }

   public SoapRequestParameters getDefaultRequestParameters()
   {
      return defaultRequestParameters;
   }

   public Version getVersion()
   {
      return version;
   }

   public void setVersion(Version version)
   {
      this.version = version;
   }

   public boolean isMtom()
   {
      return mtom;
   }

   public void setMtom(boolean mtom)
   {
      this.mtom = mtom;
   }

   public Collection<WebServiceFeature> getFeatures()
   {
      return features;
   }

   public String getBindingId()
   {
      final String bindingId;

      if (transportConfig instanceof HttpTransportConfig)
      {
         if (mtom)
         {
            if (Version.SOAP11.equals(version))
            {
               bindingId = SOAPBinding.SOAP11HTTP_MTOM_BINDING;
            }
            else
            {
               bindingId = SOAPBinding.SOAP12HTTP_MTOM_BINDING;
            }
         }
         else
         {
            if (Version.SOAP11.equals(version))
            {
               bindingId = SOAPBinding.SOAP11HTTP_BINDING;
            }
            else
            {
               bindingId = SOAPBinding.SOAP12HTTP_BINDING;
            }
         }
      }
      else
      {
         throw new IllegalStateException("transportConfig");
      }

      return bindingId;
   }
}
