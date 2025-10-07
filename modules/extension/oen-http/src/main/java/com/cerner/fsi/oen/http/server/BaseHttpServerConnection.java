package com.cerner.fsi.oen.http.server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.http.i18n.OenHttpI18n;
import com.cerner.fsi.oen.work.Work;

public abstract class BaseHttpServerConnection implements HttpServerConnection
{
   protected static final Logger log = LoggerFactory.getLogger(HttpServerConnection.class);

   protected final HttpServer server;

   protected final String serverName;

   protected final HttpServerConnectionKey connectionKey;

   protected Work work;

   public BaseHttpServerConnection(HttpServer server, HttpServerConnectionKey connectionKey)
   {
      this.server = server;
      this.serverName = server.getServerName();
      this.connectionKey = connectionKey;
   }

   public HttpServletInputStream getHttpServletInputStream()
   {
      return new HttpServletInputStream();
   }

   public HttpServletOutputStream getHttpServletOutputStream()
   {
      return new HttpServletOutputStream();
   }

   public HttpServerConnectionKey getConnectionKey()
   {
      return connectionKey;
   }

   public void setReceiveWork(Work work)
   {
      this.work = work;
   }

   public String toString()
   {
      return getConnectionKey().toString();
   }

   public class HttpServletInputStream extends InputStream
   {
      private InputStream in;

      private boolean endPayload;

      public int read() throws IOException
      {
         if (in == null)
         {
            HttpServletParameters httpServletParameters = getHttpServletParameters();

            if (httpServletParameters == null)
            {
               if (log.isTraceEnabled())
               {
                  log.trace("[httpServletParameters = null]");
               }

               return -1;
            }

            in = httpServletParameters.getRequest().getInputStream();

            endPayload = false;

            if (log.isTraceEnabled())
            {
               log.trace(OenHttpI18n.get("oen.httpserver.connection.servlet_input_stream.new_request_stream", serverName,
                     connectionKey, in));
            }
         }

         int b = in.read();

         if (b == -1)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenHttpI18n.get("oen.httpserver.connection.servlet_input_stream.closing_request_stream", serverName,
                     connectionKey, in));
            }

            endPayload = true;
            in.close();
            in = null;
         }

         return b;
      }

      public boolean isEndPayload()
      {
         return endPayload;
      }
   }

   public class HttpServletOutputStream extends OutputStream
   {
      private OutputStream out;

      public void write(int b) throws IOException
      {
         if (out == null)
         {

            out = getOut();
            
            if (log.isTraceEnabled())
            {
               log.trace(OenHttpI18n.get("oen.httpserver.connection.servlet_output_stream.new_request_stream", serverName,
                     connectionKey, out));
            }
         }

         out.write(b);
      }

      public void flush() throws IOException
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenHttpI18n.get("oen.httpserver.connection.servlet_output_stream.closing_request_stream", serverName,
                  connectionKey, out));
         }
         
         if (out == null)
         {
            out = getOut();
         }

         if (out != null)
         {
            out.flush();
            out.close();
            out = null;
         }
      }
      
      private OutputStream getOut() throws IOException
      {
         HttpServletParameters httpServletParameters = getHttpServletParameters();

         if (httpServletParameters == null)
         {
            throw new IOException();
         }

         return httpServletParameters.getResponse().getOutputStream();
      }
   }

   public static class HttpServerConnectionKey
   {
      private String remoteAddress;

      private int remotePort;

      public HttpServerConnectionKey(HttpServletRequest request)
      {
         this.remoteAddress = request.getRemoteAddr();
         this.remotePort = request.getRemotePort();
      }

      public HttpServerConnectionKey(InetSocketAddress socketAddr)
      {
         this.remoteAddress = socketAddr.getAddress().getHostAddress();
         this.remotePort = socketAddr.getPort();
      }

      public boolean equals(Object obj)
      {
         if (this == obj)
         {
            return true;
         }

         if (obj instanceof HttpServerConnectionKey)
         {
            HttpServerConnectionKey that = (HttpServerConnectionKey) obj;

            if (this.remoteAddress.equals(that.remoteAddress) && this.remotePort == that.remotePort)
            {
               return true;
            }
         }

         return false;
      }

      public int hashCode()
      {
         return 17 + remoteAddress.hashCode() + remotePort;
      }

      public String toString()
      {
         return remoteAddress + ":" + remotePort;
      }
   }

   public static class HttpServletParameters
   {
      /**
       * Consumers of the parameter map should validate parameters before consuming the parameters.
       * These parameters are directly mapped from the request URI and no validation is performed
       * while mapping the parameters.
       */
      public static final String OEN_PARAMETER_MAP = "oen-params";

      private HttpServletRequest request;

      private HttpServletResponse response;

      public HttpServletParameters(HttpServletRequest request, HttpServletResponse response)
      {
         this.request = request;
         this.response = response;
      }

      public HttpServletRequest getRequest()
      {
         return request;
      }

      public HttpServletResponse getResponse()
      {
         return response;
      }

      public String toString()
      {
         return request != null ? request.toString() : null;
      }
   }

   public static class BridgeServlet extends HttpServlet
   {
      private static final long serialVersionUID = 1376510959707954835L;

      private static final Logger log = LoggerFactory.getLogger(BridgeServlet.class);

      private HttpServer httpServer;

      public BridgeServlet(HttpServer httpServer)
      {
         this.httpServer = httpServer;
      }

      protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
      {
         if (log.isTraceEnabled())
         {
            log.trace("BridgeServlet.service(HttpServletRequest, HttpServletResponse)");
         }

         setParameters(req);

         BaseHttpServerConnection httpServerConnection = (BaseHttpServerConnection) httpServer.get(new HttpServerConnectionKey(req));
         httpServerConnection.service(new HttpServletParameters(req, resp));
      }

      /**
       * URI Parameters are not validated while mapping the parameters. Documentation regarding the
       * oen parameters are in {@link HttpServletParameters#OEN_PARAMETER_MAP}.
       * 
       * @param req
       */
      private void setParameters(HttpServletRequest req)
      {
         Map<String, String> oenParameterMap = new HashMap<String, String>();

         String requestUri = req.getRequestURI();
         try
         { // Decode the URI before mapping the parameters to ensure the individual parameters do
           // not contain the encoded form
            requestUri = URI.create(requestUri).getPath();
            if (log.isTraceEnabled())
            {
               log.trace("[requestUri = " + requestUri + "]");
            }

            Pattern servletMappingPattern = httpServer.getServletMappingPattern();
            List<String> servletMappingParameters = httpServer.getServletMappingParameters();
            Matcher servletMappingPatternMatcher = servletMappingPattern.matcher(requestUri);

            if (servletMappingPatternMatcher.matches())
            {
               for (int i = 0; i < servletMappingPatternMatcher.groupCount(); i++)
               {
                  String parameterName = servletMappingParameters.get(i);
                  String parameterValue = servletMappingPatternMatcher.group(i + 1);
                  oenParameterMap.put("oen." + parameterName, parameterValue);
               }
            }
         }
         catch (IllegalArgumentException ex)
         { // This should not happen, although, if it does URI will be treated as if there were no
           // matching parameters within it.
            log.error(OenHttpI18n.get("oen.httpserver.bridgeservlet.invalid.uri", ex, ex.getCause().getLocalizedMessage()), ex);
         }
         finally
         {
            if (log.isTraceEnabled())
            {
               log.trace("[oenParameterMap = " + oenParameterMap + "]");
            }
            req.setAttribute(HttpServletParameters.OEN_PARAMETER_MAP, oenParameterMap);
         }
      }
   }
}
