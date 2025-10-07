package com.cerner.fsi.oen.plugin.connection.http.server;

import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.http.server.HttpServer;
import com.cerner.fsi.oen.http.server.HttpServerFactory;
import com.cerner.fsi.oen.model.connection.BasePushBasedConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ThreadPolicy;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.plugin.connection.http.HttpProtocol;
import com.cerner.fsi.oen.plugin.connection.http.i18n.OenHttpConnI18n;

@TypeDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.display")
@TypeDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.connection.properties.httpserver.description")
@ConnectionAdapterProfile(connectType = ConnectType.INITIATING, threadPolicy = ThreadPolicy.EXTERNALLY_MANAGED_THREADS, endpointTypes = { SourceEndpoint.class }, protocolTypes = HttpProtocol.class, defaultProtocol = HttpProtocol.class, acknowledgable = true)
public class HttpServerConnectionAdapter extends BasePushBasedConnectionAdapter<HttpServerConnectionProperties> implements
      MultiConnectionConnectionAdapter<HttpServerConnectionProperties>, HttpServerConnectionAdapterDescriptor
{
   private volatile HttpServerFactory httpServerFactory;

   private volatile HttpServer httpServer;

   public HttpServerConnectionAdapter()
   {
   }

   public HttpServerConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected HttpServerConnectionProperties initConnectionProperties()
   {
      return new HttpServerConnectionProperties();
   }

   @Override
   protected HttpServerConnectionURIAssembler initConnectionURIAssembler()
   {
      return new HttpServerConnectionURIAssembler(this);
   }

   @Override
   protected void doInit() throws Exception
   {
      httpServerFactory = endpoint.getOenContext().getObject(HttpServerFactory.class,
            HttpServerFactory.OEN_HTTP_SERVER_FACTORY_NAME);
   }

   @Override
   protected void doActivate(HttpServerConnectionProperties activeConnectionProperties) throws Exception
   {
      httpServer = httpServerFactory.createHttpServer();

      String host = activeConnectionProperties.getHost();
      host = activeHost(host);
      activeConnectionProperties.setHost(host);

      int port = activeConnectionProperties.getPort();
      if (port <= 0)
      {
         port = DEFAULT_HTTP_PORT;
      }
      activeConnectionProperties.setPort(port);

      httpServer.setHost(host);
      httpServer.setPort(port);
      httpServer.setServletPath(activeConnectionProperties.getServletPath());
      httpServer.setSslEnabled(activeConnectionProperties.isSslEnabled());
      httpServer.setKeystore(activeConnectionProperties.getKeystore());
      httpServer.setKeyPassword(activeConnectionProperties.getKeyPassword());
      httpServer.setTruststore(activeConnectionProperties.getTruststore());
      httpServer.setTrustPassword(activeConnectionProperties.getTrustPassword());
      httpServer.setAuthenticateClient(activeConnectionProperties.isAuthenticateClient());
      httpServer.setTraceMethodAllowed(activeConnectionProperties.isTraceMethodAllowed());
      httpServer.setOptionsMethodAllowed(activeConnectionProperties.isOptionsMethodAllowed());

      httpServer.setServerName(endpoint.getName());

      httpServer.setConnectWork(connectWork);
      httpServer.start();
   }

   protected static String activeHost(String host)
   {
      host = host != null ? host.trim() : null;
      if (host == null || host.length() == 0 || host.equalsIgnoreCase("localhost"))
      {
         host = WILDCARD_ADDRESS;
      }
      return host;
   }

   @Override
   protected Connection<?> doPrepareConnection() throws Exception
   {
      HttpServer httpServer = this.httpServer;
      if (httpServer == null)
      {
         return null;
      }

      com.cerner.fsi.oen.http.server.HttpServerConnection modelHttpServerConnection = httpServer.accept();

      return new HttpServerConnection(modelHttpServerConnection, this);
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
      HttpServer httpServer = this.httpServer;
      if (httpServer != null)
      {
         httpServer.stop();
         this.httpServer = null;
      }
   }

   @Override
   public HttpServerConnectionProperties getConnectionProperties()
   {
      return super.getConnectionProperties();
   }

   @Override
   public String getHost()
   {
      return getDescriptor().getHost();
   }

   @Override
   public int getPort()
   {
      return getDescriptor().getPort();
   }

   @Override
   public String getServletPath()
   {
      return getDescriptor().getServletPath();
   }

   @Override
   public int getMaxConnections()
   {
      return getDescriptor().getMaxConnections();
   }

   @Override
   public int getNackHttpStatusCode()
   {
      return getDescriptor().getNackHttpStatusCode();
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
   public boolean isAuthenticateClient()
   {
      return getDescriptor().isAuthenticateClient();
   }

   @Override
   public boolean isPersistentEnabled()
   {
      return getDescriptor().isPersistentEnabled();
   }

   @Override
   public boolean isTraceMethodAllowed()
   {
      return getDescriptor().isTraceMethodAllowed();
   }

   @Override
   public boolean isOptionsMethodAllowed()
   {
      return getDescriptor().isOptionsMethodAllowed();
   }

   @Override
   protected HttpServerConnectionAdapterDescriptor getDescriptor()
   {
      return (HttpServerConnectionAdapterDescriptor) super.getDescriptor();
   }
}
