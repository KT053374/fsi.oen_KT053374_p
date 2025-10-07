package com.cerner.fsi.oen.common.rmi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.net.BindException;
import java.net.ServerSocket;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.cerner.fsi.oen.common.net.scan.OenPortScanner;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner.ScanProtocol;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner.ScanStatus;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner.ScanStrategy;
import com.cerner.fsi.oen.common.net.scan.OenPortScannerImpl;

public class ScanningRMISocketFactoryTest extends CustomizableRMISocketFactoryTest
{
   // Range of 6
   static final int TEST_PORT_RANGE_LOW = 3000;
   static final int TEST_PORT_RANGE_HIGH = 3005;

   // Start in middle of range
   static final int TEST_PORT_START_PORT = 3002;

   // Max attempts less than range
   static final int TEST_SCAN_MAX_ATTEMPTS = 5;

   ScanningRMISocketFactory socketFactory;

   OenPortScanner mockOenPortScanner;

   int scanAttempt;

   @Before
   public void setUp() throws IOException
   {
      super.setUp();

      mockOenPortScanner = Mockito.mock(OenPortScannerImpl.class);

      socketFactory = (ScanningRMISocketFactory) super.socketFactory;
      socketFactory.setOenPortScanner(mockOenPortScanner);

      socketFactory.setScanPortRangeLow(TEST_PORT_RANGE_LOW);
      socketFactory.setScanPortRangeHigh(TEST_PORT_RANGE_HIGH);
      socketFactory.setScanStartPort(TEST_PORT_START_PORT);
      socketFactory.setScanMaxAttempts(TEST_SCAN_MAX_ATTEMPTS);

      scanAttempt = 0;
   }

   @Override
   protected CustomizableRMISocketFactory createCustomizableRMISocketFactory()
   {
      return new ScanningRMISocketFactory();
   }

   @Test
   public void testCreateServerSocketUsingScanNoAvailablePortsInRange() throws Exception
   {
      socketFactory.setBaseTimeout(250);
      socketFactory.setTimeoutMultiplier(3);
      socketFactory.setBindMaxAttempts(3);

      Mockito.when(
            mockOenPortScanner.scan(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt(),
                  Mockito.eq(ScanStrategy.LOW_TO_HIGH))).then( //
            // all scan attempts return LISTENING on the entire range (none available)
            answerWithNoPortAvailable());

      long startPollingTime = System.currentTimeMillis();

      BindException expectedException = null;
      try
      {
         cleanUpSockets.add(socketFactory.createServerSocket(-1));
      }
      catch (BindException e)
      {
         expectedException = e;
      }
      assertNotNull(expectedException);

      long stopPollingTime = System.currentTimeMillis();
      long pollingTime = stopPollingTime - startPollingTime;

      // With baseTimeout of 250, timeout multipler of 3, bindMaxAttempts of 3, and scanMaxAttempts
      // of 5, the amount of thread sleep time should be 10000 milliseconds (and so the total poll
      // time is slightly more).
      System.out.println("Polling time: " + pollingTime);
      assertTrue(pollingTime > 10000);
      assertTrue(pollingTime < 10100); // assuming all other execution time shouldn't exceed 100ms.

      verify(spiedSocketFactory, times(0)).createServerSocket(Mockito.anyInt());

      System.err.println("Expected exception:");
      expectedException.printStackTrace();
   }

   @Test
   public void testCreateServerSocketUsingScanSucceeds() throws Exception
   {
      Mockito.when(
            mockOenPortScanner.scan(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt(),
                  Mockito.eq(ScanStrategy.LOW_TO_HIGH))).thenReturn( //
            // start port is available on first attempt
            createMockScanResults(TEST_PORT_START_PORT));

      ServerSocket testSocket = socketFactory.createServerSocket(-1);
      cleanUpSockets.add(testSocket);

      assertEquals(TEST_PORT_START_PORT, testSocket.getLocalPort());

      verify(spiedSocketFactory, times(1)).createServerSocket(Mockito.anyInt());
   }

   @Test
   public void testCreateServerSocketUsingScanFailsOnAvailablePort() throws Exception
   {
      Mockito.when(
            mockOenPortScanner.scan(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt(),
                  Mockito.eq(ScanStrategy.LOW_TO_HIGH)))
      // all scan attempts return AVAILABLE on the current start port
            .then(answerWithCurrentStartPortAlwaysAvailable());

      // Attempt to bind available port always fails.
      Mockito.when(spiedSocketFactory.createServerSocket(Mockito.anyInt())).thenThrow(new BindException());

      BindException expectedException = null;
      try
      {
         cleanUpSockets.add(socketFactory.createServerSocket(-1));
      }
      catch (BindException e)
      {
         expectedException = e;
      }
      assertNotNull(expectedException);

      verify(spiedSocketFactory, times(TEST_SCAN_MAX_ATTEMPTS)).createServerSocket(Mockito.anyInt());
      verify(mockOenPortScanner, times(TEST_SCAN_MAX_ATTEMPTS)).scan(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(),
            Mockito.anyInt(), Mockito.anyInt(), Mockito.eq(ScanStrategy.LOW_TO_HIGH));

      System.err.println("Expected exception:");
      expectedException.printStackTrace();
   }

   @Test
   public void testCreateServerSocketUsingScanSucceedsAfterFailingMultipleTimes() throws Exception
   {
      Mockito.when(
            mockOenPortScanner.scan(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt(),
                  Mockito.eq(ScanStrategy.LOW_TO_HIGH)))
            // first scan attempt returns LISTENING on the entire range (none available)
            .then(answerWithNoPortAvailable())
            // second scan attempt return AVAILABLE on second port in the range
            .then(answerWithPortAvailable(1))
            // but a BindException will be thrown and now nothing is available again
            .then(answerWithNoPortAvailable())
            .then(answerWithNoPortAvailable())
            // until on the last attempt, the third port in the range is available.
            .then(answerWithPortAvailable(2));

      // Attempt to bind available port fails first time, succeeds next.
      Mockito.when(spiedSocketFactory.createServerSocket(Mockito.anyInt())) //
            // error ...
            .thenThrow(new BindException())
            // ... followed by success
            .thenCallRealMethod();

      ServerSocket testSocket = socketFactory.createServerSocket(-1);
      cleanUpSockets.add(testSocket);

      // On last attempt the third port was available and bound successfully.
      assertEquals(3002, testSocket.getLocalPort());

      verify(spiedSocketFactory, times(2)).createServerSocket(Mockito.anyInt());
      verify(mockOenPortScanner, times(TEST_SCAN_MAX_ATTEMPTS)).scan(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt(),
            Mockito.anyInt(), Mockito.anyInt(), Mockito.eq(ScanStrategy.LOW_TO_HIGH));
   }

   private OenPortScanner.ScanInfo[] createMockScanResults(int availablePort)
   {
      return createMockScanResults(createPorts(), availablePort);
   }

   private OenPortScanner.ScanInfo[] createMockScanResults(int[] ports, int availablePort)
   {
      OenPortScanner.ScanInfo[] scanInfos = new OenPortScanner.ScanInfo[ports.length];
      for (int i = 0; i < scanInfos.length; i++)
      {
         scanInfos[i] = createScanInfo(ports[i], ports[i] == availablePort ? ScanStatus.AVAILABLE : ScanStatus.LISTENING);
      }

      return scanInfos;
   }

   private static OenPortScanner.ScanInfo createScanInfo(int port, ScanStatus status)
   {
      return new OenPortScanner.ScanInfo(ScanProtocol.TCP, port, status);
   }

   private static int[] createPorts()
   {
      return createPorts(TEST_PORT_RANGE_LOW, TEST_PORT_RANGE_HIGH);
   }

   private static int[] createPorts(int portLow, int portHigh)
   {
      int[] ports = new int[portHigh - portLow + 1];

      for (int i = 0; i < ports.length; i++)
      {
         int port = portLow + i;
         ports[i] = port;
      }

      return ports;
   }

   private static int wrapPort(int port, int portLow, int portHigh)
   {
      return port > portHigh ? portLow + port - portHigh - 1 : port; // wrap around after > portHigh
   }

   private Answer<OenPortScanner.ScanInfo[]> answerWithNoPortAvailable()
   {
      return answerWithPortAvailable(-1);
   }

   private Answer<OenPortScanner.ScanInfo[]> answerWithCurrentStartPortAlwaysAvailable()
   {
      return answerWithPortAvailable(0);
   }

   private Answer<OenPortScanner.ScanInfo[]> answerWithPortAvailable(final int availablePortOffset)
   {
      return answerWithPorts(TEST_PORT_START_PORT, TEST_PORT_RANGE_LOW, TEST_PORT_RANGE_HIGH, availablePortOffset);
   }

   private Answer<OenPortScanner.ScanInfo[]> answerWithPorts(final int startPort, final int portLow, final int portHigh,
         final int availablePortOffset)
   {
      return new Answer<OenPortScanner.ScanInfo[]>()
      {
         @Override
         public OenPortScanner.ScanInfo[] answer(InvocationOnMock invocation) throws Throwable
         {
            int port = wrapPort(startPort + scanAttempt, portLow, portHigh);
            int availablePort = availablePortOffset >= 0 ? wrapPort(port + availablePortOffset, portLow, portHigh) : -1;

            scanAttempt++;

            return createMockScanResults(availablePort);
         }
      };
   }
}