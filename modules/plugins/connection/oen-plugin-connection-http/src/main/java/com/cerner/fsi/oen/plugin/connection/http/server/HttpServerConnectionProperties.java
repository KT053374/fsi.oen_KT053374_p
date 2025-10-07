package com.cerner.fsi.oen.plugin.connection.http.server;

import java.util.List;

import com.cerner.fsi.oen.model.connection.BaseConnectionProperties;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionProperties;
import com.cerner.fsi.oen.model.connection.PersistentConnectionProperties;
import com.cerner.fsi.oen.plugin.connection.http.i18n.OenHttpConnI18n;
import com.cerner.fsi.oen.security.i18n.OenSecurityI18n;

public class HttpServerConnectionProperties extends BaseConnectionProperties implements MultiConnectionConnectionProperties,
      PersistentConnectionProperties, HttpServerConnectionAdapterDescriptor
{
   private static final long serialVersionUID = -292655971962922519L;

   public static final String DEFAULT_HOST = WILDCARD_ADDRESS;

   public static final int DEFAULT_PORT = DEFAULT_HTTP_PORT;

   public static final String DEFAULT_SERVLET_PATH = "/";

   public static final int DEFAULT_NACK_HTTP_STATUS_CODE = 500;

   public static final boolean DEFAULT_TRACE_ALLOWED = false;

   public static final boolean DEFAULT_OPTIONS_ALLOWED = false;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.host.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.host.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   @PropertyHidden
   private String host = DEFAULT_HOST;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.port.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.port.description")
   @PropertyRequired(true)
   private int port = DEFAULT_PORT;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.path.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.path.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   private String servletPath = DEFAULT_SERVLET_PATH;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.max_connections.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.max_connections.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private int maxConnections = DEFAULT_MAX_CONNECTIONS;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.nackhttpstatuscode.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.nackhttpstatuscode.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private int nackHttpStatusCode = DEFAULT_NACK_HTTP_STATUS_CODE;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.ssl_enabled.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.ssl_enabled.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected boolean sslEnabled;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.ssl_protocol.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.ssl_protocol.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected String sslProtocol = DEFAULT_SSL_PROTOCOL;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String keystore;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore_password.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore_password.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected String keystorePassword;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.key_password.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.key_password.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String keyPassword;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.truststore.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.truststore.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String truststore;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.trust_password.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.trust_password.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String trustPassword;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.load_ca_certs.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.load_ca_certs.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected boolean loadCaCerts;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.include_cypher_filters.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.include_cypher_filters.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected List<String> includeCypherFilters;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.exclude_cypher_filters.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.exclude_cypher_filters.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected List<String> excludeCypherFilters;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.authenticateclient.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.authenticateclient.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   private boolean authenticateClient;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.persistent_enabled.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.persistent_enabled.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private boolean persistentEnabled;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.trace_method_allowed.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.trace_method_allowed.description")
   @PropertyRequired(false)
   private boolean traceMethodAllowed = DEFAULT_TRACE_ALLOWED;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.options_method_allowed.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.options_method_allowed.description")
   @PropertyRequired(false)
   private boolean optionsMethodAllowed = DEFAULT_OPTIONS_ALLOWED;

   public HttpServerConnectionProperties()
   {
   }

   public HttpServerConnectionProperties(String host, int port, String servletPath, int maxConnections, int nackHttpStatusCode,
         boolean sslEnabled, String sslProtocol, String keystore, String keystorePassword, String keyPassword, String truststore,
         String trustPassword, boolean loadCaCerts, List<String> includeCypherFilters, List<String> excludeCypherFilters,
         boolean authenticateClient, boolean persistentEnabled, long prepareConnectionTimeout, long closeConversationTimeout,
         boolean traceMethodAllowed, boolean optionsMethodAllowed)
   {
      super(prepareConnectionTimeout, closeConversationTimeout);
      this.host = host;
      this.port = port;
      this.servletPath = servletPath;
      this.maxConnections = maxConnections;
      this.nackHttpStatusCode = nackHttpStatusCode;
      this.sslEnabled = sslEnabled;
      this.sslProtocol = sslProtocol;
      this.keystore = keystore;
      this.keystorePassword = keystorePassword;
      this.keyPassword = keyPassword;
      this.truststore = truststore;
      this.trustPassword = trustPassword;
      this.loadCaCerts = loadCaCerts;
      this.includeCypherFilters = includeCypherFilters;
      this.excludeCypherFilters = excludeCypherFilters;
      this.authenticateClient = authenticateClient;
      this.persistentEnabled = persistentEnabled;
      this.traceMethodAllowed = traceMethodAllowed;
      this.optionsMethodAllowed = optionsMethodAllowed;
   }

   @Override
   public String getHost()
   {
      return host;
   }

   public void setHost(String host)
   {
      this.host = host;
   }

   @Override
   public int getPort()
   {
      return port;
   }

   public void setPort(int port)
   {
      this.port = port;
   }

   @Override
   public String getServletPath()
   {
      return servletPath;
   }

   public void setServletPath(String servletPath)
   {
      this.servletPath = servletPath;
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
   public int getNackHttpStatusCode()
   {
      return nackHttpStatusCode;
   }

   public void setNackHttpStatusCode(int nackHttpStatusCode)
   {
      this.nackHttpStatusCode = nackHttpStatusCode;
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
   public boolean isAuthenticateClient()
   {
      return authenticateClient;
   }

   public void setAuthenticateClient(boolean authenticateClient)
   {
      this.authenticateClient = authenticateClient;
   }

   @Override
   public boolean isPersistentEnabled()
   {
      return persistentEnabled;
   }

   @Override
   public void setPersistentEnabled(boolean persistentEnabled)
   {
      this.persistentEnabled = persistentEnabled;
   }

   @Override
   public boolean isTraceMethodAllowed()
   {
       return traceMethodAllowed;
   }

   public void setTraceMethodAllowed(boolean traceMethodAllowed)
   {
       this.traceMethodAllowed = traceMethodAllowed;
   }

   @Override
   public boolean isOptionsMethodAllowed()
   {
       return optionsMethodAllowed;
   }

   public void setOptionsMethodAllowed(boolean optionsMethodAllowed)
   {
       this.optionsMethodAllowed = optionsMethodAllowed;
   }

   @Override
   public ConnectionProperties clone()
   {
      return new HttpServerConnectionProperties(host, port, servletPath, maxConnections, nackHttpStatusCode, sslEnabled,
            sslProtocol, keystore, keystorePassword, keyPassword, truststore, trustPassword, loadCaCerts, includeCypherFilters,
            excludeCypherFilters, authenticateClient, persistentEnabled, prepareConnectionTimeout, closeConversationTimeout,
            traceMethodAllowed, optionsMethodAllowed);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + (authenticateClient ? 1231 : 1237);
      result = prime * result + ((excludeCypherFilters == null) ? 0 : excludeCypherFilters.hashCode());
      result = prime * result + ((host == null) ? 0 : host.hashCode());
      result = prime * result + ((includeCypherFilters == null) ? 0 : includeCypherFilters.hashCode());
      result = prime * result + ((keyPassword == null) ? 0 : keyPassword.hashCode());
      result = prime * result + ((keystore == null) ? 0 : keystore.hashCode());
      result = prime * result + ((keystorePassword == null) ? 0 : keystorePassword.hashCode());
      result = prime * result + (loadCaCerts ? 1231 : 1237);
      result = prime * result + maxConnections;
      result = prime * result + nackHttpStatusCode;
      result = prime * result + (persistentEnabled ? 1231 : 1237);
      result = prime * result + port;
      result = prime * result + ((servletPath == null) ? 0 : servletPath.hashCode());
      result = prime * result + (sslEnabled ? 1231 : 1237);
      result = prime * result + ((sslProtocol == null) ? 0 : sslProtocol.hashCode());
      result = prime * result + ((trustPassword == null) ? 0 : trustPassword.hashCode());
      result = prime * result + ((truststore == null) ? 0 : truststore.hashCode());
      result = prime * result + (traceMethodAllowed ? 1234 : 1237);
      result = prime * result + (optionsMethodAllowed ? 1234 : 1237);
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }
      if (!super.equals(obj))
      {
         return false;
      }
      if (!(obj instanceof HttpServerConnectionProperties))
      {
         return false;
      }
      HttpServerConnectionProperties other = (HttpServerConnectionProperties) obj;
      if (authenticateClient != other.authenticateClient)
      {
         return false;
      }
      if (excludeCypherFilters == null)
      {
         if (other.excludeCypherFilters != null)
         {
            return false;
         }
      }
      else if (!excludeCypherFilters.equals(other.excludeCypherFilters))
      {
         return false;
      }
      if (host == null)
      {
         if (other.host != null)
         {
            return false;
         }
      }
      else if (!host.equals(other.host))
      {
         return false;
      }
      if (includeCypherFilters == null)
      {
         if (other.includeCypherFilters != null)
         {
            return false;
         }
      }
      else if (!includeCypherFilters.equals(other.includeCypherFilters))
      {
         return false;
      }
      if (keyPassword == null)
      {
         if (other.keyPassword != null)
         {
            return false;
         }
      }
      else if (!keyPassword.equals(other.keyPassword))
      {
         return false;
      }
      if (keystore == null)
      {
         if (other.keystore != null)
         {
            return false;
         }
      }
      else if (!keystore.equals(other.keystore))
      {
         return false;
      }
      if (keystorePassword == null)
      {
         if (other.keystorePassword != null)
         {
            return false;
         }
      }
      else if (!keystorePassword.equals(other.keystorePassword))
      {
         return false;
      }
      if (loadCaCerts != other.loadCaCerts)
      {
         return false;
      }
      if (maxConnections != other.maxConnections)
      {
         return false;
      }
      if (nackHttpStatusCode != other.nackHttpStatusCode)
      {
         return false;
      }
      if (persistentEnabled != other.persistentEnabled)
      {
         return false;
      }
      if (port != other.port)
      {
         return false;
      }
      if (servletPath == null)
      {
         if (other.servletPath != null)
         {
            return false;
         }
      }
      else if (!servletPath.equals(other.servletPath))
      {
         return false;
      }
      if (sslEnabled != other.sslEnabled)
      {
         return false;
      }
      if (sslProtocol == null)
      {
         if (other.sslProtocol != null)
         {
            return false;
         }
      }
      else if (!sslProtocol.equals(other.sslProtocol))
      {
         return false;
      }
      if (trustPassword == null)
      {
         if (other.trustPassword != null)
         {
            return false;
         }
      }
      else if (!trustPassword.equals(other.trustPassword))
      {
         return false;
      }
      if (truststore == null)
      {
         if (other.truststore != null)
         {
            return false;
         }
      }
      else if (!truststore.equals(other.truststore))
      {
         return false;
      }
      if (traceMethodAllowed != other.traceMethodAllowed)
      {
         return false;
      }
      if (optionsMethodAllowed != other.optionsMethodAllowed)
      {
         return false;
      }
      return true;
   }

   @Override
   public String toString()
   {
      return "HttpServerConnectionProperties [host=" + host + ", port=" + port + ", servletPath=" + servletPath
            + ", maxConnections=" + maxConnections + ", nackHttpStatusCode=" + nackHttpStatusCode + ", sslEnabled=" + sslEnabled
            + ", sslProtocol=" + sslProtocol + ", keystore=" + keystore + ", keystorePassword=" + keystorePassword
            + ", keyPassword=" + keyPassword + ", truststore=" + truststore + ", trustPassword=" + trustPassword + ", loadCaCerts="
            + loadCaCerts + ", includeCypherFilters=" + includeCypherFilters + ", excludeCypherFilters=" + excludeCypherFilters
            + ", authenticateClient=" + authenticateClient + ", persistentEnabled=" + persistentEnabled
            + ", prepareConnectionTimeout=" + prepareConnectionTimeout + ", closeConversationTimeout=" + closeConversationTimeout
            + ", traceMethodAllowed=" + traceMethodAllowed + ", optionsMethodAllowed=" + optionsMethodAllowed + "]";
   }

}
