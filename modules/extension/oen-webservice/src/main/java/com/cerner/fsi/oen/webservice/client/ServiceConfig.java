package com.cerner.fsi.oen.webservice.client;

import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.xml.namespace.QName;
import javax.xml.ws.Service;

import com.cerner.fsi.oen.webservice.client.http.HttpServiceTransportConfig;

public class ServiceConfig
{
   private final Set<PortConfig> portConfigs = new HashSet<PortConfig>();

   private final Map<String, ServiceTransportConfig> serviceTransportConfigs;
   {
      Map<String, ServiceTransportConfig> serviceTransportConfigs = new HashMap<String, ServiceTransportConfig>();
      serviceTransportConfigs.put("http", new HttpServiceTransportConfig());
      this.serviceTransportConfigs = Collections.unmodifiableMap(serviceTransportConfigs);
   }

   private URL wsdlUrl;

   private QName serviceName;

   private boolean cacheSentBytes;

   public ServiceConfig()
   {
   }

   public Set<PortConfig> getPortConfigs()
   {
      return portConfigs;
   }

   public Map<String, ServiceTransportConfig> getServiceTransportConfigs()
   {
      return serviceTransportConfigs;
   }

   public Service createService()
   {
      final Service service;

      if (wsdlUrl != null)
      {
         service = Service.create(wsdlUrl, serviceName);
      }
      else
      {
         service = Service.create(serviceName);
      }

      return service;
   }

   public URL getWsdlUrl()
   {
      return wsdlUrl;
   }

   public void setWsdlUrl(URL wsdlUrl)
   {
      this.wsdlUrl = wsdlUrl;
   }

   public QName getServiceName()
   {
      return serviceName;
   }

   public void setServiceName(QName serviceName)
   {
      this.serviceName = serviceName;
   }

   public boolean isCacheSentBytes()
   {
      return cacheSentBytes;
   }

   public void setCacheSentBytes(boolean cacheSentBytes)
   {
      this.cacheSentBytes = cacheSentBytes;
   }
}
