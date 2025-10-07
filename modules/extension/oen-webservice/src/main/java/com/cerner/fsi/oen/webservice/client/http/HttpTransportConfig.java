package com.cerner.fsi.oen.webservice.client.http;

import java.util.List;

import com.cerner.fsi.oen.security.ssl.TlsClientConfig;
import com.cerner.fsi.oen.webservice.client.TransportConfig;
import com.cerner.fsi.oen.webservice.client.http.auth.HttpAuthPolicy;
import com.cerner.fsi.oen.webservice.client.session.SessionConfig;

public class HttpTransportConfig implements TransportConfig, TlsClientConfig
{
   private final HttpRequestParameters defaultRequestParameters = new HttpRequestParameters();

   private final SessionConfig<HttpSessionData> sessionConfig = new SessionConfig<HttpSessionData>();

   private Long receiveTimeout;

   private Long connectionTimeout;

   private Boolean keepAlive;

   private Boolean chunked;

   private Integer minChunkSize;

   private boolean sslEnabled;

   private String sslProtocol;

   private String keystore;

   private String keyPassword;

   private String keystorePassword;

   private String truststore;

   private String trustPassword;

   private List<String> includeCypherFilters;

   private List<String> excludeCypherFilters;

   private boolean loadCaCerts;

   private boolean verifyHost;

   private HttpAuthPolicy authPolicy;

   public HttpTransportConfig()
   {
   }

   @Override
   public String getScheme()
   {
      return isSslEnabled() ? "https" : "http";
   }

   @Override
   public HttpRequestParameters createRequestParameters()
   {
      return new HttpRequestParameters();
   }

   @Override
   public HttpRequestParameters getDefaultRequestParameters()
   {
      return defaultRequestParameters;
   }

   public SessionConfig<HttpSessionData> getSessionConfig()
   {
      return sessionConfig;
   }

   public Long getReceiveTimeout()
   {
      return receiveTimeout;
   }

   public void setReceiveTimeout(Long receiveTimeout)
   {
      this.receiveTimeout = receiveTimeout;
   }

   public Long getConnectionTimeout()
   {
      return connectionTimeout;
   }

   public void setConnectionTimeout(Long connectionTimeout)
   {
      this.connectionTimeout = connectionTimeout;
   }

   public Boolean getKeepAlive()
   {
      return keepAlive;
   }

   public void setKeepAlive(Boolean keepAlive)
   {
      this.keepAlive = keepAlive;
   }

   public Boolean getChunked()
   {
      return chunked;
   }

   public void setChunked(Boolean chunked)
   {
      this.chunked = chunked;
   }

   public Integer getMinChunkSize()
   {
      return minChunkSize;
   }

   public void setMinChunkSize(Integer minChunkSize)
   {
      this.minChunkSize = minChunkSize;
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
   public String getKeyPassword()
   {
      return keyPassword;
   }

   public void setKeyPassword(String keyPassword)
   {
      this.keyPassword = keyPassword;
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
   public boolean isLoadCaCerts()
   {
      return loadCaCerts;
   }

   public void setLoadCaCerts(boolean loadCaCerts)
   {
      this.loadCaCerts = loadCaCerts;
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

   public HttpAuthPolicy getAuthPolicy()
   {
      return authPolicy;
   }

   public void setAuthPolicy(HttpAuthPolicy authPolicy)
   {
      this.authPolicy = authPolicy;
   }

   @Override
   public String toString()
   {
      return "HttpTransportConfig [defaultRequestParameters=" + defaultRequestParameters + ", receiveTimeout=" + receiveTimeout
            + ", connectionTimeout=" + connectionTimeout + ", keepAlive=" + keepAlive + ", chunked=" + chunked + ", minChunkSize="
            + minChunkSize + ", sslEnabled=" + sslEnabled + ", sslProtocol=" + sslProtocol + ", keystore=" + keystore
            + ", keyPassword=" + keyPassword + ", keystorePassword=" + keystorePassword + ", truststore=" + truststore
            + ", trustPassword=" + trustPassword + ", includeCypherFilters=" + includeCypherFilters + ", excludeCypherFilters="
            + excludeCypherFilters + ", loadCaCerts=" + loadCaCerts + ", verifyHost=" + verifyHost + ", authPolicy=" + authPolicy
            + "]";
   }
}
