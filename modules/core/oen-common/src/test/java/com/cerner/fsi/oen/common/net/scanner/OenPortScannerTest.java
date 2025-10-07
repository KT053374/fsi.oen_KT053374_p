package com.cerner.fsi.oen.common.net.scanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;

import javax.net.SocketFactory;

import org.junit.Assert;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.cerner.fsi.oen.common.net.scan.OenPortScanner;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner.ScanProtocol;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner.ScanStatus;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner.ScanStrategy;
import com.cerner.fsi.oen.common.net.scan.OenPortScannerImpl;
import com.cerner.fsi.oen.common.net.scan.PortBlacklist;

public class OenPortScannerTest
{
   Socket mockSocket;
   SocketFactory mockSocketFactory;
   OenPortScannerImpl scanner;
   OenPortScannerImpl scannerSpy;
   String hostName;

   @Before
   public void setup() throws IOException
   {
      mockSocket = Mockito.mock(Socket.class);
      mockSocketFactory = Mockito.mock(SocketFactory.class);
      Mockito.when(mockSocketFactory.createSocket()).thenReturn(mockSocket);
      scanner = new OenPortScannerImpl();
      scannerSpy = Mockito.spy(scanner);
      scannerSpy.setSocketFactory(mockSocketFactory);
      hostName = InetAddress.getLocalHost().getCanonicalHostName();

      PortBlacklist blacklist = new PortBlacklist()
      {
         @Override
         public int[] getPortBlacklist()
         {
            return new int[0];
         }
      };
      scannerSpy.setPortBlacklist(blacklist);
      scanner.setPortBlacklist(blacklist);

      System.out.println();
      System.out.println();
      System.out.println("------------------");
      System.out.println();
   }

   @Test
   public void testGettersAndSetters()
   {
      scanner.setMinConfirmAvailableAttempts(1);
      Assert.assertEquals(1, scanner.getMinConfirmAvailableAttempts());
      scanner.setMaxActiveScans(3);
      Assert.assertEquals(3, scanner.getMaxActiveScans());
      scanner.setMaxScanAttempts(3);
      Assert.assertEquals(3, scanner.getMaxScanAttempts());
      scanner.setBaseTimeout(3);
      Assert.assertEquals(3, scanner.getBaseTimeout());
      scanner.setTimeoutMultiplier(3);
      Assert.assertEquals(3, scanner.getTimeoutMultiplier());
      scanner.setRescanDelay(3);
      Assert.assertEquals(3, scanner.getRescanDelay());

      PortBlacklist blacklist = new PortBlacklist()
      {
         @Override
         public int[] getPortBlacklist()
         {
            return new int[0];
         }
      };
      scanner.setPortBlacklist(blacklist);
      Assert.assertEquals(blacklist, scanner.getPortBlacklist());
   }

   @Test
   public void testDefaultAllowEphemeralPortScan()
   {
      Assert.assertFalse(scanner.isAllowEphemeralPortScan());
   }

   @Test
   public void testDefaultPortRangeMin()
   {
      Assert.assertEquals(1024, scanner.getPortRangeMin());
   }

   @Test
   public void testSetPortRangeMinTooLow()
   {
      try
      {
         scanner.setPortRangeMin(0);
      }
      catch (IllegalArgumentException e)
      {
         Assert.assertEquals("The registered port range minimum must be greater than 0.", e.getMessage());
      }
   }

   @Test
   public void testDefaultPortRangeMax()
   {
      Assert.assertEquals(8999, scanner.getPortRangeMax());
   }

   @Test
   public void testSetPortRangeMaxTooHigh()
   {
      try
      {
         scanner.setPortRangeMax(7654321);
      }
      catch (IllegalArgumentException e)
      {
         Assert.assertEquals("The registered port range maximum must be less than 65,535.", e.getMessage());
      }
   }

   @Test
   public void testScanTcpNullHostname()
   {
      try
      {
         scanner.scan(null, 5000, 7000, 5001, 3, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         Assert.assertEquals("Hostname cannot be null.", e.getMessage());
      }
   }

   @Test
   public void testscanHigherMinimumThanMaximum()
   {
      try
      {
         scanner.scan(hostName, 8000, 7000, 5001, 3, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         Assert.assertEquals("The port range low [8,000] cannot be greater than the port range high [7,000].", e.getMessage());
      }
   }

   @Test
   public void testscanStartPortTooLow()
   {
      try
      {
         scanner.scan(hostName, 5000, 7000, 4000, 3, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         Assert.assertEquals("The starting port must be between 5,000 and 7,000.", e.getMessage());
      }
   }

   @Test
   public void testscanStartPortTooHigh()
   {
      try
      {
         scanner.scan(hostName, 5000, 7000, 8000, 3, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         Assert.assertEquals("The starting port must be between 5,000 and 7,000.", e.getMessage());
      }
   }

   @Test
   public void testscanRangeMinimumTooLow()
   {
      try
      {
         scanner.scan(hostName, 5000, 7000, 6000, 3, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         Assert.assertEquals("The port range low [5000] must be greater than or equal to the port range minimum [1,024].",
               e.getMessage());
      }
   }

   @Test
   public void testscanRangeMinimumTooHighWithoutEphemeralScan()
   {
      try
      {
         scanner.scan(hostName, 50000, 60000, 50001, 3, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         Assert.assertEquals("When ephemeral port scanning is disabled, the port range low [50,000] must be less than 9,000",
               e.getMessage());
      }
   }

   @Test
   public void testscanRangeMaximumTooHigh()
   {
      try
      {
         scanner.scan(hostName, 5000, 70000, 6000, 3, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         Assert.assertEquals(
               "The port range high [70,000] must be less than or equal to the port range maximum [8,999] unless scanning for ephemeral ports.",
               e.getMessage());
      }
   }

   @Test
   public void testscanRangeMaximumTooHighWithoutEphemeralScan()
   {
      scanner.setAllowEphemeralPortScan(true);

      try
      {
         scanner.scan(hostName, 30000, 70000, 50001, 3, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         Assert.assertEquals("When ephemeral port scanning is enabled, the port range high [70,000] must be less than 65,535.",
               e.getMessage());
      }
   }

   @Test
   public void testscanNoBlacklistNoConsumedPorts_OnePortOption()
   {
      ConnectException mockException = Mockito.mock(ConnectException.class);

      OenPortScanner.ScanInfo[] ports = null;

      try
      {
         Mockito.doThrow(mockException).when(mockSocket).connect(Mockito.any(InetSocketAddress.class), Mockito.anyInt());
      }
      catch (IOException e1)
      {
         fail(e1.getMessage());
      }

      try
      {
         ports = scannerSpy.scan(hostName, 4370, 4370, 4370, 1, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         Assert.fail(e.getMessage());
      }

      Assert.assertEquals(1, ports.length);
      Assert.assertEquals(4370, ports[0].getPort());
      Assert.assertEquals(ScanProtocol.TCP, ports[0].getProtocol());
      Assert.assertEquals(ScanStatus.AVAILABLE, ports[0].getStatus());
   }

   @Test
   public void testscanNoBlacklistNoConsumedPorts_MaxAvailable0() throws UnknownHostException
   {
      ConnectException mockException = Mockito.mock(ConnectException.class);

      OenPortScanner.ScanInfo[] ports = null;

      try
      {
         Mockito.doThrow(mockException).when(mockSocket).connect(Mockito.any(InetSocketAddress.class), Mockito.anyInt());
      }
      catch (IOException e1)
      {
         fail(e1.getMessage());
      }

      ports = scannerSpy.scan(hostName, 4360, 4375, 4370, 0, ScanStrategy.LOW_TO_HIGH);

      Assert.assertEquals(16, ports.length);
      Assert.assertEquals(4360, ports[0].getPort());
      Assert.assertEquals(ScanProtocol.TCP, ports[0].getProtocol());
      Assert.assertEquals(ScanStatus.AVAILABLE, ports[0].getStatus());
   }

   @Test
   public void testscanOneBlacklistedPort()
   {
      scannerSpy.setPortBlacklist(new PortBlacklist()
      {
         @Override
         public int[] getPortBlacklist()
         {
            int[] blacklist = new int[1];
            blacklist[0] = 4370;
            return blacklist;
         }
      });

      OenPortScanner.ScanInfo[] ports = null;

      try
      {
         ports = scannerSpy.scan(hostName, 4370, 4370, 4370, 3, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         Assert.fail(e.getMessage());
      }

      Assert.assertEquals(1, ports.length);
      Assert.assertEquals(4370, ports[0].getPort());
      Assert.assertEquals(ScanProtocol.TCP, ports[0].getProtocol());
      Assert.assertEquals(ScanStatus.BLACKLISTED, ports[0].getStatus());
   }

   @Test
   public void testscanOneBlacklistedPort_OneAvailablePort()
   {
      ConnectException mockException = Mockito.mock(ConnectException.class);
      scannerSpy.setPortBlacklist(new PortBlacklist()
      {
         @Override
         public int[] getPortBlacklist()
         {
            int[] blacklist = new int[1];
            blacklist[0] = 4370;
            return blacklist;
         }
      });

      try
      {
         Mockito.doThrow(mockException).when(mockSocket).connect(Mockito.any(InetSocketAddress.class), Mockito.anyInt());
      }
      catch (IOException e1)
      {
         fail(e1.getMessage());
      }

      OenPortScanner.ScanInfo[] ports = null;

      try
      {
         ports = scannerSpy.scan(hostName, 4370, 4371, 4370, 2, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         System.out.println("Exception caught: " + e.getMessage());
         Assert.fail(e.getMessage());
      }

      Assert.assertEquals(2, ports.length);
      Assert.assertEquals(4370, ports[0].getPort());
      Assert.assertEquals(ScanProtocol.TCP, ports[0].getProtocol());
      Assert.assertEquals(ScanStatus.BLACKLISTED, ports[0].getStatus());

      Assert.assertEquals(4371, ports[1].getPort());
      Assert.assertEquals(ScanProtocol.TCP, ports[1].getProtocol());
      Assert.assertEquals(ScanStatus.AVAILABLE, ports[1].getStatus());
   }

   @Test
   public void testscanNoBlacklistOneConsumedPorts_ThreePortOptionL2H()
   {
      ConnectException mockException = Mockito.mock(ConnectException.class);
      InetSocketAddress address = new InetSocketAddress(hostName, 4370);
      try
      {
         Mockito.doThrow(mockException).when(mockSocket).connect(Mockito.any(InetSocketAddress.class), Mockito.anyInt());
         Mockito.doNothing().when(mockSocket).connect(address, 2000);
      }
      catch (IOException e1)
      {
         System.out.println(e1.getMessage());
      }

      OenPortScanner.ScanInfo[] ports = null;

      try
      {
         ports = scannerSpy.scan(hostName, 4370, 4373, 4371, 4, ScanStrategy.LOW_TO_HIGH);
      }
      catch (Exception e)
      {
         Assert.fail(e.getMessage());
      }

      Assert.assertEquals(4, ports.length);

      for (int i = 0; i < ports.length; i++)
      {
         Assert.assertEquals(ScanProtocol.TCP, ports[i].getProtocol());
         if (ports[i].getPort() == 4370)
         {
            Assert.assertEquals(ScanStatus.LISTENING, ports[i].getStatus());
         }
         else
         {
            Assert.assertEquals(ScanStatus.AVAILABLE, ports[i].getStatus());
         }
      }
   }

   @Test
   public void testscanNoBlacklistNoConsumedPorts_ThreePortOptionH2L()
   {
      ConnectException mockException = Mockito.mock(ConnectException.class);
      InetSocketAddress address = new InetSocketAddress(hostName, 4370);

      try
      {
         Mockito.doThrow(mockException).when(mockSocket).connect(Mockito.any(InetSocketAddress.class), Mockito.anyInt());
         Mockito.doNothing().when(mockSocket).connect(address, 2000);
      }
      catch (IOException e1)
      {
         System.out.println(e1.getMessage());
      }

      OenPortScanner.ScanInfo[] ports = null;

      try
      {
         ports = scannerSpy.scan(hostName, 4370, 4373, 4372, 4, ScanStrategy.HIGH_TO_LOW);
      }
      catch (Exception e)
      {
         System.out.println("Exception caught: " + e.getMessage());
         Assert.fail(e.getMessage());
      }

      Assert.assertEquals(4, ports.length);

      for (int i = 0; i < ports.length; i++)
      {
         Assert.assertEquals(ScanProtocol.TCP, ports[i].getProtocol());
         if (ports[i].getPort() == 4370)
         {
            Assert.assertEquals(ScanStatus.LISTENING, ports[i].getStatus());
         }
         else
         {
            Assert.assertEquals(ScanStatus.AVAILABLE, ports[i].getStatus());
         }
      }
   }

   @Test
   public void testscanNoBlacklistNoConsumedPorts_ThreePortOptionRandom()
   {
      ConnectException mockException = Mockito.mock(ConnectException.class);
      InetSocketAddress address = new InetSocketAddress(hostName, 4370);

      try
      {
         Mockito.doThrow(mockException).when(mockSocket).connect(Mockito.any(InetSocketAddress.class), Mockito.anyInt());
         Mockito.doNothing().when(mockSocket).connect(address, 2000);
      }
      catch (IOException e1)
      {
         fail(e1.getMessage());
      }

      OenPortScanner.ScanInfo[] ports = null;

      try
      {
         ports = scannerSpy.scan(hostName, 4370, 4373, 4370, 4, ScanStrategy.RANDOM);
      }
      catch (Exception e)
      {
         Assert.fail(e.getMessage());
      }

      Assert.assertEquals(4, ports.length);

      for (int i = 0; i < ports.length; i++)
      {
         Assert.assertEquals(ScanProtocol.TCP, ports[i].getProtocol());
         if (ports[i].getPort() == 4370)
         {
            Assert.assertEquals(ScanStatus.LISTENING, ports[i].getStatus());
         }
         else
         {
            Assert.assertEquals(ScanStatus.AVAILABLE, ports[i].getStatus());
         }
      }
   }

   @Test
   public void testscanNoBlacklistNoConsumedPorts_TenPortOptionRandom()
   {
      ConnectException mockException = Mockito.mock(ConnectException.class);
      InetSocketAddress address = new InetSocketAddress(hostName, 4370);

      try
      {
         Mockito.doThrow(mockException).when(mockSocket).connect(Mockito.any(InetSocketAddress.class), Mockito.anyInt());
         Mockito.doNothing().when(mockSocket).connect(Mockito.eq(address), Mockito.eq(2000));
      }
      catch (IOException e1)
      {
         System.out.println(e1.getMessage());
      }

      OenPortScanner.ScanInfo[] ports = null;

      try
      {
         ports = scannerSpy.scan(hostName, 4370, 4374, 4370, 5, ScanStrategy.RANDOM);
      }
      catch (Exception e)
      {
         Assert.fail(e.getMessage());
      }

      Assert.assertEquals(5, ports.length);
      int availableCount = 0;
      int listeningCount = 0;

      for (int i = 0; i < ports.length; i++)
      {
         Assert.assertEquals(ScanProtocol.TCP, ports[i].getProtocol());
         if (ports[i].getStatus() == ScanStatus.AVAILABLE)
         {
            availableCount++;
         }
         else if (ports[i].getStatus() == ScanStatus.LISTENING)
         {
            listeningCount++;
         }
      }

      Assert.assertEquals(4, availableCount);
      Assert.assertEquals(1, listeningCount);

   }

   @Test
   public void testscanNoBlacklistNoConsumedPorts_OnePortOption_RescanDelay()
   {
      scanner.setRescanDelay(5000);
      IOException mockException = Mockito.mock(IOException.class);

      try
      {
         Mockito.doThrow(mockException).when(mockSocket).connect(Mockito.any(InetSocketAddress.class), Mockito.anyInt());
      }
      catch (IOException e1)
      {
         System.out.println(e1.getMessage());
      }

      OenPortScanner.ScanInfo[] ports = null;

      try
      {
         ports = scannerSpy.scan(hostName, 4370, 4370, 4370, 1, ScanStrategy.HIGH_TO_LOW);
      }
      catch (Exception e)
      {
         Assert.fail(e.getMessage());
      }

      Assert.assertEquals(1, ports.length);
      Assert.assertEquals(ScanStatus.ERROR, ports[0].getStatus());
   }

   // Tests that actually scan the ports and see if the scanner retry's properly.

   @Test
   public void testRoundTripPositiveTestForValidPortRange() throws UnknownHostException
   {

      scanner.setRescanDelay(3000);
      scanner.setSocketFactory(SocketFactory.getDefault());
      OenPortScanner.ScanInfo[] ports = scanner.scan(hostName, 1090, 1090, 1090, 1, ScanStrategy.LOW_TO_HIGH, ScanProtocol.TCP);

      assertEquals(1, ports.length);
   }

   public void testRoudTripForPortRangeBeing50() throws UnknownHostException
   {
      scanner.setRescanDelay(3000);
      scanner.setSocketFactory(SocketFactory.getDefault());
      long startTime = System.currentTimeMillis();
      OenPortScanner.ScanInfo[] ports = scanner.scan(hostName, 2000, 2100, 2000, 50, ScanStrategy.LOW_TO_HIGH, ScanProtocol.TCP);
      long endTime = System.currentTimeMillis();

      assertEquals(101, ports.length);
      int availableCount = 0;
      for (int i = 0; i < ports.length; i++)
      {
         Assert.assertEquals(ScanProtocol.TCP, ports[i].getProtocol());
         if (ports[i].getStatus() == ScanStatus.AVAILABLE)
         {
            availableCount++;
         }
      }
      assertEquals(50, availableCount);

      System.out.println("Total time taken to scan : " + (endTime - startTime) / 1000);
   }
}
