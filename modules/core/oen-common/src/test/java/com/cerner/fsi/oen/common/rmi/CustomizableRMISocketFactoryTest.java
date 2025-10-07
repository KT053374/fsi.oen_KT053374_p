package com.cerner.fsi.oen.common.rmi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.BindException;
import java.net.ServerSocket;
import java.rmi.server.RMISocketFactory;
import java.util.Collection;
import java.util.LinkedList;

import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mockito;

import edu.emory.mathcs.backport.java.util.Arrays;

public class CustomizableRMISocketFactoryTest
{
   static final int TEST_PORT = 3000;

   CustomizableRMISocketFactory socketFactory;

   RMISocketFactory spiedSocketFactory;

   Collection<ServerSocket> cleanUpSockets = new LinkedList<ServerSocket>();

   @BeforeClass
   public static void resetRMISocketFactory() throws NoSuchFieldException, SecurityException, IllegalArgumentException,
         IllegalAccessException
   {
      // Reset the RMI Socket Factory to null for CustomizableRMISocketFactory.init() testing.
      Field factoryField = RMISocketFactory.class.getDeclaredField("factory");
      factoryField.setAccessible(true);
      factoryField.set(null, null);
   }

   @Before
   public void setUp() throws IOException
   {
      socketFactory = createCustomizableRMISocketFactory();
      spiedSocketFactory = Mockito.spy(RMISocketFactory.getDefaultSocketFactory());
      when(spiedSocketFactory.createServerSocket(Mockito.anyInt())).thenCallRealMethod();

      CustomizableRMISocketFactory.setSocketFactory(spiedSocketFactory);
   }

   protected CustomizableRMISocketFactory createCustomizableRMISocketFactory()
   {
      return new CustomizableRMISocketFactory();
   }

   @After
   public void tearDown()
   {
      for (ServerSocket serverSocket : cleanUpSockets)
      {
         try
         {
            serverSocket.close();
         }
         catch (IOException e)
         {
            e.printStackTrace();
         }
      }
   }

   @Test
   public void testEquals()
   {
      RMISocketFactory other = createCustomizableRMISocketFactory();

      // Does not equal any socket factory or any CustomizableRMISocketFactory child class.
      assertFalse(socketFactory.equals(mock(RMISocketFactory.class)));
      assertFalse(socketFactory.equals(new CustomizableRMISocketFactory()
      { // Anonymous child class
      }));

      // Equals is ...

      // reflexive-- x.equals(x)
      assertEquals(socketFactory, socketFactory);

      // symmetric-- x.equals(y) && y.equals(x)
      assertEquals(socketFactory, other);
      assertEquals(other, socketFactory);

      // transitive-- z.equals(y) && x.equals(z)
      RMISocketFactory another = createCustomizableRMISocketFactory();
      assertEquals(other, another);
      assertEquals(socketFactory, another);
   }

   @Test
   public void testInit()
   {
      socketFactory.init();

      assertTrue(socketFactory.isInit());
      assertTrue(socketFactory == RMISocketFactory.getSocketFactory());

      // No error attempting to re-init.
      socketFactory.init();
   }

   @Test
   public void testCreateServerSocket() throws IOException
   {
      ServerSocket testSocket1 = socketFactory.createServerSocket(TEST_PORT);
      cleanUpSockets.add(testSocket1);

      assertNotNull(testSocket1);
      assertEquals(0, testSocket1.getSoTimeout());
      assertTrue(testSocket1.getReuseAddress());

      ServerSocket testSocket2 = socketFactory.createServerSocket(TEST_PORT + 1);
      cleanUpSockets.add(testSocket2);

      assertNotNull(testSocket2);
      assertEquals(0, testSocket2.getSoTimeout());
      assertTrue(testSocket2.getReuseAddress());
   }

   @Test
   public void testCreateServerSocketWithSettings() throws IOException
   {
      socketFactory.setReuseAddress(false);
      socketFactory.setSoTimeout(100);

      ServerSocket testSocket1 = socketFactory.createServerSocket(TEST_PORT);
      cleanUpSockets.add(testSocket1);

      assertNotNull(testSocket1);
      assertEquals(100, testSocket1.getSoTimeout());
      assertFalse(testSocket1.getReuseAddress());

      socketFactory.setReuseAddress(true);
      socketFactory.setSoTimeout(200);

      ServerSocket testSocket2 = socketFactory.createServerSocket(TEST_PORT + 1);
      cleanUpSockets.add(testSocket2);

      assertNotNull(testSocket2);
      assertEquals(200, testSocket2.getSoTimeout());
      assertTrue(testSocket2.getReuseAddress());
   }

   @Test
   public void testCreateServerSocketOnSamePort() throws Exception
   {
      cleanUpSockets.add(new ServerSocket(TEST_PORT));

      socketFactory.setBaseTimeout(250);
      socketFactory.setTimeoutMultiplier(3);
      socketFactory.setBindMaxAttempts(3);

      long startPollingTime = System.currentTimeMillis();

      BindException expectedException = null;
      try
      {
         cleanUpSockets.add(socketFactory.createServerSocket(TEST_PORT));
      }
      catch (BindException e)
      {
         expectedException = e;
      }
      assertNotNull(expectedException);

      long stopPollingTime = System.currentTimeMillis();
      long pollingTime = stopPollingTime - startPollingTime;

      // With baseTimeout of 250, timeout multipler of 3, and bindMaxAttempts of 3 the amount of
      // thread sleep time should be 3250 milliseconds (and so the total poll time is slighty more).
      System.out.println("Polling time: " + pollingTime);
      assertTrue(pollingTime > 3250);
      assertTrue(pollingTime < 3500); // assuming all other execution time shouldn't exceed 250ms.

      verify(spiedSocketFactory, times(3)).createServerSocket(TEST_PORT);

      System.err.println("Expected exception:");
      expectedException.printStackTrace();
   }

   @Test
   public void testRetryCreateServerSocketAndInterrupt() throws Exception
   {
      cleanUpSockets.add(new ServerSocket(TEST_PORT));

      class ExpectedException
      {
         InterruptedException e;
      }
      final ExpectedException expectedException = new ExpectedException();

      Thread t = new Thread()
      {
         public void run()
         {
            try
            {
               socketFactory.createServerSocket(TEST_PORT);
            }
            catch (IOException e)
            {
               throw new RuntimeException(e);
            }
            catch (RuntimeException e)
            {
               if (e.getCause() instanceof InterruptedException)
               {
                  expectedException.e = (InterruptedException) e.getCause();
               }
            }
         }
      };

      t.start();

      // Yield to the newly-started thread and then interrupt it before (or while) it sleeps.
      Thread.yield();
      t.interrupt();

      t.join();

      // InterruptedException thrown on the first thread sleep.
      verify(spiedSocketFactory, times(1)).createServerSocket(TEST_PORT);
      assertNotNull(expectedException.e);

      System.err.println("Expected exception:");
      expectedException.e.printStackTrace();
   }
}
