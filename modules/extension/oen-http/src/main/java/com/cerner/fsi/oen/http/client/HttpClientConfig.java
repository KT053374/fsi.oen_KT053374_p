package com.cerner.fsi.oen.http.client;

import java.util.List;

import com.cerner.fsi.oen.security.ssl.TlsClientConfig;

public class HttpClientConfig implements TlsClientConfig
{
   private final HttpRequestParameters defaultRequestParameters = new HttpRequestParameters();

   private Integer connectionTimeout;

   private Boolean keepAlive;

   private Integer socketBufferSize;

   private Integer soTimeout;

   private Integer soLinger;

   private Boolean soKeepAlive;

   private Boolean tcpNoDelay;

   private Integer minChunkSize;

   private int maxConnections;

   private long connectionTimeToLive;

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

   public HttpRequestParameters getDefaultRequestParameters()
   {
      return defaultRequestParameters;
   }

   public Integer getConnectionTimeout()
   {
      return connectionTimeout;
   }

   public void setConnectionTimeout(Integer connectionTimeout)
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

   public Integer getSocketBufferSize()
   {
      return socketBufferSize;
   }

   public void setSocketBufferSize(Integer socketBufferSize)
   {
      this.socketBufferSize = socketBufferSize;
   }

   public Integer getSoTimeout()
   {
      return soTimeout;
   }

   public void setSoTimeout(Integer soTimeout)
   {
      this.soTimeout = soTimeout;
   }

   public Integer getSoLinger()
   {
      return soLinger;
   }

   public void setSoLinger(Integer soLinger)
   {
      this.soLinger = soLinger;
   }

   public Boolean getSoKeepAlive()
   {
      return soKeepAlive;
   }

   public void setSoKeepAlive(Boolean soKeepAlive)
   {
      this.soKeepAlive = soKeepAlive;
   }

   public Boolean getTcpNoDelay()
   {
      return tcpNoDelay;
   }

   public void setTcpNoDelay(Boolean tcpNoDelay)
   {
      this.tcpNoDelay = tcpNoDelay;
   }

   public Integer getMinChunkSize()
   {
      return minChunkSize;
   }

   public void setMinChunkSize(Integer minChunkSize)
   {
      this.minChunkSize = minChunkSize;
   }

   public int getMaxConnections()
   {
      return maxConnections;
   }

   public void setMaxConnections(int maxConnections)
   {
      this.maxConnections = maxConnections;
   }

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

   @Override
   public String toString()
   {
      return "HttpClientConfig [defaultRequestParameters=" + defaultRequestParameters + ", connectionTimeout=" + connectionTimeout
            + ", keepAlive=" + keepAlive + ", socketBufferSize=" + socketBufferSize + ", soTimeout=" + soTimeout + ", soLinger="
            + soLinger + ", soKeepAlive=" + soKeepAlive + ", tcpNoDelay=" + tcpNoDelay + ", minChunkSize=" + minChunkSize
            + ", maxConnections=" + maxConnections + ", connectionTimeToLive=" + connectionTimeToLive + ", sslEnabled="
            + sslEnabled + ", sslProtocol=" + sslProtocol + ", keystore=" + keystore + ", truststore=" + truststore + ""
            + ", includeCypherFilters=" + includeCypherFilters + ", excludeCypherFilters=" + excludeCypherFilters
            + ", loadCaCerts=" + loadCaCerts + ", verifyHost=" + verifyHost + "]";
   }

}
