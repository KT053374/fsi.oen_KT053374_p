package com.cerner.fsi.oen.plugin.connection.webservice.client;

import java.util.List;

import com.cerner.fsi.oen.model.connection.BaseConnectionProperties;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionProperties;
import com.cerner.fsi.oen.plugin.connection.webservice.i18n.OenWebserviceConnI18n;
import com.cerner.fsi.oen.security.i18n.OenSecurityI18n;

public class WebserviceClientConnectionProperties extends BaseConnectionProperties implements
      WebserviceClientConnectionAdapterDescriptor, MultiConnectionConnectionProperties
{
   private static final long serialVersionUID = -5433162107451282098L;

   private static final int DEFAULT_MAX_CONNECTIONS = 5;

   private static final int DEFAULT_CONNECTION_TIME_TO_LIVE = 60000;

   private static final boolean DEFAULT_MULTIPLEX = false;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.endpointaddress.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.endpointaddress.description")
   @PropertyRequired(true)
   private String endpointAddress;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.namespace.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.namespace.description")
   @PropertyRequired(true)
   private String namespace;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.servicename.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.servicename.description")
   @PropertyRequired(true)
   private String serviceName;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.portname.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.portname.description")
   @PropertyRequired(true)
   private String portName;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.connectiontimeout.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.connectiontimeout.description")
   @PropertyRequired(false)
   private long connectionTimeout = DEFAULT_CONNECTION_TIMEOUT;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.receivetimeout.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.receivetimeout.description")
   @PropertyRequired(false)
   private long receiveTimeout = DEFAULT_RECEIVE_TIMEOUT;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.keepalive.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.keepalive.description")
   @PropertyRequired(false)
   private boolean keepAlive;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.webserviceclient.sslenabled.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.webserviceclient.sslenabled.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   private boolean sslEnabled;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.ssl_protocol.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.ssl_protocol.description")
   @PropertyRequired(false)
   private String sslProtocol = DEFAULT_SSL_PROTOCOL;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   private String keystore;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore_password.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore_password.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   private String keystorePassword;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.key_password.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.key_password.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private String keyPassword;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.use_keystore_as_truststore.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.use_keystore_as_truststore.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   private boolean useKeystoreAsTruststore = DEFAULT_USE_KEYSTORE_AS_TRUSTSTORE;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.truststore.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.truststore.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   private String truststore;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.trust_password.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.trust_password.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   private String trustPassword;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.load_ca_certs.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.load_ca_certs.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private boolean loadCaCerts;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.include_cypher_filters.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.include_cypher_filters.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private List<String> includeCypherFilters;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.exclude_cypher_filters.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.exclude_cypher_filters.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private List<String> excludeCypherFilters;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.verify_host.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.verify_host.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   private boolean verifyHost = DEFAULT_VERIFY_HOST;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.max_connections.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.max_connections.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   private int maxConnections = DEFAULT_MAX_CONNECTIONS;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.connection_time_to_live.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.connection_time_to_live.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private int connectionTimeToLive = DEFAULT_CONNECTION_TIME_TO_LIVE;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.enable_multiplexing.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.connection.properties.webserviceclient.enable_multiplexing.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private boolean multiplex = DEFAULT_MULTIPLEX;

   public WebserviceClientConnectionProperties()
   {
   }

   public WebserviceClientConnectionProperties(String endpointAddress, String namespace, String serviceName, String portName,
         long connectionTimeout, long receiveTimeout, boolean keepAlive, boolean sslEnabled, String sslProtocol, String keystore,
         String keystorePassword, String keyPassword, boolean useKeystoreAsTruststore, String truststore, String trustPassword,
         boolean loadCaCerts, List<String> includeCypherFilters, List<String> excludeCypherFilters, boolean verifyHost,
         int maxConnections, int connectionTimeToLive, long prepareConnectionTimeout, long closeConversationTimeout,
         boolean multiplexing)
   {
      super();
      this.endpointAddress = endpointAddress;
      this.namespace = namespace;
      this.serviceName = serviceName;
      this.portName = portName;
      this.connectionTimeout = connectionTimeout;
      this.receiveTimeout = receiveTimeout;
      this.keepAlive = keepAlive;
      this.sslEnabled = sslEnabled;
      this.sslProtocol = sslProtocol;
      this.keystore = keystore;
      this.keystorePassword = keystorePassword;
      this.keyPassword = keyPassword;
      this.useKeystoreAsTruststore = useKeystoreAsTruststore;
      this.truststore = truststore;
      this.trustPassword = trustPassword;
      this.loadCaCerts = loadCaCerts;
      this.includeCypherFilters = includeCypherFilters;
      this.excludeCypherFilters = excludeCypherFilters;
      this.verifyHost = verifyHost;
      this.maxConnections = maxConnections;
      this.connectionTimeToLive = connectionTimeToLive;
      this.prepareConnectionTimeout = prepareConnectionTimeout;
      this.closeConversationTimeout = closeConversationTimeout;
      this.multiplex = multiplexing;
   }

   @Override
   public String getEndpointAddress()
   {
      return endpointAddress;
   }

   public void setEndpointAddress(String endpointAddress)
   {
      this.endpointAddress = endpointAddress;
   }

   @Override
   public String getNamespace()
   {
      return namespace;
   }

   public void setNamespace(String namespace)
   {
      this.namespace = namespace;
   }

   @Override
   public String getServiceName()
   {
      return serviceName;
   }

   public void setServiceName(String serviceName)
   {
      this.serviceName = serviceName;
   }

   @Override
   public String getPortName()
   {
      return portName;
   }

   public void setPortName(String portName)
   {
      this.portName = portName;
   }

   @Override
   public long getConnectionTimeout()
   {
      return connectionTimeout;
   }

   public void setConnectionTimeout(long connectionTimeout)
   {
      this.connectionTimeout = connectionTimeout;
   }

   @Override
   public long getReceiveTimeout()
   {
      return receiveTimeout;
   }

   public void setReceiveTimeout(long receiveTimeout)
   {
      this.receiveTimeout = receiveTimeout;
   }

   @Override
   public boolean isKeepAlive()
   {
      return keepAlive;
   }

   public void setKeepAlive(boolean keepAlive)
   {
      this.keepAlive = keepAlive;
   }

   @Override
   public boolean isSslEnabled()
   {
      return sslEnabled;
   }

   public void setSslEnabled(boolean sslEnabled)
   {
      this.sslEnabled = sslEnabled;
   }

   @Override
   public String getSslProtocol()
   {
      return sslProtocol;
   }

   public void setSslProtocol(String sslProtocol)
   {
      this.sslProtocol = sslProtocol;
   }

   @Override
   public String getKeystore()
   {
      return keystore;
   }

   public void setKeystore(String keystore)
   {
      this.keystore = keystore;
   }

   @Override
   public String getKeystorePassword()
   {
      return keystorePassword;
   }

   public void setKeystorePassword(String keystorePassword)
   {
      this.keystorePassword = keystorePassword;
   }

   @Override
   public String getKeyPassword()
   {
      return keyPassword;
   }

   public void setKeyPassword(String keyPassword)
   {
      this.keyPassword = keyPassword;
   }

   public boolean isUseKeystoreAsTruststore()
   {
      return useKeystoreAsTruststore;
   }

   public void setUseKeystoreAsTruststore(boolean useKeystoreAsTruststore)
   {
      this.useKeystoreAsTruststore = useKeystoreAsTruststore;
   }

   @Override
   public String getTruststore()
   {
      return truststore;
   }

   public void setTruststore(String truststore)
   {
      this.truststore = truststore;
   }

   @Override
   public String getTrustPassword()
   {
      return trustPassword;
   }

   public void setTrustPassword(String trustPassword)
   {
      this.trustPassword = trustPassword;
   }

   @Override
   public boolean isLoadCaCerts()
   {
      return loadCaCerts;
   }

   public void setLoadCaCerts(boolean loadCaCerts)
   {
      this.loadCaCerts = loadCaCerts;
   }

   @Override
   public List<String> getIncludeCypherFilters()
   {
      return includeCypherFilters;
   }

   public void setIncludeCypherFilters(List<String> includeCypherFilters)
   {
      this.includeCypherFilters = includeCypherFilters;
   }

   @Override
   public List<String> getExcludeCypherFilters()
   {
      return excludeCypherFilters;
   }

   public void setExcludeCypherFilters(List<String> excludeCypherFilters)
   {
      this.excludeCypherFilters = excludeCypherFilters;
   }

   @Override
   public boolean isVerifyHost()
   {
      return verifyHost;
   }

   public void setVerifyHost(boolean verifyHost)
   {
      this.verifyHost = verifyHost;
   }

   @Override
   public int getMaxConnections()
   {
      return maxConnections;
   }

   @Override
   public void setMaxConnections(int maxConnections)
   {
      this.maxConnections = maxConnections;
   }

   @Override
   public int getConnectionTimeToLive()
   {
      return connectionTimeToLive;
   }

   public void setConnectionTimeToLive(int connectionTimeToLive)
   {
      this.connectionTimeToLive = connectionTimeToLive;
   }

   public boolean isMultiplex()
   {
      return multiplex;
   }

   public void setMultiplex(boolean multiplex)
   {
      this.multiplex = multiplex;
   }

   @Override
   public ConnectionProperties clone()
   {
      return new WebserviceClientConnectionProperties(endpointAddress, namespace, serviceName, portName, connectionTimeout,
            receiveTimeout, keepAlive, sslEnabled, sslProtocol, keystore, keystorePassword, keyPassword, useKeystoreAsTruststore,
            truststore, trustPassword, loadCaCerts, includeCypherFilters, excludeCypherFilters, verifyHost, maxConnections,
            connectionTimeToLive, prepareConnectionTimeout, closeConversationTimeout, multiplex);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + connectionTimeToLive;
      result = prime * result + (int) (connectionTimeout ^ (connectionTimeout >>> 32));
      result = prime * result + (multiplex ? 1231 : 1237);
      result = prime * result + ((endpointAddress == null) ? 0 : endpointAddress.hashCode());
      result = prime * result + ((excludeCypherFilters == null) ? 0 : excludeCypherFilters.hashCode());
      result = prime * result + ((includeCypherFilters == null) ? 0 : includeCypherFilters.hashCode());
      result = prime * result + (keepAlive ? 1231 : 1237);
      result = prime * result + ((keyPassword == null) ? 0 : keyPassword.hashCode());
      result = prime * result + ((keystore == null) ? 0 : keystore.hashCode());
      result = prime * result + ((keystorePassword == null) ? 0 : keystorePassword.hashCode());
      result = prime * result + (loadCaCerts ? 1231 : 1237);
      result = prime * result + maxConnections;
      result = prime * result + ((namespace == null) ? 0 : namespace.hashCode());
      result = prime * result + ((portName == null) ? 0 : portName.hashCode());
      result = prime * result + (int) (receiveTimeout ^ (receiveTimeout >>> 32));
      result = prime * result + ((serviceName == null) ? 0 : serviceName.hashCode());
      result = prime * result + (sslEnabled ? 1231 : 1237);
      result = prime * result + ((sslProtocol == null) ? 0 : sslProtocol.hashCode());
      result = prime * result + ((trustPassword == null) ? 0 : trustPassword.hashCode());
      result = prime * result + ((truststore == null) ? 0 : truststore.hashCode());
      result = prime * result + (useKeystoreAsTruststore ? 1231 : 1237);
      result = prime * result + (verifyHost ? 1231 : 1237);
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
         return true;
      if (!super.equals(obj))
         return false;
      if (getClass() != obj.getClass())
         return false;
      WebserviceClientConnectionProperties other = (WebserviceClientConnectionProperties) obj;
      if (connectionTimeToLive != other.connectionTimeToLive)
         return false;
      if (connectionTimeout != other.connectionTimeout)
         return false;
      if (multiplex != other.multiplex)
         return false;
      if (endpointAddress == null)
      {
         if (other.endpointAddress != null)
            return false;
      }
      else if (!endpointAddress.equals(other.endpointAddress))
         return false;
      if (excludeCypherFilters == null)
      {
         if (other.excludeCypherFilters != null)
            return false;
      }
      else if (!excludeCypherFilters.equals(other.excludeCypherFilters))
         return false;
      if (includeCypherFilters == null)
      {
         if (other.includeCypherFilters != null)
            return false;
      }
      else if (!includeCypherFilters.equals(other.includeCypherFilters))
         return false;
      if (keepAlive != other.keepAlive)
         return false;
      if (keyPassword == null)
      {
         if (other.keyPassword != null)
            return false;
      }
      else if (!keyPassword.equals(other.keyPassword))
         return false;
      if (keystore == null)
      {
         if (other.keystore != null)
            return false;
      }
      else if (!keystore.equals(other.keystore))
         return false;
      if (keystorePassword == null)
      {
         if (other.keystorePassword != null)
            return false;
      }
      else if (!keystorePassword.equals(other.keystorePassword))
         return false;
      if (loadCaCerts != other.loadCaCerts)
         return false;
      if (maxConnections != other.maxConnections)
         return false;
      if (namespace == null)
      {
         if (other.namespace != null)
            return false;
      }
      else if (!namespace.equals(other.namespace))
         return false;
      if (portName == null)
      {
         if (other.portName != null)
            return false;
      }
      else if (!portName.equals(other.portName))
         return false;
      if (receiveTimeout != other.receiveTimeout)
         return false;
      if (serviceName == null)
      {
         if (other.serviceName != null)
            return false;
      }
      else if (!serviceName.equals(other.serviceName))
         return false;
      if (sslEnabled != other.sslEnabled)
         return false;
      if (sslProtocol == null)
      {
         if (other.sslProtocol != null)
            return false;
      }
      else if (!sslProtocol.equals(other.sslProtocol))
         return false;
      if (trustPassword == null)
      {
         if (other.trustPassword != null)
            return false;
      }
      else if (!trustPassword.equals(other.trustPassword))
         return false;
      if (truststore == null)
      {
         if (other.truststore != null)
            return false;
      }
      else if (!truststore.equals(other.truststore))
         return false;
      if (useKeystoreAsTruststore != other.useKeystoreAsTruststore)
         return false;
      if (verifyHost != other.verifyHost)
         return false;
      return true;
   }

   @Override
   public String toString()
   {
      return "WebserviceClientConnectionProperties [endpointAddress=" + endpointAddress + ", namespace=" + namespace
            + ", serviceName=" + serviceName + ", portName=" + portName + ", connectionTimeout=" + connectionTimeout
            + ", receiveTimeout=" + receiveTimeout + ", keepAlive=" + keepAlive + ", sslEnabled=" + sslEnabled + ", sslProtocol="
            + sslProtocol + ", keystore=" + keystore + ", keystorePassword=" + keystorePassword + ", keyPassword=" + keyPassword
            + ", useKeystoreAsTruststore=" + useKeystoreAsTruststore + ", truststore=" + truststore + ", trustPassword="
            + trustPassword + ", loadCaCerts=" + loadCaCerts + ", includeCypherFilters=" + includeCypherFilters
            + ", excludeCypherFilters=" + excludeCypherFilters + ", verifyHost=" + verifyHost + ", maxConnections="
            + maxConnections + ", connectionTimeToLive=" + connectionTimeToLive + ", multiplexing=" + multiplex
            + ", prepareConnectionTimeout=" + prepareConnectionTimeout + ", closeConversationTimeout=" + closeConversationTimeout
            + "]";
   }

}
