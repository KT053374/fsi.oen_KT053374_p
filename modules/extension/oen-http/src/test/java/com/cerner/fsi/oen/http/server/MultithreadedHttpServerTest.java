package com.cerner.fsi.oen.http.server;

import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;
import static com.cerner.fsi.oen.http.server.test.HttpServerTestUtils.sendMessage;
import static org.junit.Assert.assertEquals;

public abstract class MultithreadedHttpServerTest extends BaseHttpServerTest
{  
   protected static final int POOL_SIZE = 5;
   
   protected static final int REQUESTORS_COUNT = 25;
   
   protected static final int MESSAGES_PER_REQUESTOR_COUNT = 50;

   protected ExecutorService executorService = Executors.newFixedThreadPool(REQUESTORS_COUNT);

   @Test
   public void testConnectAndReceive_MultipleMessages() throws HttpServerException, IOException, InterruptedException, ExecutionException
   {
      httpServer.start();

      final URL url = new URL("http", httpServer.getHost(), httpServer.getPort(), "/");

      List<String> testMessages = new ArrayList<String>(REQUESTORS_COUNT * MESSAGES_PER_REQUESTOR_COUNT);
      List<Future<String>> responses = new ArrayList<Future<String>>(REQUESTORS_COUNT * MESSAGES_PER_REQUESTOR_COUNT);

      for (int i = 0; i < REQUESTORS_COUNT; i++)
      {
         for (int j = 0; j < MESSAGES_PER_REQUESTOR_COUNT; j++)
         {
            final String testMessage = createTestMessage(SIMPLE_TEST_MESSAGE);
            testMessages.add(testMessage);

            responses.add(executorService.submit(new Callable<String>()
            {
               @Override
               public String call()
               {
                  try
                  {
                     // Stagger the threads to add some simulated latency and avoid a 500 error
                     Thread.sleep((new Random()).nextInt(1000));
                     String response = sendMessage(url, testMessage);
                     Assert.assertEquals(testMessage, response);
                     return response;
                  }
                  catch (IOException | InterruptedException e)
                  {
                     e.printStackTrace();
                     Assert.fail(e.getMessage());
                  }
                  return null;
               }
            }));
         }
      }
      
      for (int i = 0; i < REQUESTORS_COUNT * MESSAGES_PER_REQUESTOR_COUNT; i++)
      {
         assertEquals(testMessages.get(i), responses.get(i).get());
      }

   }

}
