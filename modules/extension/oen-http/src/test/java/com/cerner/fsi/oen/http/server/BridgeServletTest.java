/**
 * Created: Jun 23, 2015
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Jun 23, 2015	CS016412         Initial Creation
 * 
 */

package com.cerner.fsi.oen.http.server;

import java.io.IOException;
import java.util.Map;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.BridgeServlet;
import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServerConnectionKey;
import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServletParameters;
import com.cerner.fsi.oen.http.util.VariablePathParser;

/**
 * @author [System Integration]
 */
public class BridgeServletTest
{
   @Test
   public void testService_setParams() throws ServletException, IOException
   {
      VariablePathParser parser = new VariablePathParser("/fsi/:var1");

      HttpServer httpServer = Mockito.mock(HttpServer.class);
      Mockito.when(httpServer.getServletMappingPattern()).thenReturn(Pattern.compile(parser.getPathPattern()));
      Mockito.when(httpServer.getServletMappingParameters()).thenReturn(parser.getPathParameters());

      BaseHttpServerConnection connection = Mockito.mock(BaseHttpServerConnection.class);
      Mockito.when(httpServer.get(Mockito.any(HttpServerConnectionKey.class))).thenReturn(connection);

      HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
      Mockito.when(req.getRequestURI()).thenReturn("/fsi/Some%20Foreign%20System");

      BridgeServlet servlet = new BridgeServlet(httpServer);
      servlet.service(req, Mockito.mock(HttpServletResponse.class));

      @SuppressWarnings("rawtypes")
      ArgumentCaptor<Map> argumentCaptor = ArgumentCaptor.forClass(Map.class);
      Mockito.verify(req).setAttribute(Mockito.eq(HttpServletParameters.OEN_PARAMETER_MAP), argumentCaptor.capture());

      Assert.assertEquals(1, argumentCaptor.getValue().size());
      Assert.assertEquals("Some Foreign System", argumentCaptor.getValue().get("oen.var1"));
   }

   @Test
   public void testService_setParams_illegalURI() throws ServletException, IOException
   {
      VariablePathParser parser = new VariablePathParser("/fsi/:var1");

      HttpServer httpServer = Mockito.mock(HttpServer.class);
      Mockito.when(httpServer.getServletMappingPattern()).thenReturn(Pattern.compile(parser.getPathPattern()));
      Mockito.when(httpServer.getServletMappingParameters()).thenReturn(parser.getPathParameters());

      BaseHttpServerConnection connection = Mockito.mock(BaseHttpServerConnection.class);
      Mockito.when(httpServer.get(Mockito.any(HttpServerConnectionKey.class))).thenReturn(connection);

      HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
      Mockito.when(req.getRequestURI()).thenReturn("/fsi/Some Foreign System");

      BridgeServlet servlet = new BridgeServlet(httpServer);
      servlet.service(req, Mockito.mock(HttpServletResponse.class));

      @SuppressWarnings("rawtypes")
      ArgumentCaptor<Map> argumentCaptor = ArgumentCaptor.forClass(Map.class);
      Mockito.verify(req).setAttribute(Mockito.eq(HttpServletParameters.OEN_PARAMETER_MAP), argumentCaptor.capture());

      Assert.assertEquals(0, argumentCaptor.getValue().size());
   }

   @Test
   public void testService_setParams_req_and_resp() throws ServletException, IOException
   {
      VariablePathParser parser = new VariablePathParser("/fsi/:var1");

      HttpServer httpServer = Mockito.mock(HttpServer.class);
      Mockito.when(httpServer.getServletMappingPattern()).thenReturn(Pattern.compile(parser.getPathPattern()));
      Mockito.when(httpServer.getServletMappingParameters()).thenReturn(parser.getPathParameters());

      BaseHttpServerConnection connection = Mockito.mock(BaseHttpServerConnection.class);
      Mockito.when(httpServer.get(Mockito.any(HttpServerConnectionKey.class))).thenReturn(connection);

      HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
      Mockito.when(req.getRequestURI()).thenReturn("/fsi/Some%20Foreign%20System");

      BridgeServlet servlet = new BridgeServlet(httpServer);
      servlet.service(req, Mockito.mock(HttpServletResponse.class));

      @SuppressWarnings("rawtypes")
      ArgumentCaptor<Map> argumentCaptor = ArgumentCaptor.forClass(Map.class);
      Mockito.verify(req).setAttribute(Mockito.eq(HttpServletParameters.OEN_PARAMETER_MAP), argumentCaptor.capture());

      Assert.assertEquals(1, argumentCaptor.getValue().size());
      Assert.assertEquals("Some Foreign System", argumentCaptor.getValue().get("oen.var1"));
   }

   @Test(expected = NullPointerException.class)
   public void testService_setParams_null_request() throws ServletException, IOException
   {
      HttpServer httpServer = Mockito.mock(HttpServer.class);

      BridgeServlet servlet = new BridgeServlet(httpServer);
      servlet.service(null, Mockito.mock(HttpServletResponse.class));
   }

   @Test
   public void testService_setParams_null_response() throws ServletException, IOException
   {
      VariablePathParser parser = new VariablePathParser("/fsi/:var1");

      HttpServer httpServer = Mockito.mock(HttpServer.class);
      Mockito.when(httpServer.getServletMappingPattern()).thenReturn(Pattern.compile(parser.getPathPattern()));
      Mockito.when(httpServer.getServletMappingParameters()).thenReturn(parser.getPathParameters());

      BaseHttpServerConnection connection = Mockito.mock(BaseHttpServerConnection.class);
      Mockito.when(httpServer.get(Mockito.any(HttpServerConnectionKey.class))).thenReturn(connection);

      HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
      Mockito.when(req.getRequestURI()).thenReturn("/fsi/Some%20Foreign%20System");

      BridgeServlet servlet = new BridgeServlet(httpServer);
      servlet.service(req, null);

      @SuppressWarnings("rawtypes")
      ArgumentCaptor<Map> argumentCaptor = ArgumentCaptor.forClass(Map.class);
      Mockito.verify(req).setAttribute(Mockito.eq(HttpServletParameters.OEN_PARAMETER_MAP), argumentCaptor.capture());

      Assert.assertEquals(1, argumentCaptor.getValue().size());
      Assert.assertEquals("Some Foreign System", argumentCaptor.getValue().get("oen.var1"));
   }
}
