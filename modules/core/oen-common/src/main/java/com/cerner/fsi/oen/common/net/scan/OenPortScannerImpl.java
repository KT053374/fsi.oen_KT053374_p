package com.cerner.fsi.oen.common.net.scan;

import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.net.SocketFactory;

import org.apache.commons.lang.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.common.util.ThreadPauser;

/**
 * Implementation of {@link OenPortScanner}.
 */
public class OenPortScannerImpl implements OenPortScanner
{
   protected static final Logger log = LoggerFactory.getLogger(ThreadPauser.class);

   private static final String i18nPrefix = "oen.common.util.OenPortScanner";

   private static final int REGISTERED_PORT_RANGE_MIN = 1024;
   private static final int REGISTERED_PORT_RANGE_MAX = 8999;
   private static final int EPHEMERAL_PORT_RANGE_MIN = 9000;
   private static final int EPHEMERAL_PORT_RANGE_MAX = 65535;

   /**
    * Whether or not to scan in the ephemeral port range
    */
   private boolean allowEphemeralPortScan = false;

   /**
    * The minimum port on which scanning can begin
    */
   private int portRangeMin = REGISTERED_PORT_RANGE_MIN;

   /**
    * The maximum port on which scanning can end
    */
   private int portRangeMax = REGISTERED_PORT_RANGE_MAX;

   /**
    * The number of threads that can actively be scanning at once
    */
   private int maxActiveScans = 5;

   /**
    * The number of attempts to connect to a port
    */
   private int maxScanAttempts = 3;

   /**
    * The number of attempts to fail connecting to a port before it is assumed available
    */
   private int minConfirmAvailableAttempts = 2;

   /**
    * The base timeout in ms for the first connection attempt, before any retries due to errors
    */
   private int baseTimeout = 2000;

   /**
    * The multiplier that increases the timeout based on number of scanning attempts per port
    */
   private int timeoutMultiplier = 5;

   /**
    * The time in ms to wait before rescanning a port that was already scanned on a previous attempt
    */
   private int rescanDelay;

   /**
    * A blacklist containing ports that should not be scanned even if they are in the scan range
    */
   private PortBlacklist portBlacklist = null;

   /**
    * SocketFactory instance to create the socket.
    */
   private static SocketFactory socketFactory = SocketFactory.getDefault();

   public boolean isAllowEphemeralPortScan()
   {
      return allowEphemeralPortScan;
   }

   /**
    * Setter to change the scan setting for scanning the ephemeral port range.
    * <p>
    * {@code true} would enable the scan to look for available ports in the ephemeral port range.
    * </p>
    * @param allowEphemeralPortScan a value indicating whether or not to scan in the ephemeral port range
    */
   public void setAllowEphemeralPortScan(boolean allowEphemeralPortScan)
   {
      this.allowEphemeralPortScan = allowEphemeralPortScan;
   }

   /**
    * Getter that returns the minimum port on which scanning should begin.
    * <p>
    * The {@code default} value is {@code 1024}.
    * </p>
    * @return
    *        minimum port on which scanning should begin
    */
   public int getPortRangeMin()
   {
      return portRangeMin;
   }

   /**
    * Setter to change the minimum port on which scanning should begin. This would {@code throw}
    * {@link java.lang.IllegalArgumentException} if an invalid port number is passed in.
    *
    * @param portRangeMin
    *        minimum port on which scanning should begin
    */
   public void setPortRangeMin(int portRangeMin)
   {
      if (portRangeMin < 1)
      {
         String i18nMessage = OenCommonI18n.get(i18nPrefix + ".validation.portRangeMin");
         throw new IllegalArgumentException(i18nMessage);
      }
      this.portRangeMin = portRangeMin;
   }

   /**
    * Getter that returns the upper bound where the scanning should end.
    * <p>
    * The {@code default} value is {@code 8999}.
    * </p>
    * @return the upper bound where the scanning should end
    */
   public int getPortRangeMax()
   {
      return portRangeMax;
   }

   /**
    * Setter to change the maximum port on which scanning should end. This would {@code throw}
    * {@link java.lang.IllegalArgumentException} if an invalid port number is passed in.
    * @param portRangeMax maximum port on which scanning should end
    */
   public void setPortRangeMax(int portRangeMax)
   {
      if (portRangeMax > EPHEMERAL_PORT_RANGE_MAX)
      {
         String i18nMessage = OenCommonI18n.get(i18nPrefix + ".validation.portRangeMax", EPHEMERAL_PORT_RANGE_MAX);
         throw new IllegalArgumentException(i18nMessage);
      }
      this.portRangeMax = portRangeMax;
   }

   /**
    * Getter that returns the max threads to spawn when scanning for ports.
    * <p>
    * The {@code default} value is {@code 5}.
    * </p>
    * @return the max thread count to spawn when scanning for ports
    */
   public int getMaxActiveScans()
   {
      return maxActiveScans;
   }

   /**
    * Setter to change the maximum threads to spawn during the scan.
    * 
    * @param maxActiveScans
    *           Number of threads to spawn during the scan
    */
   public void setMaxActiveScans(int maxActiveScans)
   {
      this.maxActiveScans = maxActiveScans;
   }

   /**
    * Get the maximum mumber of threads to spawn during the scanning.
    * @return the maximum mumber of threads to spawn during the scanning.
    */
   public int getMaxScanAttempts()
   {
      return maxScanAttempts;
   }

   /**
    * Setter for {@link OenPortScannerImpl#maxScanAttempts}
    */
   public void setMaxScanAttempts(int maxScanAttempts)
   {
      this.maxScanAttempts = maxScanAttempts;
   }

   /**
    * @return {@link OenPortScannerImpl#minConfirmAvailableAttempts}
    */
   public int getMinConfirmAvailableAttempts()
   {
      return minConfirmAvailableAttempts;
   }

   /**
    * Sets {@link OenPortScannerImpl#minConfirmAvailableAttempts}
    */
   public void setMinConfirmAvailableAttempts(int minConfirmedAvailableAttempts)
   {
      if (minConfirmedAvailableAttempts > maxScanAttempts)
      {
         String i18nMessage = OenCommonI18n.get(i18nPrefix + ".validation.minConfirmAvailableAttempts");
         throw new IllegalArgumentException(i18nMessage);
      }
      this.minConfirmAvailableAttempts = minConfirmedAvailableAttempts;
   }

   /**
    * @return {@link OenPortScannerImpl#baseTimeout}
    */
   public int getBaseTimeout()
   {
      return baseTimeout;
   }

   /**
    * Sets {@link OenPortScannerImpl#baseTimeout}
    */
   public void setBaseTimeout(int baseTimeout)
   {
      this.baseTimeout = baseTimeout;
   }

   /**
    * @return {@link OenPortScannerImpl#timeoutMultiplier}
    */
   public int getTimeoutMultiplier()
   {
      return timeoutMultiplier;
   }

   /**
    * Sets {@link OenPortScannerImpl#timeoutMultiplier}
    */
   public void setTimeoutMultiplier(int timeoutMultiplier)
   {
      this.timeoutMultiplier = timeoutMultiplier;
   }

   /**
    * @return {@link OenPortScannerImpl#rescanDelay}
    */
   public int getRescanDelay()
   {
      return rescanDelay;
   }

   /**
    * Sets {@link OenPortScannerImpl#rescanDelay}
    */
   public void setRescanDelay(int rescanDelay)
   {
      this.rescanDelay = rescanDelay;
   }

   /**
    * @return {@link OenPortScannerImpl#portBlacklist}
    */
   public PortBlacklist getPortBlacklist()
   {
      return portBlacklist;
   }

   /**
    * Sets {@link OenPortScannerImpl#portBlacklist}
    */
   public void setPortBlacklist(PortBlacklist portBlacklist)
   {
      this.portBlacklist = portBlacklist;
   }

   /**
    * The {@code scan} method takes the parameters needed for the port scanning and searches the
    * {@code hostname} until it gets {@code maxAvailable} number of ports.
    * 
    * @param hostname
    *           The hosname where the port scanning needs to be carried out.
    * @param startPort
    *           The starting port number from where the scanning initiates.
    * @param maxAvailable
    *           Number of ports with {@link OenPortScanner.ScanStatus#AVAILABLE} needed to stop
    *           scanning for more ports.
    * @param scanStrategy
    *           {@link OenPortScanner.ScanStrategy}
    * @param protocols
    *           TCP/UDP. Currently the scan method only supports scanning for TCP ports.
    * @return
    *           the scan results
    * @throws UnknownHostException
    *           if no IP address for the host could be found, or if a scope_id was specified for a global IPv6 address.
    */
   public ScanInfo[] scan(String hostname, int portRangeLow, int portRangeHigh, int startPort, int maxAvailable,
         ScanStrategy scanStrategy, ScanProtocol... protocols) throws UnknownHostException
   {

      final PortScanConfig config = new PortScanConfig(allowEphemeralPortScan, portRangeMin, portRangeMax, scanStrategy,
            maxActiveScans, maxScanAttempts, minConfirmAvailableAttempts, baseTimeout, timeoutMultiplier, rescanDelay,
            portBlacklist);

      final int rangeSize = portRangeHigh - portRangeLow + 1;

      maxAvailable = maxAvailable > 0 ? maxAvailable : rangeSize;

      validateInput(hostname, portRangeLow, portRangeHigh, startPort, config);

      InetAddress hostAddress = InetAddress.getByName(hostname);

      // Create a list of all ports to scan within the desired range, except for those blacklisted
      List<Integer> listOfPortsToScan = new LinkedList<Integer>();
      Map<Integer, ScanInfo> scanInfoMap = new HashMap<Integer, ScanInfo>();

      int[] blackListedPorts;

      if (config.getPortBlacklist() == null)
      {
         config.portBlacklist = new EmptyPortBlacklist();
      }

      blackListedPorts = config.getPortBlacklist().getPortBlacklist();

      for (int port = portRangeLow; port <= portRangeHigh; port++)
      {
         // Check the blacklist for this port before adding it.
         if (!ArrayUtils.contains(blackListedPorts, port))
         {
            listOfPortsToScan.add(port);
         }
         else
         {
            if (log.isTraceEnabled())
            {
               String i18nMessage = OenCommonI18n.get(i18nPrefix + ".blacklisted.port", port);
               log.trace(i18nMessage);
            }
            scanInfoMap.put(port, new ScanInfo(ScanProtocol.TCP, port, ScanStatus.BLACKLISTED));
         }
      }

      // If all ports are blacklisted, just return
      if (listOfPortsToScan.size() == 0)
      {
         return mapToScanInfoArray(scanInfoMap, portRangeLow, portRangeHigh);
      }

      int startPortIndex = listOfPortsToScan.indexOf(startPort);

      if (startPortIndex == -1)
      {
         String i18nMessage = OenCommonI18n.get(i18nPrefix + ".port.invalidIndex", startPort);
         log.warn(i18nMessage);
      }

      // Scans the ports in the listOfPortsToScan as per the scan strategy provided.
      List<PortScan> orderedPortsToScan = scanWithStrategy(scanStrategy, config, hostAddress, listOfPortsToScan, startPortIndex);

      // Submit to the ExecutorCompletionService
      ExecutorService executorService = Executors.newFixedThreadPool(config.getMaxActiveScans());
      ExecutorCompletionService<PortScan> executorCompletionService = new ExecutorCompletionService<PortScan>(executorService);
      List<Future<PortScan>> futures = new LinkedList<Future<PortScan>>();

      // Used to keep track of the total ports with the status "ScanStatus.AVAILABLE" and stop
      // scanning once maxAvailable number of ports are obtained.
      int totalAvailablePorts = 0;

      for (PortScan port : orderedPortsToScan)
      {
         futures.add(executorCompletionService.submit(Executors.privilegedCallable(port)));
      }

      try
      {
         processResults(portRangeLow, portRangeHigh, maxAvailable, config, scanInfoMap, executorCompletionService, futures,
               totalAvailablePorts);
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         return mapToScanInfoArray(new HashMap<Integer, ScanInfo>(), 0, 0);
      }
      catch (ExecutionException e)
      {
         throw new RuntimeException(e);
      }
      finally
      {
         executorService.shutdown();
      }

      return mapToScanInfoArray(scanInfoMap, portRangeLow, portRangeHigh);
   }

   private void processResults(int portRangeLow, int portRangeHigh, int maxAvailable, final PortScanConfig config,
         Map<Integer, ScanInfo> scanInfoMap, ExecutorCompletionService<PortScan> executorCompletionService,
         List<Future<PortScan>> futures, int totalAvailablePorts) throws InterruptedException, ExecutionException
   {
      final int rangeSize = portRangeHigh - portRangeLow + 1;

      String i18nMessage = null;
      PortScan portScan;
      Future<PortScan> future;
      future = executorCompletionService.take();

      while (future != null && totalAvailablePorts <= maxAvailable)
      {
         portScan = future.get();
         if (portScan == null)
         {
            continue;
         }

         switch (portScan.scanStatus)
         {

            case AVAILABLE:
               if (log.isTraceEnabled())
               {
                  i18nMessage = OenCommonI18n.get(i18nPrefix + ".port.available", portScan.portNumber);
                  log.trace(i18nMessage);
               }
               scanInfoMap.put(portScan.portNumber, new ScanInfo(ScanProtocol.TCP, portScan.portNumber, portScan.scanStatus));
               totalAvailablePorts++;
               break;

            case ERROR:
               if (log.isTraceEnabled())
               {
                  i18nMessage = OenCommonI18n.get(i18nPrefix + ".port.error", portScan.portNumber);
                  log.trace(i18nMessage);
               }
               scanInfoMap.put(portScan.portNumber, new ScanInfo(ScanProtocol.TCP, portScan.portNumber, portScan.scanStatus));

               if (portScan.scanAttempts < config.getMaxScanAttempts())
               {
                  if (log.isTraceEnabled())
                  {
                     i18nMessage = OenCommonI18n.get(i18nPrefix + ".port.error.rescan", portScan.portNumber, portScan.scanAttempts);
                     log.trace(i18nMessage);
                  }
                  executorCompletionService.submit(Executors.privilegedCallable(portScan));
               }
               break;

            case LISTENING:
               if (log.isTraceEnabled())
               {
                  i18nMessage = OenCommonI18n.get(i18nPrefix + ".port.listening", portScan.portNumber);
                  log.trace(i18nMessage);
               }
               scanInfoMap.put(portScan.portNumber, new ScanInfo(ScanProtocol.TCP, portScan.portNumber, portScan.scanStatus));
               break;

            case UNKNOWN:
               if (log.isTraceEnabled())
               {
                  i18nMessage = OenCommonI18n.get(i18nPrefix + ".port.unknown", portScan.portNumber);
                  log.trace(i18nMessage);
               }
               scanInfoMap.put(portScan.portNumber, new ScanInfo(ScanProtocol.TCP, portScan.portNumber, portScan.scanStatus));
               break;

            default:
               break;
         }

         if (totalAvailablePorts >= maxAvailable)
         {
            // The maximum number of ports are found, cancel the rest of the futures.
            for (Future<PortScan> f : futures)
            {
               f.cancel(true);
            }

            // Add all remaining ports as UNKNOWN
            for (int i = portRangeLow; i <= portRangeHigh; i++)
            {
               if (!scanInfoMap.containsKey(i))
               {
                  scanInfoMap.put(i, new ScanInfo(ScanProtocol.TCP, i, ScanStatus.UNKNOWN));
               }
            }

            break;
         }
         // This is to account for when the desired max number passed in is larger than the possible
         // available ports.
         else if (scanInfoMap.size() == rangeSize)
         {
            break;
         }
         else
         {
            future = executorCompletionService.take();
         }
      }
   }

   private List<PortScan> scanWithStrategy(ScanStrategy scanStrategy, final PortScanConfig config, InetAddress hostAddress,
         List<Integer> listOfPortsToScan, int startPortIndex)
   {
      List<PortScan> orderedPortsToScan = null;

      switch (scanStrategy)
      {
         case LOW_TO_HIGH:
            orderedPortsToScan = scanFromLowToHigh(config, hostAddress, listOfPortsToScan, startPortIndex);
            break;
         case HIGH_TO_LOW:
            orderedPortsToScan = scanFromHighToLow(config, hostAddress, listOfPortsToScan, startPortIndex);
            break;
         case RANDOM:
            orderedPortsToScan = scanAtRandom(config, hostAddress, listOfPortsToScan);
            break;
         default:
            String i18nMessage = OenCommonI18n.get(i18nPrefix + ".scanStrategy.unknown", scanStrategy.toString());
            log.error(i18nMessage);
            throw new IllegalArgumentException(i18nMessage);
      }
      return orderedPortsToScan;
   }

   private List<PortScan> scanAtRandom(final PortScanConfig config, InetAddress hostAddress, List<Integer> listOfPortsToScan)
   {
      Collections.shuffle(listOfPortsToScan, new Random(System.currentTimeMillis()));

      return populateOrderedPortsToScan(config, hostAddress, listOfPortsToScan);
   }

   private List<PortScan> scanFromHighToLow(final PortScanConfig config, InetAddress hostAddress, List<Integer> listOfPortsToScan,
         int startPortIndex)
   {
      Collections.rotate(listOfPortsToScan, -startPortIndex);
      Collections.reverse(listOfPortsToScan);

      return populateOrderedPortsToScan(config, hostAddress, listOfPortsToScan);

   }

   private List<PortScan> scanFromLowToHigh(final PortScanConfig config, InetAddress hostAddress, List<Integer> listOfPortsToScan,
         int startPortIndex)
   {
      Collections.rotate(listOfPortsToScan, -startPortIndex);
      return populateOrderedPortsToScan(config, hostAddress, listOfPortsToScan);
   }

   private List<PortScan> populateOrderedPortsToScan(final PortScanConfig config, InetAddress hostAddress,
         List<Integer> listOfPortsToScan)
   {
      List<PortScan> orderedPortsToScan = new ArrayList<PortScan>();
      String hostName = hostAddress.getHostAddress();
      for (Integer portNumber : listOfPortsToScan)
      {
         orderedPortsToScan.add(new PortScan(portNumber, hostName, 0, config));
      }
      return orderedPortsToScan;
   }

   /*
    * Used for turning a map of ScanInfo's into a ScanInfo Array ordered by port number
    */
   private ScanInfo[] mapToScanInfoArray(Map<Integer, ScanInfo> scanMap, int portRangeLow, int portRangeHigh)
   {
      ScanInfo[] ret = new ScanInfo[scanMap.size()];
      int index = 0;

      for (int port = portRangeLow; port <= portRangeHigh; port++)
      {
         ret[index] = scanMap.get(port);
         index++;
      }

      return ret;
   }

   private void validateInput(String hostname, int portRangeLow, int portRangeHigh, int startPort, PortScanConfig config)
   {
      String i18nMessage = null;
      if (hostname == null)
      {
         i18nMessage = OenCommonI18n.get(i18nPrefix + ".validation.hostname.nullmessage");
         throw new IllegalArgumentException(i18nMessage);
      }
      if (portRangeLow > portRangeHigh)
      {
         i18nMessage = OenCommonI18n.get(i18nPrefix + ".validation.portRange.invalidLowRange", portRangeLow, portRangeHigh);
         throw new IllegalArgumentException(i18nMessage);
      }
      if (portRangeLow > startPort || startPort > portRangeHigh)
      {
         i18nMessage = OenCommonI18n.get(i18nPrefix + ".validation.portRange.rangeError", portRangeLow, portRangeHigh);
         throw new IllegalArgumentException(i18nMessage);
      }
      if (portRangeLow < config.getPortRangeMin())
      {
         i18nMessage = OenCommonI18n.get(i18nPrefix + ".validation.portRange.minPortRangeError", portRangeLow,
               config.getPortRangeMin());
         throw new IllegalArgumentException(i18nMessage);
      }
      if (!config.isAllowEphemeralPortScan() && portRangeLow >= EPHEMERAL_PORT_RANGE_MIN)
      {
         i18nMessage = OenCommonI18n.get(i18nPrefix + ".validation.portRange.ephemeralPortRangeError", portRangeLow,
               EPHEMERAL_PORT_RANGE_MIN);
         throw new IllegalArgumentException(i18nMessage);
      }
      if (!config.isAllowEphemeralPortScan() && portRangeHigh > config.getPortRangeMax())
      {
         i18nMessage = OenCommonI18n.get(i18nPrefix + ".validation.portRange.ephemeralHighRangeError", portRangeHigh,
               config.getPortRangeMax());
         throw new IllegalArgumentException(i18nMessage);
      }
      if (config.isAllowEphemeralPortScan() && portRangeHigh > EPHEMERAL_PORT_RANGE_MAX)
      {
         i18nMessage = OenCommonI18n.get(i18nPrefix + ".validation.portRange.portRangeHighEphemeralPort", portRangeHigh,
               EPHEMERAL_PORT_RANGE_MAX);
         throw new IllegalArgumentException(i18nMessage);
      }
   }

   /**
    * Separated out for testing purposes
    * 
    * @return a new socket
    * @throws IOException
    */
   private static Socket createSocket() throws IOException
   {
      return socketFactory.createSocket();
   }

   public void setSocketFactory(SocketFactory socketFactory)
   {
      if (socketFactory != null)
      {
         OenPortScannerImpl.socketFactory = socketFactory;
      }
      else
      {
         OenPortScannerImpl.socketFactory = SocketFactory.getDefault();
      }
   }

   private static class PortScanConfig
   {
      private boolean allowEphemeralPortScan;
      private int portRangeMin;
      private int portRangeMax;
      private int maxActiveScans;
      private int maxScanAttempts;
      private int minConfirmAvailableAttempts;
      private int baseTimeout;
      private int timeoutMultiplier;
      private int rescanDelay;
      private PortBlacklist portBlacklist;

      private PortScanConfig(boolean allowEphemeralPortScan, int portRangeMin, int portRangeMax, ScanStrategy scanStrategy,
            int maxActiveScans, int maxScanAttempts, int minConfirmAvailableAttempts, int baseTimeout, int timeoutMultiplier,
            int rescanDelay, PortBlacklist portBlacklist)
      {
         this.allowEphemeralPortScan = allowEphemeralPortScan;
         this.portRangeMin = portRangeMin;
         this.portRangeMax = portRangeMax;
         this.maxActiveScans = maxActiveScans;
         this.maxScanAttempts = maxScanAttempts;
         this.minConfirmAvailableAttempts = minConfirmAvailableAttempts;
         this.baseTimeout = baseTimeout;
         this.timeoutMultiplier = timeoutMultiplier;
         this.rescanDelay = rescanDelay;
         this.portBlacklist = portBlacklist;
      }

      private boolean isAllowEphemeralPortScan()
      {
         return allowEphemeralPortScan;
      }

      private int getPortRangeMin()
      {
         return portRangeMin;
      }

      private int getPortRangeMax()
      {
         return portRangeMax;
      }

      private int getMaxActiveScans()
      {
         return maxActiveScans;
      }

      private int getMaxScanAttempts()
      {
         return maxScanAttempts;
      }

      private int getMinConfirmedAvailableAttempts()
      {
         return minConfirmAvailableAttempts;
      }

      private int getBaseTimeout()
      {
         return baseTimeout;
      }

      private int getTimeoutMultiplier()
      {
         return timeoutMultiplier;
      }

      private int getRescanDelay()
      {
         return rescanDelay;
      }

      private PortBlacklist getPortBlacklist()
      {
         return portBlacklist;
      }
   }

   private static class PortScan implements Callable<PortScan>
   {
      private final PortScanConfig config;
      private ScanStatus scanStatus = ScanStatus.UNKNOWN;
      private int scanAttempts = 0;
      private long scanTime = 0;
      private int connectionRefusals = 0;
      private int portNumber;
      private String host;

      private PortScan(int portNumber, String host, int connectionRefusals, final PortScanConfig config)
      {
         this.host = host;
         this.portNumber = portNumber;
         this.connectionRefusals = connectionRefusals;
         this.config = config;
      }

      @Override
      public PortScan call()
      {
         String i18nMessage = null;
         if (scanAttempts > config.getMaxScanAttempts())
         {
            i18nMessage = OenCommonI18n.get(i18nPrefix + ".call.error.scanAttempt");
            throw new IllegalStateException(i18nMessage);
         }

         // Check the rescan delay
         long currentTime = System.currentTimeMillis();
         long timeDifference = (scanTime == 0) ? 0 : currentTime - scanTime;

         if (timeDifference != 0)
         {
            if (timeDifference < config.getRescanDelay())
            {
               // Put this thread to sleep until the rescan delay is
               // satisfied.
               long sleepTime = config.getRescanDelay() - timeDifference;

               if (log.isDebugEnabled())
               {
                  i18nMessage = OenCommonI18n.get(i18nPrefix + ".call.reattempting", sleepTime, scanAttempts, portNumber);
                  log.debug(i18nMessage);
               }

               try
               {
                  Thread.sleep(sleepTime);
               }
               catch (InterruptedException e)
               {
                  Thread.currentThread().interrupt();
                  return this;
               }
            }
         }

         int timeout = (int) (config.getBaseTimeout() * (Math.pow(config.getTimeoutMultiplier(), scanAttempts)));

         InetSocketAddress socketAddress = new InetSocketAddress(host, portNumber);
         Socket socket = null;
         try
         {
            socket = createSocket();
            socket.connect(socketAddress, timeout);

            // If an exception is not thrown then the port is listening
            if (log.isDebugEnabled())
            {
               i18nMessage = OenCommonI18n.get(i18nPrefix + ".call.connect.successful", portNumber);
               log.debug(i18nMessage);
            }

            scanStatus = ScanStatus.LISTENING;
         }
         catch (ConnectException e)
         {
            // If this exception, then the port may be available
            if (log.isDebugEnabled())
            {
               i18nMessage = OenCommonI18n.get(i18nPrefix + ".call.connect.exceptionThrown", portNumber, scanAttempts);
               log.debug(i18nMessage);
            }
            connectionRefusals++;
            scanAttempts++;
            int configuredMinConfirmAvailableAttempts = config.getMinConfirmedAvailableAttempts();

            ScanStatus recheckStatus = recheckPortAvailable(configuredMinConfirmAvailableAttempts, socket, socketAddress, timeout);

            scanStatus = recheckStatus;
         }
         catch (IOException e)
         {
            if (log.isDebugEnabled())
            {
               i18nMessage = OenCommonI18n.get(i18nPrefix + ".call.connect.ioException", e.getMessage());
               log.debug(i18nMessage);
            }
            scanStatus = ScanStatus.ERROR;
         }
         finally
         {
            try
            {
               if (socket != null && !socket.isClosed())
               {
                  socket.close();
               }
            }
            catch (IOException e)
            {
               if (log.isTraceEnabled())
               {
                  i18nMessage = OenCommonI18n.get(i18nPrefix + ".call.connect.close.error", e.getMessage());
                  log.trace(i18nMessage);
               }
            }
         }

         scanTime = System.currentTimeMillis();
         scanAttempts++;

         return this;
      }

      private ScanStatus recheckPortAvailable(int configuredMinConfirmAvailableAttempts, Socket socket,
            InetSocketAddress socketAddress, int timeout)
      {

         ScanStatus resultantStatus = ScanStatus.UNKNOWN;

         String i18nMessage = null;

         while (connectionRefusals <= configuredMinConfirmAvailableAttempts)
         {

            try
            {
               socket = createSocket();
               socket.connect(socketAddress, timeout);

               // If an exception is not thrown then the port is listening
               if (log.isDebugEnabled())
               {
                  i18nMessage = OenCommonI18n.get(i18nPrefix + ".call.recheck.connect.successful", portNumber, connectionRefusals,
                        scanAttempts, timeout);
                  log.debug(i18nMessage);
               }
               resultantStatus = ScanStatus.LISTENING;
               break;
            }
            catch (ConnectException e)
            {

               if (log.isDebugEnabled())
               {
                  i18nMessage = OenCommonI18n.get(i18nPrefix + ".call.recheck.connect.connectException", portNumber, scanAttempts);
                  log.debug(i18nMessage);
               }

               resultantStatus = ScanStatus.AVAILABLE;
               connectionRefusals++;
               scanAttempts++;

            }
            catch (IOException e)
            {
               if (log.isDebugEnabled())
               {
                  i18nMessage = OenCommonI18n.get(i18nPrefix + ".call.recheck.connect.ioException", portNumber, e.getMessage());
                  log.debug(i18nMessage);
               }
               resultantStatus = ScanStatus.ERROR;
               scanAttempts++;
               break;
            }
            finally
            {
               try
               {
                  if (!socket.isClosed())
                     socket.close();
               }
               catch (IOException e)
               {
                  if (log.isTraceEnabled())
                  {
                     i18nMessage = OenCommonI18n.get(i18nPrefix + ".call.recheck.close.ioException", portNumber, e.getMessage());
                     log.trace(i18nMessage);
                  }
               }
            }

         }

         return resultantStatus;
      }
   }
}
