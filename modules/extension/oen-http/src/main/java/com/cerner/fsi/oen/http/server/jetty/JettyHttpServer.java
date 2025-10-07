package com.cerner.fsi.oen.http.server.jetty;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.eclipse.jetty.io.NetworkTrafficListener;
import org.eclipse.jetty.security.ConstraintMapping;
import org.eclipse.jetty.security.ConstraintSecurityHandler;
import org.eclipse.jetty.server.NetworkTrafficServerConnector;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.util.security.Constraint;
import org.eclipse.jetty.util.ssl.SslContextFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.http.i18n.OenHttpI18n;
import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.BridgeServlet;
import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServerConnectionKey;
import com.cerner.fsi.oen.http.server.HttpServer;
import com.cerner.fsi.oen.http.server.HttpServerConnection;
import com.cerner.fsi.oen.http.server.HttpServerException;
import com.cerner.fsi.oen.http.util.VariablePathParser;
import com.cerner.fsi.oen.work.Work;

public class JettyHttpServer implements HttpServer
{
   protected static final Logger log = LoggerFactory.getLogger(HttpServer.class);

   protected volatile String serverName = DEFAULT_SERVER_NAME;

   private final Server jettyServer;

   protected String host = DEFAULT_HOST;

   protected int port = DEFAULT_PORT;

   protected String servletPath = DEFAULT_SERVLET_PATH;

   protected boolean sslEnabled;

   private String keystore;

   private String keyPassword;

   private String truststore;

   private String trustPassword;

   private boolean authenticateClient;

   private Work connectWork;

   protected final Map<HttpServerConnectionKey, HttpServerConnection> httpServerConnections = Collections.synchronizedMap(
           new LinkedHashMap<HttpServerConnectionKey, HttpServerConnection>());

   private final ThreadLocal<JettyHttpServerConnection> contextHttpServerConnection = new ThreadLocal<JettyHttpServerConnection>();

   private Pattern servletMappingPattern;

   private List<String> servletMappingParameters;

   private boolean traceMethodAllowed;

   private boolean optionsMethodAllowed;

   public JettyHttpServer(Server jettyServer)
   {
      this.jettyServer = jettyServer;
   }

   public void start() throws HttpServerException
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenHttpI18n.get("oen.httpserver.starting", serverName, this));
      }

      final ServletContextHandler servletHandler = new ServletContextHandler();
      jettyServer.setHandler(servletHandler);

      ConstraintSecurityHandler constraintSecurityHandler = new ConstraintSecurityHandler();

      if (!traceMethodAllowed)
      {
         Constraint traceConstraint = new Constraint();
         traceConstraint.setName("Disable TRACE");
         traceConstraint.setAuthenticate(true);

         ConstraintMapping traceConstraintMapping = new ConstraintMapping();
         traceConstraintMapping.setConstraint(traceConstraint);
         traceConstraintMapping.setMethod("TRACE");
         traceConstraintMapping.setPathSpec("/");

         constraintSecurityHandler.addConstraintMapping(traceConstraintMapping);
      }

      if (!optionsMethodAllowed)
      {
         Constraint optionConstraint = new Constraint();
         optionConstraint.setName("Disable OPTIONS");
         optionConstraint.setAuthenticate(true);

         ConstraintMapping optionConstraintMapping = new ConstraintMapping();
         optionConstraintMapping.setConstraint(optionConstraint);
         optionConstraintMapping.setMethod("OPTIONS");
         optionConstraintMapping.setPathSpec("/");

         constraintSecurityHandler.addConstraintMapping(optionConstraintMapping);
      }

      servletHandler.setSecurityHandler(constraintSecurityHandler);

      NetworkTrafficServerConnector connector;

      if (sslEnabled)
      {
         SslContextFactory sslContextFactory = new SslContextFactory();
         sslContextFactory.setKeyStorePath(keystore);
         sslContextFactory.setKeyStorePassword(keyPassword);
         sslContextFactory.setKeyManagerPassword(keyPassword);
         sslContextFactory.setTrustStorePath(truststore);
         sslContextFactory.setTrustStorePassword(trustPassword);
         sslContextFactory.setNeedClientAuth(authenticateClient);

         connector = new NetworkTrafficServerConnector(jettyServer, sslContextFactory);
      }
      else
      {
         connector = new NetworkTrafficServerConnector(jettyServer);
      }

      connector.setHost(host);
      connector.setPort(port);

      connector.addNetworkTrafficListener(new JettyNetworkTrafficListener());
      jettyServer.addConnector(connector);

      if (log.isDebugEnabled())
      {
         log.debug("[servletPath = " + servletPath + "]");
      }

      VariablePathParser variablePathParser = new VariablePathParser(servletPath);
      String servletMapping = variablePathParser.getWildcardMapping();
      servletMappingPattern = Pattern.compile(variablePathParser.getPathPattern());
      servletMappingParameters = variablePathParser.getPathParameters();

      if (log.isTraceEnabled())
      {
         log.trace("[servletMapping = " + servletMapping + "], [servletMappingPattern = " + servletMappingPattern
               + "], [servletMappingParameters = " + servletMappingParameters + "]");
      }

      servletHandler.addServlet(new ServletHolder(new BridgeServlet(this)), servletMapping);

      try
      {
         jettyServer.start();
      }
      catch (Exception e)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenHttpI18n.get("oen.httpserver.err.start", serverName), e);
         }

         throw new HttpServerException(e, this);
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenHttpI18n.get("oen.httpserver.started", serverName, this));
      }
   }

   public void stop() throws HttpServerException
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenHttpI18n.get("oen.httpserver.stopping", serverName, this));
      }

      contextHttpServerConnection.set(null);
      servletMappingPattern = null;
      servletMappingParameters = null;

      try
      {
         jettyServer.stop();
      }
      catch (Exception e)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenHttpI18n.get("oen.httpserver.err.stop", serverName), e);
         }

         throw new HttpServerException(e, this);
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenHttpI18n.get("oen.httpserver.stopped", serverName, this));
      }
   }

   public HttpServerConnection accept() throws InterruptedException
   {
      JettyHttpServerConnection httpServerConnection = this.contextHttpServerConnection.get();
      this.contextHttpServerConnection.set(null);

      if (httpServerConnection == null)
      {
         throw new IllegalStateException();
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenHttpI18n.get("oen.httpserver.new_connection", serverName, httpServerConnection.getConnectionKey()));
      }

      httpServerConnections.put(httpServerConnection.getConnectionKey(), httpServerConnection);

      if (log.isDebugEnabled())
      {
         log.debug(OenHttpI18n.get("oen.httpserver.accepted", serverName, httpServerConnection.getConnectionKey()));
      }

      return httpServerConnection;
   }

   public HttpServerConnection get(HttpServerConnectionKey key)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenHttpI18n.get("oen.httpserver.get_connection", serverName, key));
      }

      return httpServerConnections.get(key);
   }

   @Override
   public List<HttpServerConnectionKey> getAllConnections()
   {
      return new ArrayList<HttpServerConnectionKey>(httpServerConnections.keySet());
   }

   public void remove(HttpServerConnection httpServerConnection)
   {
      HttpServerConnectionKey httpServerConnectionKey = httpServerConnection.getConnectionKey();

      if (log.isTraceEnabled())
      {
         log.trace(OenHttpI18n.get("oen.httpserver.remove_connection", serverName, httpServerConnectionKey));
      }

      httpServerConnections.remove(httpServerConnectionKey);
   }

   public String getServerName()
   {
      return serverName;
   }

   public void setServerName(String serverName)
   {
      this.serverName = serverName;
   }

   public String getHost()
   {
      return host;
   }

   public void setHost(String host)
   {
      this.host = host;
   }

   public int getPort()
   {
      return port;
   }

   public void setPort(int port)
   {
      this.port = port;
   }

   public String getServletPath()
   {
      return servletPath;
   }

   public void setServletPath(String servletPath)
   {
      this.servletPath = servletPath;
   }

   public boolean isSslEnabled()
   {
      return sslEnabled;
   }

   public void setSslEnabled(boolean sslEnabled)
   {
      this.sslEnabled = sslEnabled;
   }

   public String getKeystore()
   {
      return keystore;
   }

   public void setKeystore(String keystore)
   {
      this.keystore = keystore;
   }

   public String getKeyPassword()
   {
      return keyPassword;
   }

   public void setKeyPassword(String keyPassword)
   {
      this.keyPassword = keyPassword;
   }

   public String getTruststore()
   {
      return truststore;
   }

   public void setTruststore(String truststore)
   {
      this.truststore = truststore;
   }

   public String getTrustPassword()
   {
      return trustPassword;
   }

   public void setTrustPassword(String trustPassword)
   {
      this.trustPassword = trustPassword;
   }

   public boolean isAuthenticateClient()
   {
      return authenticateClient;
   }

   public void setAuthenticateClient(boolean authenticateClient)
   {
      this.authenticateClient = authenticateClient;
   }

   public void setConnectWork(Work connectWork)
   {
      this.connectWork = connectWork;
   }

   public Pattern getServletMappingPattern()
   {
      return servletMappingPattern;
   }

   public List<String> getServletMappingParameters()
   {
      return servletMappingParameters;
   }

   public void setTraceMethodAllowed(boolean traceMethodAllowed)
   {
      this.traceMethodAllowed = traceMethodAllowed;
   }

   public boolean getTraceMethodAllowed()
   {
      return traceMethodAllowed;
   }

   public void setOptionsMethodAllowed(boolean optionsMethodAllowed)
   {
      this.optionsMethodAllowed = optionsMethodAllowed;
   }

   public boolean getOptionsMethodAllowed()
   {
      return optionsMethodAllowed;
   }

   public String toString()
   {
      return "JettyHttpServer[" + (host == null ? new InetSocketAddress(port) : new InetSocketAddress(host, port)) + "/"
            + servletPath + "]";
   }

   protected class JettyNetworkTrafficListener implements NetworkTrafficListener
   {
      @Override
      public void opened(Socket socket)
      {
         assert contextHttpServerConnection.get() == null : "No connection expected in thread context but found ["
               + contextHttpServerConnection.get() + "]";

         contextHttpServerConnection.set(new JettyHttpServerConnection(JettyHttpServer.this, socket));

         if (connectWork != null)
         {
            connectWork.run();
         }
      }

      @Override
      public void incoming(Socket socket, ByteBuffer bytes)
      {
      }

      @Override
      public void outgoing(Socket socket, ByteBuffer bytes)
      {
      }

      @Override
      public void closed(Socket socket)
      {
         if (socket.isClosed())
         {
            return;
         }

         HttpServerConnection serverConnection = get(new HttpServerConnectionKey(
               (InetSocketAddress) socket.getRemoteSocketAddress()));

         try
         {
            // Listener might observe close before open.
            if (serverConnection != null)
            {
               serverConnection.close();

               assert socket.isClosed() : "Socket expected to be closed.";
            }
         }
         catch (IOException e)
         {
            if (connectWork != null)
            {
               connectWork.handleException(e);
            }
         }
      }

   }

}
