package com.cerner.fsi.oen.plugin.connection.http.client;

import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.cerner.fsi.oen.model.connection.BaseConnectionProperties;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionProperties;
import com.cerner.fsi.oen.plugin.connection.http.i18n.OenHttpConnI18n;
import com.cerner.fsi.oen.security.i18n.OenSecurityI18n;

public class HttpClientConnectionProperties extends BaseConnectionProperties implements HttpClientConnectionAdapterDescriptor,
      MultiConnectionConnectionProperties
{
   protected static final long serialVersionUID = 4711898261816655641L;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.request_uri.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.request_uri.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String requestUri = DEFAULT_REQUEST_URI;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.request_method.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.request_method.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   @PropertyChoice({ "GET", "POST", "PUT", "DELETE", "HEAD", "OPTIONS" })
   protected String requestMethod = DEFAULT_REQUEST_METHOD;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.connection_timeout.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.connection_timeout.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected int connectionTimeout = DEFAULT_CONNECTION_TIMEOUT;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.keep_alive.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.keep_alive.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected boolean keepAlive = DEFAULT_KEEP_ALIVE;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.socket_buffer_size.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.socket_buffer_size.description")
   @PropertyRequired(false)
   protected int socketBufferSize;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.so_timeout.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.so_timeout.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected int soTimeout;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.so_linger.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.so_linger.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected int soLinger;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.so_keep_alive.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.so_keep_alive.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected boolean soKeepAlive;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.tcpNoDelay.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.tcpNoDelay.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected boolean tcpNoDelay;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.min_chunk_size.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.min_chunk_size.description")
   @PropertyRequired(false)
   protected Integer minChunkSize;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.max_connections.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.max_connections.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected int maxConnections = HttpClientConnectionAdapterDescriptor.DEFAULT_MAX_CONNECTIONS;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.connection_time_to_live.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.connection_time_to_live.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected long connectionTimeToLive = DEFAULT_CONNECTION_TIME_TO_LIVE;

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

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.verify_host.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.verify_host.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected boolean verifyHost = DEFAULT_VERIFY_HOST;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.user_agent.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.user_agent.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected String userAgent;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.strict_transfer_encoding.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.strict_transfer_encoding.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected boolean strictTransferEncoding;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.use_expect_continue.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.use_expect_continue.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected boolean useExpectContinue;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.wait_for_continue_timeout.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.wait_for_continue_timeout.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected long waitForContinueTimeout;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.chunked.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.chunked.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected Boolean chunked;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.form_parameters.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.form_parameters.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String formParameters;

   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.canonicalize_host.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpclient.canonicalize_host.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected boolean canonicalizeHost = true;

   public HttpClientConnectionProperties()
   {
   }

   public HttpClientConnectionProperties(String requestUri, String requestMethod, int connectionTimeout, boolean keepAlive,
                                         int socketBufferSize, int soTimeout, int soLinger, boolean soKeepAlive, boolean tcpNoDelay, Integer minChunkSize,
                                         int maxConnections, long connectionTimeToLive, boolean sslEnabled, String sslProtocol, String keystore,
                                         String keystorePassword, String keyPassword, String truststore, String trustPassword, boolean loadCaCerts,
                                         List<String> includeCypherFilters, List<String> excludeCypherFilters, boolean verifyHost, String userAgent,
                                         boolean strictTransferEncoding, boolean useExpectContinue, long waitForContinueTimeout, Boolean chunked,
                                         long prepareConnectionTimeout, long closeConversationTimeout, String formParameters, boolean canonicalizeHost)
   {
      super(prepareConnectionTimeout, closeConversationTimeout);

      this.requestUri = requestUri;
      this.requestMethod = requestMethod;
      this.connectionTimeout = connectionTimeout;
      this.keepAlive = keepAlive;
      this.socketBufferSize = socketBufferSize;
      this.soTimeout = soTimeout;
      this.soLinger = soLinger;
      this.soKeepAlive = soKeepAlive;
      this.tcpNoDelay = tcpNoDelay;
      this.minChunkSize = minChunkSize;
      this.maxConnections = maxConnections;
      this.connectionTimeToLive = connectionTimeToLive;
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
      this.verifyHost = verifyHost;
      this.userAgent = userAgent;
      this.strictTransferEncoding = strictTransferEncoding;
      this.useExpectContinue = useExpectContinue;
      this.waitForContinueTimeout = waitForContinueTimeout;
      this.chunked = chunked;
      this.formParameters = formParameters;
      this.canonicalizeHost = canonicalizeHost;
   }

   @Override
   public String getRequestUri()
   {
      return requestUri;
   }

   public void setRequestUri(String requestUri)
   {
      this.requestUri = requestUri;
   }

   @Override
   public String getRequestMethod()
   {
      return requestMethod;
   }

   public void setRequestMethod(String requestMethod)
   {
      this.requestMethod = requestMethod;
   }

   @Override
   public int getConnectionTimeout()
   {
      return connectionTimeout;
   }

   public void setConnectionTimeout(int connectionTimeout)
   {
      this.connectionTimeout = connectionTimeout;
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
   public int getSocketBufferSize()
   {
      return socketBufferSize;
   }

   public void setSocketBufferSize(int socketBufferSize)
   {
      this.socketBufferSize = socketBufferSize;
   }

   @Override
   public int getSoTimeout()
   {
      return soTimeout;
   }

   public void setSoTimeout(int soTimeout)
   {
      this.soTimeout = soTimeout;
   }

   @Override
   public int getSoLinger()
   {
      return soLinger;
   }

   public void setSoLinger(int soLinger)
   {
      this.soLinger = soLinger;
   }

   @Override
   public boolean isSoKeepAlive()
   {
      return soKeepAlive;
   }

   public void setSoKeepAlive(boolean soKeepAlive)
   {
      this.soKeepAlive = soKeepAlive;
   }

   @Override
   public boolean isTcpNoDelay()
   {
      return tcpNoDelay;
   }

   public void setTcpNoDelay(boolean tcpNoDelay)
   {
      this.tcpNoDelay = tcpNoDelay;
   }

   @Override
   public Integer getMinChunkSize()
   {
      return minChunkSize;
   }

   public void setMinChunkSize(Integer minChunkSize)
   {
      this.minChunkSize = minChunkSize;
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
   public long getConnectionTimeToLive()
   {
      return connectionTimeToLive;
   }

   public void setConnectionTimeToLive(long connectionTimeToLive)
   {
      this.connectionTimeToLive = connectionTimeToLive;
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
   public boolean isVerifyHost()
   {
      return verifyHost;
   }

   public void setVerifyHost(boolean verifyHost)
   {
      this.verifyHost = verifyHost;
   }

   @Override
   public String getUserAgent()
   {
      return userAgent;
   }

   public void setUserAgent(String userAgent)
   {
      this.userAgent = userAgent;
   }

   @Override
   public boolean isStrictTransferEncoding()
   {
      return strictTransferEncoding;
   }

   public void setStrictTransferEncoding(boolean strictTransferEncoding)
   {
      this.strictTransferEncoding = strictTransferEncoding;
   }

   @Override
   public boolean isUseExpectContinue()
   {
      return useExpectContinue;
   }

   public void setUseExpectContinue(boolean useExpectContinue)
   {
      this.useExpectContinue = useExpectContinue;
   }

   @Override
   public long getWaitForContinueTimeout()
   {
      return waitForContinueTimeout;
   }

   public void setWaitForContinueTimeout(long waitForContinueTimeout)
   {
      this.waitForContinueTimeout = waitForContinueTimeout;
   }

   @Override
   public Boolean getChunked()
   {
      return chunked;
   }

   public void setChunked(Boolean chunked)
   {
      this.chunked = chunked;
   }

   @Override
   public String getFormParameters()
   {
      return formParameters;
   }

   public void setFormParameters(String formParameters)
   {
      this.formParameters = StringUtils.trimToNull(formParameters);
   }

   public boolean isCanonicalizeHost()
   {
      return canonicalizeHost;
   }

   public void setCanonicalizeHost(boolean canonicalizeHost) {
      this.canonicalizeHost = canonicalizeHost;
   }

   @Override
   public ConnectionProperties clone()
   {
      return new HttpClientConnectionProperties(requestUri, requestMethod, connectionTimeout, keepAlive, socketBufferSize,
              soTimeout, soLinger, soKeepAlive, tcpNoDelay, minChunkSize, maxConnections, connectionTimeToLive, sslEnabled,
              sslProtocol, keystore, keystorePassword, keyPassword, truststore, trustPassword, loadCaCerts, includeCypherFilters,
              excludeCypherFilters, verifyHost, userAgent, strictTransferEncoding, useExpectContinue, waitForContinueTimeout,
              chunked, prepareConnectionTimeout, closeConversationTimeout, formParameters, canonicalizeHost);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + ((chunked == null) ? 0 : chunked.hashCode());
      result = prime * result + (int) (connectionTimeToLive ^ (connectionTimeToLive >>> 32));
      result = prime * result + (connectionTimeout ^ (connectionTimeout >>> 32));
      result = prime * result + ((excludeCypherFilters == null) ? 0 : excludeCypherFilters.hashCode());
      result = prime * result + ((includeCypherFilters == null) ? 0 : includeCypherFilters.hashCode());
      result = prime * result + (keepAlive ? 1231 : 1237);
      result = prime * result + ((keyPassword == null) ? 0 : keyPassword.hashCode());
      result = prime * result + ((keystore == null) ? 0 : keystore.hashCode());
      result = prime * result + ((keystorePassword == null) ? 0 : keystorePassword.hashCode());
      result = prime * result + (loadCaCerts ? 1231 : 1237);
      result = prime * result + maxConnections;
      result = prime * result + ((minChunkSize == null) ? 0 : minChunkSize.hashCode());
      result = prime * result + ((requestMethod == null) ? 0 : requestMethod.hashCode());
      result = prime * result + ((requestUri == null) ? 0 : requestUri.hashCode());
      result = prime * result + (soKeepAlive ? 1231 : 1237);
      result = prime * result + soLinger;
      result = prime * result + (soTimeout ^ (soTimeout >>> 32));
      result = prime * result + socketBufferSize;
      result = prime * result + (sslEnabled ? 1231 : 1237);
      result = prime * result + ((sslProtocol == null) ? 0 : sslProtocol.hashCode());
      result = prime * result + (strictTransferEncoding ? 1231 : 1237);
      result = prime * result + (tcpNoDelay ? 1231 : 1237);
      result = prime * result + ((trustPassword == null) ? 0 : trustPassword.hashCode());
      result = prime * result + ((truststore == null) ? 0 : truststore.hashCode());
      result = prime * result + (useExpectContinue ? 1231 : 1237);
      result = prime * result + ((userAgent == null) ? 0 : userAgent.hashCode());
      result = prime * result + (verifyHost ? 1231 : 1237);
      result = prime * result + (int) (waitForContinueTimeout ^ (waitForContinueTimeout >>> 32));
      result = prime * result + ((formParameters == null) ? 0 : formParameters.hashCode());
      result = prime * result + (canonicalizeHost ? 1231 : 1237);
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
      if (!(obj instanceof HttpClientConnectionProperties))
      {
         return false;
      }
      HttpClientConnectionProperties other = (HttpClientConnectionProperties) obj;
      if (chunked == null)
      {
         if (other.chunked != null)
         {
            return false;
         }
      }
      else if (!chunked.equals(other.chunked))
      {
         return false;
      }
      if (connectionTimeToLive != other.connectionTimeToLive)
      {
         return false;
      }
      if (connectionTimeout != other.connectionTimeout)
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
      if (keepAlive != other.keepAlive)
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
      if (minChunkSize == null)
      {
         if (other.minChunkSize != null)
         {
            return false;
         }
      }
      else if (!minChunkSize.equals(other.minChunkSize))
      {
         return false;
      }
      if (requestMethod == null)
      {
         if (other.requestMethod != null)
         {
            return false;
         }
      }
      else if (!requestMethod.equals(other.requestMethod))
      {
         return false;
      }
      if (requestUri == null)
      {
         if (other.requestUri != null)
         {
            return false;
         }
      }
      else if (!requestUri.equals(other.requestUri))
      {
         return false;
      }
      if (soKeepAlive != other.soKeepAlive)
      {
         return false;
      }
      if (soLinger != other.soLinger)
      {
         return false;
      }
      if (soTimeout != other.soTimeout)
      {
         return false;
      }
      if (socketBufferSize != other.socketBufferSize)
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
      if (strictTransferEncoding != other.strictTransferEncoding)
      {
         return false;
      }
      if (tcpNoDelay != other.tcpNoDelay)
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
      if (useExpectContinue != other.useExpectContinue)
      {
         return false;
      }
      if (userAgent == null)
      {
         if (other.userAgent != null)
         {
            return false;
         }
      }
      else if (!userAgent.equals(other.userAgent))
      {
         return false;
      }
      if (verifyHost != other.verifyHost)
      {
         return false;
      }
      if (waitForContinueTimeout != other.waitForContinueTimeout)
      {
         return false;
      }
      if (formParameters == null)
      {
         if (other.formParameters != null)
         {
            return false;
         }
      }
      else if (!formParameters.equals(other.formParameters))
      {
         return false;
      }
      if (canonicalizeHost != other.canonicalizeHost)
      {
         return false;
      }

      return true;
   }

   @Override
   public String toString()
   {
      return "HttpClientConnectionProperties [requestUri=" + requestUri + ", requestMethod=" + requestMethod
              + ", connectionTimeout=" + connectionTimeout + ", keepAlive=" + keepAlive + ", socketBufferSize=" + socketBufferSize
              + ", soTimeout=" + soTimeout + ", soLinger=" + soLinger + ", soKeepAlive=" + soKeepAlive + ", tcpNoDelay=" + tcpNoDelay
              + ", minChunkSize=" + minChunkSize + ", maxConnections=" + maxConnections + ", connectionTimeToLive="
              + connectionTimeToLive + ", sslEnabled=" + sslEnabled + ", sslProtocol=" + sslProtocol + ", keystore=" + keystore
              + ", keystorePassword=" + keystorePassword + ", keyPassword=" + keyPassword + ", truststore=" + truststore
              + ", trustPassword=" + trustPassword + ", loadCaCerts=" + loadCaCerts + ", includeCypherFilters="
              + includeCypherFilters + ", excludeCypherFilters=" + excludeCypherFilters + ", verifyHost=" + verifyHost
              + ", userAgent=" + userAgent + ", strictTransferEncoding=" + strictTransferEncoding + ", useExpectContinue="
              + useExpectContinue + ", waitForContinueTimeout=" + waitForContinueTimeout + ", chunked=" + chunked
              + ", formParameters=" + formParameters + ", canonicalizeHost=" + canonicalizeHost + "]";
   }

}
