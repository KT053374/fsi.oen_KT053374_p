package com.cerner.fsi.oen.common.net.scan;

import java.net.UnknownHostException;

/**
 * {@code OenPortScanner} is a class that facilitates scanning a host machine for ports that are
 * available for new connections.
 */
public interface OenPortScanner
{
   /**
    * The {@code scan} method takes the parameters needed for the port scanning and searches the
    * {@code hostname} until it gets {@code maxAvailable} number of ports.
    * 
    * @param hostname
    *           The hosname where the port scanning needs to be carried out.
    * @param portRangeLow
    *           Lowest possible port number
    * @param portRangeHigh
    *           Highest possible port number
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
   ScanInfo[] scan(String hostname, int portRangeLow, int portRangeHigh, int startPort, int maxAvailable,
         ScanStrategy scanStrategy, ScanProtocol... protocols) throws UnknownHostException;

   /**
    * Getter to whether or not to scan in the ephemeral port range.
    * <p>
    * {@code default} value is {@code false}.
    * </p>
    * @return A value indicating whether or to scan in the ephemeral port range
    */
   boolean isAllowEphemeralPortScan();

   /**
    * {@code ScanStrategy} is an enum that specifies all the possible types of scanning that is
    * supported by {@link com.cerner.fsi.oen.common.net.scan.OenPortScanner}.
    * <p>
    * {@code ScanStrategy} supports three scan strategies.
    * </p>
    * <ul>
    * <li>{@link ScanStrategy#LOW_TO_HIGH}</li>
    * <li>{@link ScanStrategy#HIGH_TO_LOW}</li>
    * <li>{@link ScanStrategy#RANDOM}</li>
    * </ul>
    */
   public enum ScanStrategy
   {
      /**
       * {@code LOW_TO_HIGH} would scan the port range starting from the {@code startPort} to the
       * {@code portRangeMax} and then starting from {@code [portRangeMin} to {@code startPort}.
       */
      LOW_TO_HIGH,
      /**
       * {@code HIGH_TO_LOW} would scan the port range starting from the {@code portRangeMax} to the
       * {@code startPort} and then starting from {@code startPort} to {@code portRangeMin}.
       */
      HIGH_TO_LOW,
      /**
       * {@code RANDOM} would scan the port range randomly but within the range starting from
       * {@code portRangeMin} and {@code portRangeMax}
       */
      RANDOM
   }

   /**
    * {@code ScanStatus} defines the status of the port number.
    */
   public enum ScanStatus
   {
      /**
       * {@code UNKNOWN} denotes that the port status is not scanned. This is the default status
       * associated with all the ports in the port range.
       */
      UNKNOWN,
      /**
       * {@code LISTENING} denotes that the port is already taken and is not available for other
       * connections.
       */
      LISTENING,
      /**
       * {@code ERROR} denotes that the port is not available for connections and is currently.
       */
      ERROR,
      /**
       * {@code AVAILABLE} denotes that the port is available for new server to consume it.
       */
      AVAILABLE,
      /**
       * {@code BLACKLISTED} denotes that the port number is already assigned to a server and is not
       * available.
       */
      BLACKLISTED
   }

   public enum ScanProtocol
   {
      TCP
   }

   public static class ScanInfo
   {
      private ScanProtocol protocol;
      private int port;
      private ScanStatus status;

      public ScanInfo(ScanProtocol protocol, int port, ScanStatus status)
      {
         this.protocol = protocol;
         this.port = port;
         this.status = status;
      }

      public ScanProtocol getProtocol()
      {
         return protocol;
      }

      public void setProtocol(ScanProtocol protocol)
      {
         this.protocol = protocol;
      }

      public int getPort()
      {
         return port;
      }

      public void setPort(int port)
      {
         this.port = port;
      }

      public ScanStatus getStatus()
      {
         return status;
      }

      public void setStatus(ScanStatus status)
      {
         this.status = status;
      }
   }
}