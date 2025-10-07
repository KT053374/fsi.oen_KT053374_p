package com.cerner.fsi.oen.webservice.client.impl.cxf;

import java.io.IOException;
import java.net.MalformedURLException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.TrustManagerFactory;
import javax.xml.ws.BindingProvider;
import javax.xml.ws.Dispatch;
import javax.xml.ws.Service;
import javax.xml.ws.WebServiceFeature;
import javax.xml.ws.soap.AddressingFeature;

import org.apache.cxf.Bus;
import org.apache.cxf.BusFactory;
import org.apache.cxf.binding.soap.saaj.SAAJInInterceptor;
import org.apache.cxf.binding.soap.saaj.SAAJOutInterceptor;
import org.apache.cxf.bus.CXFBusFactory;
import org.apache.cxf.bus.extension.ExtensionManagerBus;
import org.apache.cxf.configuration.jsse.TLSClientParameters;
import org.apache.cxf.configuration.security.AuthorizationPolicy;
import org.apache.cxf.configuration.security.FiltersType;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.interceptor.AttachmentOutInterceptor;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.jaxws.DispatchImpl;
import org.apache.cxf.jaxws.interceptors.SwAOutInterceptor;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.apache.cxf.transport.http.Cookie;
import org.apache.cxf.transport.http.HTTPConduit;
import org.apache.cxf.transport.http.asyncclient.AsyncHTTPConduitFactory;
import org.apache.cxf.transport.http.asyncclient.AsyncHTTPConduitFactory.UseAsyncPolicy;
import org.apache.cxf.transports.http.configuration.ConnectionType;
import org.apache.cxf.transports.http.configuration.HTTPClientPolicy;
import org.apache.cxf.ws.addressing.AddressingProperties;
import org.apache.cxf.ws.addressing.Names;
import org.apache.cxf.ws.security.wss4j.WSS4JInInterceptor;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;
import org.apache.cxf.ws.security.wss4j.WSS4JStaxInInterceptor;
import org.apache.cxf.ws.security.wss4j.WSS4JStaxOutInterceptor;
import org.apache.wss4j.stax.ext.WSSSecurityProperties;

import com.cerner.fsi.oen.security.util.SecurityUtils;
import com.cerner.fsi.oen.webservice.client.BaseWebserviceClient;
import com.cerner.fsi.oen.webservice.client.PortConfig;
import com.cerner.fsi.oen.webservice.client.RequestParameters;
import com.cerner.fsi.oen.webservice.client.ServiceConfig;
import com.cerner.fsi.oen.webservice.client.WebserviceClientInitException;
import com.cerner.fsi.oen.webservice.client.http.HttpRequestParameters;
import com.cerner.fsi.oen.webservice.client.http.HttpServiceTransportConfig;
import com.cerner.fsi.oen.webservice.client.http.HttpSessionData;
import com.cerner.fsi.oen.webservice.client.http.HttpTransportConfig;
import com.cerner.fsi.oen.webservice.client.http.auth.HttpAuthPolicy;
import com.cerner.fsi.oen.webservice.client.http.auth.HttpBasicAuthPolicy;
import com.cerner.fsi.oen.webservice.client.session.SessionConfig;
import com.cerner.fsi.oen.webservice.client.soap.SoapBindingConfig;
import com.cerner.fsi.oen.webservice.client.soap.SoapRequestParameters;
import com.cerner.fsi.oen.webservice.security.WsSecurityConfig;
import com.cerner.fsi.oen.webservice.security.WsSecurityParameters;
import com.cerner.fsi.oen.webservice.security.WsSecurityUtils;

public class CxfWebserviceClient extends BaseWebserviceClient
{
   private Bus bus;

   @Override
   protected void doInit() throws WebserviceClientInitException
   {
      Map<String, Object> busProperties = new HashMap<String, Object>();

      setHttpServiceTransportConfigBusProperties(busProperties,
            (HttpServiceTransportConfig) getServiceConfig().getServiceTransportConfigs().get("http"));

      OenCxfBusFactory busFactory = (OenCxfBusFactory) BusFactory.newInstance(OenCxfBusFactory.class.getName());
      busFactory.properties = busProperties;

      bus = busFactory.createBus();
   }

   private void setHttpServiceTransportConfigBusProperties(Map<String, Object> busProperties, HttpServiceTransportConfig config)
   {
      if (config.isMultiplex())
      {
         busProperties.put(AsyncHTTPConduitFactory.USE_POLICY, UseAsyncPolicy.ALWAYS);
         busProperties.put(AsyncHTTPConduitFactory.MAX_CONNECTIONS, config.getMaxConnections());
         busProperties.put(AsyncHTTPConduitFactory.MAX_PER_HOST_CONNECTIONS, config.getMaxPerHostConnections());
         busProperties.put(AsyncHTTPConduitFactory.CONNECTION_TTL, config.getConnectionTimeToLive());

         Long soTimeout = config.getSoTimeout();
         if (soTimeout != null)
         {
            busProperties.put(AsyncHTTPConduitFactory.SO_TIMEOUT, soTimeout);
         }
         Integer soLinger = config.getSoLinger();
         if (soLinger != null)
         {
            busProperties.put(AsyncHTTPConduitFactory.SO_LINGER, soLinger);
         }
         Boolean soKeepAlive = config.getSoKeepAlive();
         if (soKeepAlive != null)
         {
            busProperties.put(AsyncHTTPConduitFactory.SO_KEEPALIVE, soKeepAlive);
         }
         Boolean tcpNoDelay = config.getTcpNoDelay();
         if (tcpNoDelay != null)
         {
            busProperties.put(AsyncHTTPConduitFactory.TCP_NODELAY, tcpNoDelay);
         }
      }
      else
      {
         busProperties.put(AsyncHTTPConduitFactory.USE_POLICY, UseAsyncPolicy.NEVER);
      }
   }

   @Override
   protected void initService(ServiceConfig config, Service service) throws WebserviceClientInitException
   {
      // Clear references to busses per-thread as this coupling might interfere with pooling.
      BusFactory.clearDefaultBusForAnyThread(bus);
      BusFactory.setDefaultBus(null);
   }

   @Override
   protected void preInitDispatch() throws WebserviceClientInitException
   {
      // Temporarily assign the bus to the current thread.
      BusFactory.setThreadDefaultBus(bus);
   }

   @Override
   protected void initDispatch(PortConfig config, Dispatch<?> dispatch) throws WebserviceClientInitException
   {
      Client client = ((DispatchImpl<?>) dispatch).getClient();

      if (config.getBindingConfig().getTransportConfig() instanceof HttpTransportConfig)
      {
         HttpTransportConfig httpTransportConfig = (HttpTransportConfig) config.getBindingConfig().getTransportConfig();

         HTTPConduit conduit = (HTTPConduit) client.getConduit();
         conduit.setClient(createHttpClientPolicy(httpTransportConfig));
         conduit.setTlsClientParameters(createTlsClientParameters(httpTransportConfig));

         HttpAuthPolicy authPolicy = httpTransportConfig.getAuthPolicy();
         if (authPolicy != null)
         {
            conduit.setAuthSupplier(new CxfHttpAuthSupplier());
            conduit.setAuthorization(createAuthorizationPolicy(authPolicy));
         }
      }

      initSession(client, config.getBindingConfig().getTransportConfig().getSessionConfig());

      if (config.getBindingConfig() instanceof SoapBindingConfig)
      {
         SoapBindingConfig<?> soapBindingConfig = (SoapBindingConfig<?>) config.getBindingConfig();

         setupWsAddressing(dispatch, getFeature(AddressingFeature.class, soapBindingConfig));
         setupWsSecurity(dispatch, soapBindingConfig.getWsSecurityConfig());
      }

      // Attach a CXF interceptor to get the fault message to throw it when sending. Otherwise an
      // exception would only be thrown upon reading the response with the way CXF is implemented.
      class FaultSetterInterceptor extends AbstractPhaseInterceptor<Message>
      {
         public FaultSetterInterceptor(String phase)
         {
            super(phase);
         }

         @Override
         public void handleMessage(Message message) throws Fault
         {
         }

         @Override
         public void handleFault(Message message) throws Fault
         {
            Exception fault = message.getContent(Exception.class);
            if (fault != null)
            {
               message.getExchange().put(OEN_SOAP_FAULT_PROPERTY, fault);
            }
         }
      }
      client.getOutFaultInterceptors().add(new FaultSetterInterceptor(Phase.INVOKE));

      if (getServiceConfig().isCacheSentBytes())
      {
         // Attach an interceptor to get the sent byte stream after the Source or JAXBElement
         // payload has been transformed into XML and potentially wrapped in a SOAP envelope.
         client.getOutInterceptors().add(new CxfCacheSentMessageInterceptor(OEN_CACHED_SENT_BYTES_PROPERTY));
      }

      // Clear references to busses per-thread as this coupling might interfere with pooling.
      BusFactory.clearDefaultBusForAnyThread(bus);
      BusFactory.setDefaultBus(null);
   }

   private HTTPClientPolicy createHttpClientPolicy(HttpTransportConfig config)
   {
      HTTPClientPolicy policy = new HTTPClientPolicy();

      if (config.getReceiveTimeout() != null)
      {
         policy.setReceiveTimeout(config.getReceiveTimeout());
      }
      if (config.getConnectionTimeout() != null)
      {
         policy.setConnectionTimeout(config.getConnectionTimeout());
      }
      if (config.getKeepAlive() != null)
      {
         policy.setConnection(config.getKeepAlive() ? ConnectionType.KEEP_ALIVE : ConnectionType.CLOSE);
      }
      if (config.getChunked() != null)
      {
         policy.setAllowChunking(config.getChunked());
      }
      if (config.getMinChunkSize() != null)
      {
         policy.setChunkingThreshold(config.getMinChunkSize());
      }

      return policy;
   }

   private TLSClientParameters createTlsClientParameters(HttpTransportConfig config) throws WebserviceClientInitException
   {
      if (!config.isSslEnabled())
      {
         return null;
      }

      TLSClientParameters params = new TLSClientParameters();
      params.setSecureSocketProtocol(config.getSslProtocol());

      // Set up any filters on the cyphers that should be used.
      List<String> includeCypherFilters = config.getIncludeCypherFilters();
      List<String> excludeCypherFilters = config.getExcludeCypherFilters();
      if (includeCypherFilters != null || excludeCypherFilters != null)
      {
         FiltersType filtersType = new FiltersType();
         if (includeCypherFilters != null)
         {
            filtersType.getInclude().addAll(includeCypherFilters);
         }
         if (excludeCypherFilters != null)
         {
            filtersType.getExclude().addAll(excludeCypherFilters);
         }
         params.setCipherSuitesFilter(filtersType);
      }

      // Set whether to check the common name on the server cert to the url being used.
      params.setDisableCNCheck(!config.isVerifyHost());

      try
      {
         TrustManagerFactory trustManagerFactory = SecurityUtils.createTrustManagerFactory(config.getTruststore(),
               config.getTrustPassword());

         params.setTrustManagers(trustManagerFactory.getTrustManagers());

         KeyManagerFactory keyManagerFactory = SecurityUtils.createKeyManagerFactory(config.getKeystore(),
               config.getKeystorePassword(), config.getKeyPassword());

         params.setKeyManagers(keyManagerFactory.getKeyManagers());
      }
      catch (UnrecoverableKeyException e)
      {
         throw new WebserviceClientInitException(e, this);
      }
      catch (KeyStoreException e)
      {
         throw new WebserviceClientInitException(e, this);
      }
      catch (NoSuchAlgorithmException e)
      {
         throw new WebserviceClientInitException(e, this);
      }
      catch (MalformedURLException e)
      {
         throw new WebserviceClientInitException(e, this);
      }
      catch (CertificateException e)
      {
         throw new WebserviceClientInitException(e, this);
      }
      catch (IOException e)
      {
         throw new WebserviceClientInitException(e, this);
      }

      return params;
   }

   private AuthorizationPolicy createAuthorizationPolicy(HttpAuthPolicy httpAuthPolicy)
   {
      AuthorizationPolicy authorizationPolicy = new AuthorizationPolicy();

      authorizationPolicy.setAuthorizationType(httpAuthPolicy.getType());
      authorizationPolicy.setAuthorization(httpAuthPolicy.getAuth());

      if (httpAuthPolicy instanceof HttpBasicAuthPolicy)
      {
         HttpBasicAuthPolicy httpBasicAuthPolicy = (HttpBasicAuthPolicy) httpAuthPolicy;

         authorizationPolicy.setUserName(httpBasicAuthPolicy.getUsername());
         authorizationPolicy.setPassword(httpBasicAuthPolicy.getPassword());
      }

      return authorizationPolicy;
   }

   private void initSession(Client client, SessionConfig<?> sessionConfig)
   {
      if (!sessionConfig.isSessionEnabled())
      {
         return;
      }

      client.getRequestContext().put(Message.MAINTAIN_SESSION, true);

      if (sessionConfig.getDefaultSessionData() instanceof HttpSessionData)
      {
         HTTPConduit conduit = (HTTPConduit) client.getConduit();

         for (HttpSessionData.Cookie sessionEntry : ((HttpSessionData) sessionConfig.getDefaultSessionData()).getEntries().values())
         {
            Cookie cookie = new Cookie(sessionEntry.getName(), sessionEntry.getValue());

            if (sessionEntry.getMaxAge() != null)
            {
               cookie.setMaxAge(sessionEntry.getMaxAge());
            }

            cookie.setPath(sessionEntry.getPath());

            conduit.getCookies().put(cookie.getName(), cookie);
         }
      }

      client.getInInterceptors().add(new CxfSessionInInterceptor(BaseWebserviceClient.OEN_SESSION_DATA_PROPERTY));
   }

   private void setupWsAddressing(Dispatch<?> dispatch, AddressingFeature addressingFeature)
   {
      if (addressingFeature != null)
      {
         AddressingProperties maps = new AddressingProperties();

         // CXF doesn't honor JAX-WS 2.2 WSA required attribute by default.
         if (addressingFeature.isRequired())
         {
            maps.getMustUnderstand().add(Names.WSA_ACTION_QNAME);
            maps.getMustUnderstand().add(Names.WSA_TO_QNAME);
            maps.getMustUnderstand().add(Names.WSA_REPLYTO_QNAME);
         }

         dispatch.getRequestContext().put("javax.xml.ws.addressing.context", maps);
      }
   }

   private void setupWsSecurity(Dispatch<?> dispatch, WsSecurityConfig config)
   {
      if (!config.isWsSecurityEnabled())
      {
         return;
      }

      Client client = ((DispatchImpl<?>) dispatch).getClient();

      Map<String, Object> outProps = WsSecurityUtils.createOutboundWsHandlerMap(config);
      if (outProps != null)
      {
         client.getEndpoint().getOutInterceptors().add(new SAAJOutInterceptor());

         WSS4JStaxOutInterceptor wss4jInterceptor = new WSS4JStaxOutInterceptor(outProps);
         wss4jInterceptor.setAllowMTOM(true);
         client.getOutInterceptors().add(new AttachmentOutInterceptor());
       
         client.getEndpoint().getOutInterceptors().add(wss4jInterceptor);
      }

      Map<String, Object> inProps = WsSecurityUtils.createInboundWsHandlerMap(config);
      if (inProps != null)
      {
         client.getEndpoint().getInInterceptors().add(new SAAJInInterceptor());
         client.getEndpoint().getInInterceptors().add(new WSS4JStaxInInterceptor(inProps));
      }
   }

   @Override
   protected Map<String, Object> createRequestContext(RequestParameters requestParameters)
   {
      Map<String, Object> requestContext = new HashMap<String, Object>();

      if (requestParameters instanceof HttpRequestParameters)
      {
         setHttpRequestContext(requestContext, (HttpRequestParameters) requestParameters);
      }
      else if (requestParameters instanceof SoapRequestParameters)
      {
         setSoapRequestContext(requestContext, (SoapRequestParameters) requestParameters);
      }
      else
      {
         throw new IllegalArgumentException(String.valueOf(requestParameters));
      }

      return requestContext;
   }

   private void setHttpRequestContext(Map<String, Object> requestContext, HttpRequestParameters parameters)
   {
      String endpointAddress = parameters.getEndpointAddress();
      if (endpointAddress != null)
      {
         requestContext.put(Message.ENDPOINT_ADDRESS, endpointAddress);
      }

      String requestUriPath = parameters.getRequestUriPath();
      if (requestUriPath != null)
      {
         requestContext.put(Message.PATH_INFO, requestUriPath);
      }
   }

   private void setSoapRequestContext(Map<String, Object> requestContext, SoapRequestParameters parameters)
   {
      if (parameters.getTransportRequestParameters() instanceof HttpRequestParameters)
      {
         setHttpRequestContext(requestContext, (HttpRequestParameters) parameters.getTransportRequestParameters());
      }
      else
      {
         throw new IllegalArgumentException(String.valueOf(parameters.getTransportRequestParameters()));
      }

      String action = parameters.getAction();
      if (action != null)
      {
         requestContext.put(BindingProvider.SOAPACTION_USE_PROPERTY, true);
         requestContext.put(BindingProvider.SOAPACTION_URI_PROPERTY, action);
      }

      WsSecurityParameters wsSecurityParameters = parameters.getWsSecurityParameters();
      if (wsSecurityParameters != null)
      {
         requestContext.putAll(WsSecurityUtils.createInboundOutboundWsHandlerMap(parameters.getWsSecurityParameters()));
      }
   }

   private static <F extends WebServiceFeature> F getFeature(Class<? extends F> featureType, SoapBindingConfig<?> soapBindingConfig)
   {
      for (WebServiceFeature feature : soapBindingConfig.getFeatures())
      {
         if (featureType.isAssignableFrom(feature.getClass()))
         {
            return featureType.cast(feature);
         }
      }
      return null;
   }

   @Override
   protected void doDispose()
   {
      Bus bus = this.bus;
      if (bus != null)
      {
         bus.shutdown(true);
         BusFactory.clearDefaultBusForAnyThread(bus);
         BusFactory.setDefaultBus(null);
         this.bus = null;
      }
   }

   public static class OenCxfBusFactory extends CXFBusFactory
   {
      Map<String, Object> properties = new HashMap<String, Object>();

      @Override
      protected void initializeBus(Bus bus)
      {
         super.initializeBus(bus);
         ((ExtensionManagerBus) bus).setProperties(properties);
      }
   }

}
