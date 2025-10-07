package com.cerner.fsi.oen.common.net;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import org.apache.commons.collections.EnumerationUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class NetUtils
{
   private static final Logger log = LoggerFactory.getLogger(NetUtils.class);

   public static boolean isLocalHost(String host)
   {
      List<InetAddress> hostAddrs = getInetAddresses(host);

      if (hostAddrs == null)
      {
         return false;
      }

      for (InetAddress hostAddr : hostAddrs)
      {
         if (hostAddr.isAnyLocalAddress())
         {
            log.trace("host " + host + " is wildcard address");
            return true;
         }
         else if (hostAddr.isLoopbackAddress())
         {
            log.trace("host " + host + " is loopback address");
            return true;
         }
      }

      List<InetAddress> localAddrs = getLocalInetAddresses();

      if (localAddrs == null)
      {
         return false;
      }

      for (InetAddress localAddr : localAddrs)
      {
         // A local internet address of a network interface of this node matches one of the resolved
         // internet addresses of the given host.
         if (hostAddrs.contains(localAddr))
         {
            if (log.isTraceEnabled())
            {
               log.trace("Host " + host + " is local to the node.");
            }

            return true;
         }
      }

      return false;
   }

   public static boolean hasSameInetAddress(String host1, String host2)
   {
      // Localhost (loopback) and wildcard addresses are both treated as the "local" address.
      if (((isWildcardAddress(host1) || isLoopbackAddress(host1)) && isLocalHost(host2)) //
            || ((isWildcardAddress(host2) || isLoopbackAddress(host2)) && isLocalHost(host1)))
      {
         if (log.isTraceEnabled())
         {
            log.trace("Host " + host1 + " shares the same local address with " + host2 + ".");
         }

         return true;
      }

      List<InetAddress> host1Addrs = getInetAddresses(host1);
      List<InetAddress> host2Addrs = getInetAddresses(host2);

      if (host1Addrs == null || host2Addrs == null)
      {
         return false;
      }

      for (InetAddress host1Addr : host1Addrs)
      {
         if (host2Addrs.contains(host1Addr))
         {
            if (log.isTraceEnabled())
            {
               log.trace("Host " + host1 + " shares an internet address with host " + host2 + ".");
            }

            return true;
         }
      }

      return false;
   }

   public static List<InetAddress> getLocalInetAddresses()
   {
      List<InetAddress> localAddrs = new LinkedList<InetAddress>();

      List<NetworkInterface> nis = getLocalNetworkInterfaces();

      for (NetworkInterface ni : nis)
      {
         @SuppressWarnings("unchecked")
         List<InetAddress> addrs = EnumerationUtils.toList(ni.getInetAddresses());

         if (log.isTraceEnabled())
         {
            log.trace("[internet addresses for network interface " + ni + ": " + addrs + "]");
         }

         localAddrs.addAll(addrs);
      }

      return localAddrs;
   }

   public static List<InetAddress> getInetAddresses(String host)
   {
      if (host == null)
      {
         return null;
      }

      List<InetAddress> hostAddrs;
      try
      {
         hostAddrs = Arrays.asList(InetAddress.getAllByName(host));
      }
      catch (UnknownHostException e)
      {
         if (log.isErrorEnabled())
         {
            log.error("Could not determine internet addresses for host " + host + " due to error.", e);
         }

         return null;
      }

      if (log.isTraceEnabled())
      {
         log.trace("[internet addresses for host " + host + ": " + hostAddrs + "]");
      }

      return hostAddrs;
   }

   @SuppressWarnings("unchecked")
   public static List<NetworkInterface> getLocalNetworkInterfaces()
   {
      List<NetworkInterface> nis;
      try
      {
         nis = EnumerationUtils.toList(NetworkInterface.getNetworkInterfaces());
      }
      catch (SocketException e)
      {
         if (log.isTraceEnabled())
         {
            log.error("Could not determine local network interfaces due to error.", e);
         }

         return null;
      }

      if (log.isTraceEnabled())
      {
         log.trace("[local network interfaces: " + nis + "]");
      }

      return nis;
   }

   public static boolean isWildcardAddress(String host)
   {
      InetAddress hostAddr = getInetAddress(host);

      if (hostAddr == null)
      {
         return false;
      }

      if (hostAddr.isAnyLocalAddress())
      {
         log.trace("host " + host + " is wildcard address");
         return true;
      }

      return false;
   }

   public static boolean isLoopbackAddress(String host)
   {
      InetAddress hostAddr = getInetAddress(host);

      if (hostAddr == null)
      {
         return false;
      }

      if (hostAddr.isLoopbackAddress())
      {
         log.trace("host " + host + " is loopback address");
         return true;
      }

      return false;
   }

   public static String canonicalizeHost(String host)
   {
      try
      {
         String canonicalHost = InetAddress.getByName(host).getCanonicalHostName();

         log.trace("[canonicalHost = " + canonicalHost + "]");

         return canonicalHost;
      }
      catch (UnknownHostException e)
      {
         if (log.isTraceEnabled())
         {
            log.error("Could not determine canonical name for host " + host + " due to error.", e);
         }

         return null;
      }
   }

   public static boolean isValuedPort(String port)
   {
      return NumberUtils.toInt(port) > 0;
   }

   public static boolean isValuedPort(int port)
   {
      return port > 0;
   }

   private static InetAddress getInetAddress(String host)
   {
      if (host == null)
      {
         return null;
      }

      InetAddress hostAddr;
      try
      {
         hostAddr = InetAddress.getByName(host);
      }
      catch (UnknownHostException e)
      {
         if (log.isErrorEnabled())
         {
            log.error("Could not determine internet addresses for host " + host + " due to error.", e);
         }

         return null;
      }

      return hostAddr;
   }
}
