package com.cerner.fsi.oen.webservice.client;

import java.util.Map;

import javax.xml.namespace.QName;
import javax.xml.ws.Dispatch;
import javax.xml.ws.Service;

public abstract class BaseWebserviceClient implements WebserviceClient
{
   protected static final String OEN_SOAP_FAULT_PROPERTY = "com.cerner.fsi.oen.soap.fault";

   protected static final String OEN_CACHED_SENT_BYTES_PROPERTY = "com.cerner.fsi.oen.cached.sent_bytes";

   protected static final String OEN_SESSION_DATA_PROPERTY = "com.cerner.fsi.oen.session.data";

   private final ServiceConfig serviceConfig = new ServiceConfig();

   private boolean init;

   private boolean disposed;

   private Service service;

   public void init() throws WebserviceClientInitException
   {
      if (isDisposed())
      {
         throw new IllegalStateException("disposed");
      }
      if (isInit())
      {
         return;
      }
      if (serviceConfig == null)
      {
         throw new NullPointerException("serviceConfig");
      }

      doInit();

      service = serviceConfig.createService();

      initService(serviceConfig, service);

      init = true;
   }

   /**
    * Hook for implementation of client initialization.
    * 
    * @throws WebserviceClientInitException
    */
   protected abstract void doInit() throws WebserviceClientInitException;

   /**
    * Hook for implementation of {@link Service} initialization.
    * 
    * @param config
    *           {@link ServiceConfig} being used to initialize the service
    * @param service
    *           {@link Service} being initialized
    * @throws WebserviceClientInitException
    */
   protected abstract void initService(ServiceConfig config, Service service) throws WebserviceClientInitException;

   public boolean isInit()
   {
      return init;
   }

   public WebserviceClientRequest createRequest(QName portName) throws WebserviceClientInitException
   {
      if (!isInit())
      {
         throw new IllegalStateException("not init");
      }
      if (isDisposed())
      {
         throw new IllegalStateException("disposed");
      }

      PortConfig portConfig = getPortConfig(portName);

      preInitDispatch();

      Dispatch<?> dispatch = portConfig.createDispatch(service);
      initDispatch(portConfig, dispatch);

      Map<String, Object> defaultRequestContext = createRequestContext(portConfig.getBindingConfig().getDefaultRequestParameters());
      dispatch.getRequestContext().putAll(defaultRequestContext);

      WebserviceClientRequest request = new WebserviceClientRequest(serviceConfig.getServiceName(), portName,
            portConfig.getBindingConfig(), dispatch, this);

      return request;
   }

   private PortConfig getPortConfig(QName portName)
   {
      PortConfig portConfig = null;
      for (PortConfig p : serviceConfig.getPortConfigs())
      {
         if (p.getPortName().equals(portName))
         {
            portConfig = p;
            break;
         }
      }
      if (portConfig == null)
      {
         throw new IllegalArgumentException("portName=" + portName);
      }
      return portConfig;
   }

   protected abstract void preInitDispatch() throws WebserviceClientInitException;

   protected abstract void initDispatch(PortConfig config, Dispatch<?> dispatch) throws WebserviceClientInitException;

   protected abstract Map<String, Object> createRequestContext(RequestParameters requestParameters);

   public void dispose()
   {
      if (isDisposed())
      {
         return;
      }

      doDispose();

      disposed = true;
   }

   protected abstract void doDispose();

   public boolean isDisposed()
   {
      return disposed;
   }

   public ServiceConfig getServiceConfig()
   {
      return serviceConfig;
   }

   Service getService()
   {
      return service;
   }
}
