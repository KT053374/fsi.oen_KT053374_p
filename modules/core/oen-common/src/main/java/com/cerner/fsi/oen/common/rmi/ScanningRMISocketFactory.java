package com.cerner.fsi.oen.common.rmi;

import java.io.IOException;
import java.net.BindException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner.ScanInfo;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner.ScanStatus;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner.ScanStrategy;
import com.cerner.fsi.oen.common.net.scan.OenPortScannerImpl;

/**
 * RMISocketFactory that scans for an available port to bind in the configured range when port of -1
 * is passed to {@link ScanningRMISocketFactory#createServerSocket(int)}.
 * 
 * @see CustomizableRMISocketFactory
 * @see OenPortScannerImpl
 * @author [System Integration]
 */
public class ScanningRMISocketFactory extends CustomizableRMISocketFactory
{
   private static final Logger log = LoggerFactory.getLogger(ScanningRMISocketFactory.class);

   private static final String I18N_PREFIX = "oen.common.rmi.ScanningRMISocketFactory.";

   public static final int DEFAULT_SCAN_START_PORT = 1094;

   public static final int DEFAULT_SCAN_RANGE_LOW = 1090;

   public static final int DEFAULT_SCAN_RANGE_HIGH = 1099;

   public static final int DEFAULT_SCAN_MAX_ATTEMPTS = 10;

   private volatile OenPortScanner oenPortScanner;

   private volatile int scanStartPort = DEFAULT_SCAN_START_PORT;

   private volatile int scanPortRangeLow = DEFAULT_SCAN_RANGE_LOW;

   private volatile int scanPortRangeHigh = DEFAULT_SCAN_RANGE_HIGH;

   private volatile int scanMaxAttempts = DEFAULT_SCAN_MAX_ATTEMPTS;

   /**
    * Creates a server socket given a port and retries if cannot bind.
    * 
    * @param port
    *           The port on which to create the server socket. If a value 0 or less is passed, the
    *           factory will scan for an available port to bind, within the range defined by
    *           <strong>scanPortRangeLow</strong> and <strong>scanPortRangeHigh</strong>, and
    *           starting with the <strong>scanStartPort</strong>. If any problems are encountered
    *           while scanning or binding the actual port, will retry a number of times as defined
    *           by <strong>scanMaxAttempts</strong>. If the port value is greater than 0, it will
    *           attempt to create a server socket as defined by
    *           {@link CustomizableRMISocketFactory#createServerSocket(int)}.
    * @return A new server socket with the reuseAddress and soTimeout members set to the requested
    *         values
    * @throws IOException
    *            if socket creation failed
    */
   @Override
   public ServerSocket createServerSocket(int port) throws IOException
   {
      if (port > 0)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenCommonI18n.get(i18nKey("notScanning"), port));
         }

         return super.createServerSocket(port);
      }

      final int scanMaxAttempts = this.scanMaxAttempts;
      final int scanPortRangeHigh = this.scanPortRangeHigh;
      final int scanPortRangeLow = this.scanPortRangeLow;
      final int rangeSize = scanPortRangeHigh - scanPortRangeLow + 1;
      final OenPortScanner scanner = this.oenPortScanner;

      if (scanner == null)
      {
         throw new IllegalArgumentException("Scanning not enabled; must use explicit port.");
      }

      int scanStartPort = this.scanStartPort;

      final String hostName = InetAddress.getLocalHost().getCanonicalHostName();
      final int bindMaxAttempts = this.bindMaxAttempts;

      if (log.isTraceEnabled())
      {
         log.trace("[scanMaxAttempts = " + scanMaxAttempts + "], [scanPortRangeLow = " + scanPortRangeLow
               + "], [scanPortRangeHigh = " + scanPortRangeHigh + "], [hostName = " + hostName + "], [bindMaxAttempts = "
               + bindMaxAttempts + "]");
      }

      ServerSocket serverSocket = null;
      int scanAttemptCount = 0;
      int noneAvailableCount = 0;

      while (serverSocket == null //
            && (scanAttemptCount++ < scanMaxAttempts)) // increment scan attempt now
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenCommonI18n.get(i18nKey("scanning"), scanAttemptCount, scanMaxAttempts, scanPortRangeLow,
                  scanPortRangeHigh, scanStartPort));
         }

         if (log.isTraceEnabled())
         {
            log.trace("[scanAttemptCount = " + scanAttemptCount + "]");
         }

         final OenPortScanner.ScanInfo[] scanResults = scanner.scan(hostName, scanPortRangeLow, scanPortRangeHigh, scanStartPort,
               0, ScanStrategy.LOW_TO_HIGH);

         if (log.isTraceEnabled())
         {
            log.trace("[scanResults = " + Arrays.toString(scanResults) + "]");
         }

         assert scanResults.length == rangeSize;

         // Find the available port.
         int availablePort = -1;
         for (int i = 0; i < scanResults.length; i++)
         {
            int portIndex = (rangeSize - (scanPortRangeHigh - scanStartPort + 1) + i) % rangeSize;
            ScanInfo info = scanResults[portIndex];

            if (info.getStatus() == ScanStatus.AVAILABLE)
            {
               availablePort = info.getPort();
               break;
            }
         }

         if (log.isTraceEnabled())
         {
            log.trace("[availablePort = " + availablePort + "]");
         }

         // Despite scanning, no available port found in the range; wait and try again if max
         // attempts not yet exceeded.
         if (availablePort == -1)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenCommonI18n.get(i18nKey("err.noAvailablePort"), scanAttemptCount, scanMaxAttempts, scanPortRangeLow,
                     scanPortRangeHigh, scanStartPort));
            }

            if (scanAttemptCount < scanMaxAttempts)
            {
               // Sleep but constrain the timeout such that scan attempts don't increase waiting
               // between attempts any longer than what would normally be experienced while retrying
               // binding, since the timeout is influenced by the attempt count.
               localSleep(Math.min(noneAvailableCount++, bindMaxAttempts));

               if (log.isTraceEnabled())
               {
                  log.trace("[noneAvailableCount = " + noneAvailableCount + "]");
               }

               // Try again; no need to increment start port.
               continue;
            }
            else
            {
               break;
            }
         }

         try
         {
            // Delegate to the customizable factory but do not attempt to retry if binding fails.
            serverSocket = super.createServerSocket(availablePort, false);
         }
         catch (BindException socketFailure)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenCommonI18n.get(i18nKey("err.bindFailed"), scanAttemptCount, scanAttemptCount, availablePort,
                     scanPortRangeLow, scanPortRangeHigh, scanStartPort), socketFailure);
            }
         }

         // Increment the scan start port to avoid scanning for the same problematic port in case it
         // seems to be available but some other issue prevents actual binding.
         scanStartPort++;

         // Wrap back around to the low range if exceeding the high range.
         if (scanStartPort > scanPortRangeHigh)
         {
            scanStartPort = scanPortRangeLow;
         }
      }

      if (serverSocket == null)
      {
         throw new BindException(OenCommonI18n.get(i18nKey("err.scanFailed"), scanAttemptCount, scanMaxAttempts, scanPortRangeLow,
               scanPortRangeHigh, scanStartPort));
      }

      notifyListeners(port, serverSocket);

      return serverSocket;
   }

   public OenPortScanner getOenPortScanner()
   {
      return oenPortScanner;
   }

   public void setOenPortScanner(OenPortScanner oenPortScanner)
   {
      this.oenPortScanner = oenPortScanner;
   }

   public int getScanStartPort()
   {
      return scanStartPort;
   }

   public void setScanStartPort(int scanStartPort)
   {
      this.scanStartPort = scanStartPort;
   }

   public int getScanPortRangeLow()
   {
      return scanPortRangeLow;
   }

   public void setScanPortRangeLow(int scanPortRangeLow)
   {
      this.scanPortRangeLow = scanPortRangeLow;
   }

   public int getScanPortRangeHigh()
   {
      return scanPortRangeHigh;
   }

   public void setScanPortRangeHigh(int scanPortRangeHigh)
   {
      this.scanPortRangeHigh = scanPortRangeHigh;
   }

   public int getScanMaxAttempts()
   {
      return scanMaxAttempts;
   }

   public void setScanMaxAttempts(int scanMaxAttempts)
   {
      this.scanMaxAttempts = scanMaxAttempts;
   }

   private static String i18nKey(String part)
   {
      return I18N_PREFIX + part;
   }
}
