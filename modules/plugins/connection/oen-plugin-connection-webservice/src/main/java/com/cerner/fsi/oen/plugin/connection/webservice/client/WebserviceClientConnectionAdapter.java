package com.cerner.fsi.oen.plugin.connection.webservice.client;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.ActivateConnectionAdapterException;
import com.cerner.fsi.oen.model.connection.BaseConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.webservice.SoapProtocol;
import com.cerner.fsi.oen.plugin.connection.webservice.XmlProtocol;
import com.cerner.fsi.oen.plugin.connection.webservice.i18n.OenWebserviceConnI18n;
import com.cerner.fsi.oen.stats.OenSeverityLevel;
import com.cerner.fsi.oen.webservice.client.*;
import com.cerner.fsi.oen.webservice.client.http.HttpBindingConfig;
import com.cerner.fsi.oen.webservice.client.http.HttpServiceTransportConfig;
import com.cerner.fsi.oen.webservice.client.http.HttpTransportConfig;
import com.cerner.fsi.oen.webservice.client.soap.SoapBindingConfig;
import com.cerner.fsi.oen.xml.bind.JaxbContextCache;
import com.cerner.fsi.oen.xml.bind.JaxbUtils;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.namespace.QName;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Collection;
import java.util.List;

@TypeDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.display")
@TypeDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.description")
@ConnectionAdapterProfile(connectType = ConnectType.INITIATING, endpointTypes = { DestinationEndpoint.class }, protocolTypes = {
      SoapProtocol.class, XmlProtocol.class }, defaultProtocol = SoapProtocol.class, acknowledgable = true)
public class WebserviceClientConnectionAdapter extends BaseConnectionAdapter<WebserviceClientConnectionProperties> implements
      WebserviceClientConnectionAdapterDescriptor
{
   private volatile WebserviceClientFactory webserviceClientFactory;

   private volatile WebserviceClient webserviceClient;

   private volatile URL endpointAddressUrl;

   private volatile QName serviceQname;

   private volatile QName portQname;

   private volatile ServiceConfig serviceConfig;

   private volatile PortConfig portConfig;

   private volatile JAXBContext jaxbContext;

   public WebserviceClientConnectionAdapter()
   {
   }

   public WebserviceClientConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected WebserviceClientConnectionProperties initConnectionProperties()
   {
      return new WebserviceClientConnectionProperties();
   }

   @Override
   protected WebserviceClientConnectionURIAssembler initConnectionURIAssembler()
   {
      return new WebserviceClientConnectionURIAssembler(this);
   }

   @Override
   protected void doInit() throws Exception
   {
      webserviceClientFactory = endpoint.getOenContext().getObject(WebserviceClientFactory.class,
            WebserviceClientFactory.OEN_WEBSERVICE_CLIENT_FACTORY_NAME);

      if (webserviceClientFactory == null)
      {
         throw new NullPointerException("webserviceClientFactory");
      }

      if (getServiceName() == null)
      {
         throw new NullPointerException("serviceName");
      }
      if (getPortName() == null)
      {
         throw new NullPointerException("portName");
      }
   }

   @Override
   protected void doActivate(WebserviceClientConnectionProperties activeConnectionProperties) throws Exception
   {
      webserviceClient = webserviceClientFactory.createWebserviceClient();

      long connectionTimeout = activeConnectionProperties.getConnectionTimeout();
      if (connectionTimeout < 0)
      {
         connectionTimeout = 0;
      }
      activeConnectionProperties.setConnectionTimeout(connectionTimeout);

      long receiveTimeout = activeConnectionProperties.getReceiveTimeout();
      if (receiveTimeout < 0)
      {
         receiveTimeout = 0;
      }
      activeConnectionProperties.setReceiveTimeout(receiveTimeout);

      // Test the endpoint address as a valid URL.
      String endpointAddress = activeConnectionProperties.getEndpointAddress();
      if (endpointAddress != null)
      {
         try
         {
            URL addressUrl = new URL(endpointAddress);
            URI uri = new URI(addressUrl.getProtocol(),addressUrl.getHost(), addressUrl.getPath(), null);
            endpointAddressUrl = uri.toURL();
         }
         catch (MalformedURLException e)
         {
            ActivateConnectionAdapterException exception = new ActivateConnectionAdapterException(e, endpoint);
            exception.setSeverityLevel(OenSeverityLevel.SEVERITY_LEVEL_FATAL);
            throw exception;
         }

         if ("https".equals(endpointAddressUrl.getProtocol()))
         {
            activeConnectionProperties.setSslEnabled(true);
         }
      }

      String namespace = activeConnectionProperties.getNamespace();
      if (namespace == null)
      {
         throw new NullPointerException("namespace");
      }

      String serviceName = activeConnectionProperties.getServiceName();
      if (serviceName == null)
      {
         throw new NullPointerException("serviceName");
      }
      serviceQname = new QName(getNamespace(), serviceName);

      String portName = activeConnectionProperties.getPortName();
      if (portName == null)
      {
         throw new NullPointerException("portName");
      }
      portQname = new QName(getNamespace(), portName);

      if (activeConnectionProperties.isSslEnabled())
      {
         if (activeConnectionProperties.isUseKeystoreAsTruststore())
         {
            activeConnectionProperties.setTruststore(activeConnectionProperties.getKeystore());
            activeConnectionProperties.setTrustPassword(activeConnectionProperties.getKeystorePassword() != null ? activeConnectionProperties.getKeystorePassword()
                  : activeConnectionProperties.getKeyPassword());
         }
      }

      initClient(activeConnectionProperties);
   }

   private void initClient(WebserviceClientConnectionProperties connectionProperties) throws WebserviceClientInitException,
         ActivateConnectionAdapterException
   {
      webserviceClient = webserviceClientFactory.createWebserviceClient();

      serviceConfig = webserviceClient.getServiceConfig();
      portConfig = new PortConfig();
      serviceConfig.getPortConfigs().add(portConfig);

      serviceConfig.setServiceName(serviceQname);
      serviceConfig.setCacheSentBytes(endpoint.isAuditSendsEnabled());

      HttpServiceTransportConfig httpServiceTransportConfig = (HttpServiceTransportConfig) serviceConfig.getServiceTransportConfigs()
            .get("http");
      httpServiceTransportConfig.setMaxConnections(connectionProperties.getMaxConnections());
      httpServiceTransportConfig.setMaxPerHostConnections(connectionProperties.getMaxConnections());
      httpServiceTransportConfig.setConnectionTimeToLive(connectionProperties.getConnectionTimeToLive());
      httpServiceTransportConfig.setMultiplex(connectionProperties.isMultiplex());

      portConfig.setPortName(portQname);
      portConfig.setEndpointAddress(endpointAddressUrl);

      final XmlProtocol protocol = (XmlProtocol) endpoint.getActiveProtocol();

      Collection<String> elementPackages = protocol.getElementPackages();
      if (elementPackages != null)
      {
         try
         {
            jaxbContext = JaxbContextCache.get().getOrCreateJaxbContext(JaxbUtils.buildJaxbContextPathString(elementPackages));
         }
         catch (JAXBException e)
         {
            ActivateConnectionAdapterException exception = new ActivateConnectionAdapterException(e, endpoint);
            exception.setSeverityLevel(OenSeverityLevel.SEVERITY_LEVEL_FATAL);
            throw exception;
         }

         portConfig.setObjectType(new JaxbObjectType(jaxbContext));
      }
      else
      {
         portConfig.setObjectType(new SaxSourceObjectType());
      }

      final HttpTransportConfig httpTransportConfig;

      if (protocol instanceof SoapProtocol)
      {
         SoapBindingConfig<HttpTransportConfig> soapBindingConfig = new SoapBindingConfig<HttpTransportConfig>(
               new HttpTransportConfig());
         portConfig.setBindingConfig(soapBindingConfig);

         WebserviceClientUtils.setSoapBindingConfig(soapBindingConfig, (SoapProtocol) protocol, connectionProperties);

         httpTransportConfig = soapBindingConfig.getTransportConfig();
      }
      else
      {
         HttpBindingConfig httpBindingConfig = new HttpBindingConfig();
         portConfig.setBindingConfig(httpBindingConfig);

         httpTransportConfig = httpBindingConfig.getTransportConfig();
      }

      // HTTP Connection
      httpTransportConfig.setConnectionTimeout(connectionProperties.getConnectionTimeout());
      httpTransportConfig.setReceiveTimeout(connectionProperties.getReceiveTimeout());
      httpTransportConfig.setKeepAlive(connectionProperties.isKeepAlive());
      
      // HTTPS
      httpTransportConfig.setSslEnabled(connectionProperties.isSslEnabled());
      httpTransportConfig.setSslProtocol(connectionProperties.getSslProtocol());
      httpTransportConfig.setIncludeCypherFilters(connectionProperties.getIncludeCypherFilters());
      httpTransportConfig.setExcludeCypherFilters(connectionProperties.getExcludeCypherFilters());
      httpTransportConfig.setKeystore(connectionProperties.getKeystore());
      httpTransportConfig.setKeyPassword(connectionProperties.getKeyPassword());
      httpTransportConfig.setKeystorePassword(connectionProperties.getKeystorePassword());
      httpTransportConfig.setTruststore(connectionProperties.getTruststore());
      httpTransportConfig.setTrustPassword(connectionProperties.getTrustPassword());
      httpTransportConfig.setLoadCaCerts(connectionProperties.isLoadCaCerts());
      httpTransportConfig.setVerifyHost(connectionProperties.isVerifyHost());

      webserviceClient.init();
   }

   @Override
   protected Connection<?> doPrepareConnection() throws Exception
   {
      WebserviceClient webserviceClient = this.webserviceClient;
      PortConfig portConfig = this.portConfig;
      JAXBContext jaxbContext = this.jaxbContext;
      if (webserviceClient == null || portConfig == null)
      {
         return null;
      }

      return new WebserviceClientConnection(webserviceClient.createRequest(portQname), portConfig, jaxbContext, this);
   }

   @Override
   protected Connection<?> doAcquireConnection() throws Exception
   {
      return null;
   }

   @Override
   protected void doReleaseConnection(Connection<?> connection) throws Exception
   {
   }

   @Override
   protected void doRemoveConnection(Connection<?> connection)
   {
   }

   @Override
   protected void doInactivate() throws Exception
   {
      WebserviceClient webserviceClient = this.webserviceClient;
      if (webserviceClient != null)
      {
         webserviceClient.dispose();
         this.webserviceClient = null;
      }
      portConfig = null;
      jaxbContext = null;
   }

   @Override
   public WebserviceClientConnectionProperties getConnectionProperties()
   {
      return super.getConnectionProperties();
   }

   @Override
   protected WebserviceClientConnectionAdapterDescriptor getDescriptor()
   {
      return (WebserviceClientConnectionAdapterDescriptor) super.getDescriptor();
   }

   @Override
   public String getEndpointAddress()
   {
      return getDescriptor().getEndpointAddress();
   }

   @Override
   public String getNamespace()
   {
      return getDescriptor().getNamespace();
   }

   @Override
   public String getServiceName()
   {
      return getDescriptor().getServiceName();
   }

   @Override
   public String getPortName()
   {
      return getDescriptor().getPortName();
   }

   @Override
   public long getConnectionTimeout()
   {
      return getDescriptor().getConnectionTimeout();
   }

   @Override
   public long getReceiveTimeout()
   {
      return getDescriptor().getReceiveTimeout();
   }

   @Override
   public boolean isKeepAlive()
   {
      return getDescriptor().isKeepAlive();
   }

   @Override
   public int getConnectionTimeToLive()
   {
      return getDescriptor().getConnectionTimeToLive();
   }

   @Override
   public boolean isSslEnabled()
   {
      return getDescriptor().isSslEnabled();
   }

   @Override
   public String getSslProtocol()
   {
      return getDescriptor().getSslProtocol();
   }

   @Override
   public String getKeystore()
   {
      return getDescriptor().getKeystore();
   }

   @Override
   public String getKeystorePassword()
   {
      return getDescriptor().getKeystorePassword();
   }

   @Override
   public String getKeyPassword()
   {
      return getDescriptor().getKeyPassword();
   }

   @Override
   public String getTruststore()
   {
      return getDescriptor().getTruststore();
   }

   @Override
   public String getTrustPassword()
   {
      return getDescriptor().getTrustPassword();
   }

   @Override
   public boolean isLoadCaCerts()
   {
      return getDescriptor().isLoadCaCerts();
   }

   @Override
   public List<String> getIncludeCypherFilters()
   {
      return getDescriptor().getIncludeCypherFilters();
   }

   @Override
   public List<String> getExcludeCypherFilters()
   {
      return getDescriptor().getExcludeCypherFilters();
   }

   @Override
   public boolean isVerifyHost()
   {
      return getDescriptor().isVerifyHost();
   }

   @Override
   public boolean isMultiplex()
   {
      return getDescriptor().isMultiplex();
   }

   public ServiceConfig getServiceConfig()
   {
      return serviceConfig;
   }

   public PortConfig getPortConfig()
   {
      return portConfig;
   }

   public JAXBContext getJaxbContext()
   {
      return jaxbContext;
   }
}
