package com.cerner.fsi.oen.http.server.jetty;

import com.cerner.fsi.oen.http.client.HttpClientRequest.RequestMethod;
import com.cerner.fsi.oen.http.server.HttpServerFactory;
import com.cerner.fsi.oen.http.server.SimpleHttpServerTest;
import org.junit.Test;

import java.net.URL;

import static com.cerner.fsi.oen.http.server.test.HttpServerTestUtils.sendMessage;

public class JettySimpleHttpServerTest extends SimpleHttpServerTest
{
   @Override
   protected HttpServerFactory getHttpServerFactory()
   {
      return new JettyHttpServerFactory();
   }

   @Test
   public void jettyServerMethodTest_traceAllowed() throws Exception
   {
      httpServer.setTraceMethodAllowed(true);
      httpServer.start();

      URL url = new URL("http", httpServer.getHost(), httpServer.getPort(), "/");

      String testMessage = createTestMessage(SIMPLE_TEST_MESSAGE);

      sendMessage(url, testMessage, 200, false, true, RequestMethod.TRACE);
   }

   @Test
   public void jettyServerMethodTest_traceNotAllowed() throws Exception
   {
      httpServer.setTraceMethodAllowed(false);
      httpServer.start();

      URL url = new URL("http", httpServer.getHost(), httpServer.getPort(), "/");

      String testMessage = createTestMessage(SIMPLE_TEST_MESSAGE);

      sendMessage(url, testMessage, 403, false, true, RequestMethod.TRACE);
   }

   @Test
   public void jettyServerMethodTest_optionsAllowed() throws Exception
   {
      httpServer.setOptionsMethodAllowed(true);
      httpServer.start();

      URL url = new URL("http", httpServer.getHost(), httpServer.getPort(), "/");

      String testMessage = createTestMessage(SIMPLE_TEST_MESSAGE);

      sendMessage(url, testMessage, 200, false, true, RequestMethod.OPTIONS);
   }

   @Test
   public void jettyServerMethodTest_optionsNotAllowed() throws Exception
   {
      httpServer.setOptionsMethodAllowed(false);
      httpServer.start();

      URL url = new URL("http", httpServer.getHost(), httpServer.getPort(), "/");

      String testMessage = createTestMessage(SIMPLE_TEST_MESSAGE);

      sendMessage(url, testMessage, 403, false, true, RequestMethod.OPTIONS);
   }
}
