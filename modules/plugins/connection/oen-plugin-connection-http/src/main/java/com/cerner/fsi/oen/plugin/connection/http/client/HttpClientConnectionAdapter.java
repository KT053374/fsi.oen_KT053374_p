package com.cerner.fsi.oen.plugin.connection.http.client;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.http.client.HttpClient;
import com.cerner.fsi.oen.http.client.HttpClientConfig;
import com.cerner.fsi.oen.http.client.HttpClientFactory;
import com.cerner.fsi.oen.http.client.HttpRequestParameters;
import com.cerner.fsi.oen.http.i18n.OenHttpI18n;
import com.cerner.fsi.oen.model.connection.ActivateConnectionAdapterException;
import com.cerner.fsi.oen.model.connection.BaseConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.http.HttpProtocol;
import com.cerner.fsi.oen.plugin.connection.http.i18n.OenHttpConnI18n;
import com.cerner.fsi.oen.stats.OenSeverityLevel;

@TypeDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.plugin.httpclient.display")
@TypeDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.plugin.httpclient.description")
@ConnectionAdapterProfile(connectType = ConnectType.INITIATING, endpointTypes = { DestinationEndpoint.class }, protocolTypes = HttpProtocol.class, defaultProtocol = HttpProtocol.class, acknowledgable = true)
public class HttpClientConnectionAdapter extends BaseConnectionAdapter<HttpClientConnectionProperties> implements
      MultiConnectionConnectionAdapter<HttpClientConnectionProperties>, HttpClientConnectionAdapterDescriptor
{
   private volatile HttpClientFactory httpClientFactory;

   private volatile HttpClient httpClient;

   private volatile URI requestUri;

   private volatile boolean wildcardHost;

   private volatile boolean wildcardPath;

   public HttpClientConnectionAdapter()
   {
   }

   public HttpClientConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected HttpClientConnectionProperties initConnectionProperties()
   {
      return new HttpClientConnectionProperties();
   }

   @Override
   protected HttpClientConnectionURIAssembler initConnectionURIAssembler()
   {
      return new HttpClientConnectionURIAssembler(this);
   }

   @Override
   protected void doInit() throws Exception
   {
      httpClientFactory = endpoint.getOenContext().getObject(HttpClientFactory.class,
            HttpClientFactory.OEN_HTTP_CLIENT_FACTORY_NAME);

      if (httpClientFactory == null)
      {
         throw new NullPointerException("httpClientFactory");
      }
   }

   @Override
   protected void doActivate(HttpClientConnectionProperties activeConnectionProperties) throws Exception
   {
      httpClient = httpClientFactory.createHttpClient();

      int connectionTimeout = activeConnectionProperties.getConnectionTimeout();
      if (connectionTimeout < 0)
      {
         connectionTimeout = 0;
      }

      final HttpClientConfig config = httpClient.getConfig();

      config.setConnectionTimeout(connectionTimeout);
      config.setKeepAlive(activeConnectionProperties.isKeepAlive());
      config.setSocketBufferSize(activeConnectionProperties.getSocketBufferSize());
      config.setSoTimeout(activeConnectionProperties.getSoTimeout());
      config.setSoLinger(activeConnectionProperties.getSoLinger());
      config.setSoKeepAlive(activeConnectionProperties.isSoKeepAlive());
      config.setTcpNoDelay(activeConnectionProperties.isTcpNoDelay());
      config.setMinChunkSize(activeConnectionProperties.getMinChunkSize());
      config.setConnectionTimeToLive(activeConnectionProperties.getConnectionTimeToLive());
      config.setMaxConnections(activeConnectionProperties.getMaxConnections());

      config.setSslEnabled(activeConnectionProperties.isSslEnabled());
      config.setSslProtocol(activeConnectionProperties.getSslProtocol());
      config.setKeystore(activeConnectionProperties.getKeystore());
      config.setKeyPassword(activeConnectionProperties.getKeyPassword());
      config.setTruststore(activeConnectionProperties.getTruststore());
      config.setTrustPassword(activeConnectionProperties.getTrustPassword());
      config.setIncludeCypherFilters(activeConnectionProperties.getIncludeCypherFilters());
      config.setExcludeCypherFilters(activeConnectionProperties.getExcludeCypherFilters());
      config.setVerifyHost(activeConnectionProperties.isVerifyHost());

      String userAgent = activeConnectionProperties.getUserAgent();
      if (userAgent == null)
      {
         userAgent = "OpenEngine/1.0 (" + endpoint.getName() + ")";
         activeConnectionProperties.setUserAgent(userAgent);
      }

      final HttpRequestParameters defaultRequestParameters = config.getDefaultRequestParameters();

      final String requestUriString = activeConnectionProperties.getRequestUri();
      if (requestUriString != null)
      {
         final URI inactiveRequestUri;
         try
         {
            inactiveRequestUri = new URI(requestUriString);
         }
         catch (URISyntaxException e)
         {
            ActivateConnectionAdapterException exception = new ActivateConnectionAdapterException(e, endpoint);
            exception.setSeverityLevel(OenSeverityLevel.SEVERITY_LEVEL_FATAL);
            throw exception;
         }

         String remoteHost = inactiveRequestUri.getHost();
         int remotePort = inactiveRequestUri.getPort();
         if (remoteHost != null)
         {
            remoteHost = activeHostName(remoteHost, activeConnectionProperties);
            if (remotePort <= 0)
            {
               remotePort = DEFAULT_HTTP_PORT;
            }
         }
         else
         {
            wildcardHost = true;
            remoteHost = "*";
            remotePort = 0;
         }

         String scheme = inactiveRequestUri.getScheme();
         if ("https".equalsIgnoreCase(scheme))
         {
            scheme = "https";
            activeConnectionProperties.setSslEnabled(true);
         }
         else if (!"http".equalsIgnoreCase(scheme))
         {
            throw new IllegalStateException(OenHttpI18n.get("oen.connection.httpclient.err.unknown_scheme", name, scheme));
         }
         else
         {
            scheme = "http";
         }

         boolean sslEnabled = activeConnectionProperties.isSslEnabled();
         if (sslEnabled)
         {
            scheme = "https";
         }

         String requestPath = inactiveRequestUri.getPath();
         if (requestPath == null)
         {
            wildcardPath = true;
            requestPath = "*";
         }

         try
         {
            requestUri = new URI(scheme, inactiveRequestUri.getUserInfo(), remoteHost, remotePort, requestPath,
                  inactiveRequestUri.getQuery(), inactiveRequestUri.getFragment());
         }
         catch (URISyntaxException e)
         {
            ActivateConnectionAdapterException exception = new ActivateConnectionAdapterException(e, endpoint);
            exception.setSeverityLevel(OenSeverityLevel.SEVERITY_LEVEL_FATAL);
            throw exception;
         }
         activeConnectionProperties.setRequestUri(requestUri.toString());
      }
      else
      {
         wildcardHost = wildcardPath = true;
         requestUri = null;
         activeConnectionProperties.setRequestUri(isSslEnabled() ? "https" : "http" + "*:0//*");
      }

      defaultRequestParameters.setRequestUri(requestUri);
      defaultRequestParameters.setUserAgent(userAgent);
      defaultRequestParameters.setStrictTransferEncoding(activeConnectionProperties.isStrictTransferEncoding());
      defaultRequestParameters.setUseExpectContinue(activeConnectionProperties.isUseExpectContinue());
      defaultRequestParameters.setWaitForContinueTimeout(activeConnectionProperties.getWaitForContinueTimeout());
      defaultRequestParameters.setChunked(activeConnectionProperties.getChunked());

      final HttpProtocol protocol = (HttpProtocol) endpoint.getActiveProtocol();
      defaultRequestParameters.setContentCharset(protocol.getCharset());

      httpClient.init();
   }

   protected static String activeHostName(String hostName, HttpClientConnectionProperties activeConnectionProperties) throws UnknownHostException
   {
      hostName = hostName != null ? hostName.trim() : null;
      if (hostName == null || hostName.length() == 0)
      {
         hostName = WILDCARD_ADDRESS;
      }
      if (activeConnectionProperties.isCanonicalizeHost())
      {
         return hostName != null ? InetAddress.getByName(hostName).getCanonicalHostName() : null;
      }
      else
      {
         return hostName;
      }
   }

   @Override
   protected HttpClientConnection doPrepareConnection() throws Exception
   {
      HttpClient httpClient = this.httpClient;
      if (httpClient == null)
      {
         return null;
      }

      return new HttpClientConnection(httpClient, wildcardHost, wildcardPath, requestUri, this);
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
      HttpClient httpClient = this.httpClient;
      if (httpClient != null)
      {
         httpClient.dispose();
      }
   }

   @Override
   public HttpClientConnectionProperties getConnectionProperties()
   {
      return super.getConnectionProperties();
   }

   @Override
   public String getRequestUri()
   {
      return getDescriptor().getRequestUri();
   }

   @Override
   public String getRequestMethod()
   {
      return getDescriptor().getRequestMethod();
   }

   @Override
   public int getConnectionTimeout()
   {
      return getDescriptor().getConnectionTimeout();
   }

   @Override
   public boolean isKeepAlive()
   {
      return getDescriptor().isKeepAlive();
   }

   @Override
   public int getSocketBufferSize()
   {
      return getDescriptor().getSocketBufferSize();
   }

   @Override
   public int getSoTimeout()
   {
      return getDescriptor().getSoTimeout();
   }

   @Override
   public int getSoLinger()
   {
      return getDescriptor().getSoLinger();
   }

   @Override
   public boolean isSoKeepAlive()
   {
      return getDescriptor().isSoKeepAlive();
   }

   @Override
   public boolean isTcpNoDelay()
   {
      return getDescriptor().isTcpNoDelay();
   }

   @Override
   public Integer getMinChunkSize()
   {
      return getDescriptor().getMinChunkSize();
   }

   @Override
   public long getConnectionTimeToLive()
   {
      return getDescriptor().getConnectionTimeToLive();
   }

   @Override
   public String getUserAgent()
   {
      return getDescriptor().getUserAgent();
   }

   @Override
   public boolean isStrictTransferEncoding()
   {
      return getDescriptor().isStrictTransferEncoding();
   }

   @Override
   public boolean isUseExpectContinue()
   {
      return getDescriptor().isUseExpectContinue();
   }

   @Override
   public long getWaitForContinueTimeout()
   {
      return getDescriptor().getWaitForContinueTimeout();
   }

   @Override
   public Boolean getChunked()
   {
      return getDescriptor().getChunked();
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
   public String getFormParameters()
   {
      return getDescriptor().getFormParameters();
   }

   @Override
   public boolean isCanonicalizeHost()
   {
      return getDescriptor().isCanonicalizeHost();
   }

   @Override
   protected HttpClientConnectionProperties getDescriptor()
   {
      return (HttpClientConnectionProperties) super.getDescriptor();
   }
}