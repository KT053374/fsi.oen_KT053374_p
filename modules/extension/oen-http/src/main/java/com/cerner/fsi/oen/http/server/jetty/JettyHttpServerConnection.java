package com.cerner.fsi.oen.http.server.jetty;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

import com.cerner.fsi.oen.http.i18n.OenHttpI18n;
import com.cerner.fsi.oen.http.server.BaseHttpServerConnection;
import com.cerner.fsi.oen.http.server.HttpServer;
import com.cerner.fsi.oen.http.server.util.HttpUtils;

public class JettyHttpServerConnection extends BaseHttpServerConnection
{
   private final Socket connection;

   private volatile HttpServletParameters currentHttpServletParameters;

   public JettyHttpServerConnection(HttpServer httpServer, Socket connection)
   {
      super(httpServer, new HttpServerConnectionKey((InetSocketAddress) connection.getRemoteSocketAddress()));

      this.connection = connection;
   }

   public void service(HttpServletParameters httpServletParameters)
   {
      if (log.isTraceEnabled())
      {
         log.trace("JettyHttpServerConnection.service(HttpServletParameters)");
         log.trace("[httpServletParameters = " + HttpUtils.sanitize(httpServletParameters) + "]");
         log.trace("[currentHttpServletParameters = " + HttpUtils.sanitize(currentHttpServletParameters) + "]");
      }

      currentHttpServletParameters = httpServletParameters;

      work.run();
   }

   public synchronized void close() throws IOException
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenHttpI18n.get("oen.httpserver.connection.closing", serverName, connectionKey));
      }

      if (connection != null)
      {
         connection.close();
      }

      ((JettyHttpServer) server).remove(this);

      currentHttpServletParameters = null;

      if (log.isTraceEnabled())
      {
         log.trace(OenHttpI18n.get("oen.httpserver.connection.closed", serverName, connectionKey));
      }
   }

   public HttpServletParameters getHttpServletParameters()
   {
      if (log.isTraceEnabled())
      {
         log.trace("[currentHttpServletParameters = " + HttpUtils.sanitize(currentHttpServletParameters) + "]");
      }

      return currentHttpServletParameters;
   }
}
