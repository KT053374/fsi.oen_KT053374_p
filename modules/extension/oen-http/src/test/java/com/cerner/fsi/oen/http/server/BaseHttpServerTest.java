package com.cerner.fsi.oen.http.server;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.junit.After;
import org.junit.Before;

import com.cerner.fsi.oen.work.Work;

public abstract class BaseHttpServerTest
{
   protected static final String SIMPLE_TEST_MESSAGE = "This is a test message.";

   protected static final int TEST_PORT = 8189;

   protected static int messageCount;

   protected HttpServer httpServer;

   protected final List<String> receivedMessages = new LinkedList<String>();

   protected Work processWork = new Work()
   {
      protected void doRun()
      {
      }
   };

   @Before
   public void setUp() throws HttpServerException
   {
      HttpServerFactory httpServerFactory = getHttpServerFactory();
      httpServer = httpServerFactory.createHttpServer();
      httpServer.setPort(TEST_PORT);

      httpServer.setConnectWork(new Work()
      {
         @Override
         protected void doRun()
         {
            try
            {
               final HttpServerConnection serverConnection = httpServer.accept();
               serverConnection.setReceiveWork(new Work()
               {
                  @Override
                  protected void doRun()
                  {
                     System.err.println("Receive work");

                     try
                     {
                        String receivedMessage = IOUtils.toString(serverConnection.getHttpServletInputStream());
                        receivedMessages.add(receivedMessage);

                        processWork.run();

                        String echoMessage = String.valueOf(receivedMessage);
                        serverConnection.getHttpServletOutputStream().write(echoMessage.getBytes());
                        serverConnection.getHttpServletOutputStream().flush();
                        serverConnection.getHttpServletOutputStream().close();
                     }
                     catch (IOException e)
                     {
                        throw new RuntimeException(e);
                     }
                  }
               });
            }
            catch (InterruptedException e)
            {
               throw new RuntimeException(e);
            }
         }
      });

      // httpServer.start() removed to allow tests to add more configurations to server before starting
   }

   @After
   public void tearDown() throws HttpServerException
   {
      System.err.println("Stopping");

      if (httpServer != null)
      {
         httpServer.stop();
      }
   }

   protected abstract HttpServerFactory getHttpServerFactory();

   protected static String createTestMessage(String baseMessage)
   {
      return baseMessage + "-" + messageCount++;
   }
}
