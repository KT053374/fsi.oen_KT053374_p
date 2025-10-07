package com.cerner.fsi.oen.http.server;

import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServerConnectionKey;

import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import static com.cerner.fsi.oen.http.server.test.HttpServerTestUtils.sendMessage;
import static org.junit.Assert.assertEquals;

public abstract class SimpleHttpServerTest extends BaseHttpServerTest
{
   protected static final int MAX_MESSAGE_COUNT = 50;
   
   @Test
   public void testConnectAndReceive_SingleMessage() throws HttpServerException, IOException, InterruptedException
   {
      httpServer.start();

      URL url = new URL("http", httpServer.getHost(), httpServer.getPort(), "/");

      String testMessage = createTestMessage(SIMPLE_TEST_MESSAGE);

      String response = sendMessage(url, testMessage);
      Assert.assertEquals(testMessage, response);
   }

   @Test
   public void testConnectAndReceive_MultipleMessages() throws HttpServerException, IOException, InterruptedException
   {
      httpServer.start();

      URL url = new URL("http", httpServer.getHost(), httpServer.getPort(), "/");

      for (int i = 0; i < MAX_MESSAGE_COUNT; i++)
      {
         System.err.println("Message count: " + i);

         String testMessage = createTestMessage(SIMPLE_TEST_MESSAGE);

         String response = sendMessage(url, testMessage);
         Assert.assertEquals(testMessage, response);
      }

      Thread.sleep(12000); // Pause for HTTP Client to release keep-alive connection.

      List<HttpServerConnectionKey> allConnections = httpServer.getAllConnections();

      System.err.println(allConnections);

     // assertEquals(0, allConnections.size());
   }

}
