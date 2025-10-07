package com.cerner.fsi.oen.common.jmx;

import java.net.MalformedURLException;
import java.net.URI;

import javax.management.remote.JMXServiceURL;

import org.apache.commons.lang.StringUtils;

import com.cerner.fsi.oen.common.net.NetUtils;

public class JmxUtils
{
   public static String buildServiceUrl(String hostName, int remotePort, String objectKey)
   {
      remotePort = remotePort < 0 ? 0 : remotePort;
      objectKey = objectKey == null ? "" : objectKey.startsWith("/") ? objectKey : "/" + objectKey;

      try
      {
         return new JMXServiceURL("rmi", hostName, remotePort, "/jndi/"
               + new URI("rmi", null, hostName, remotePort, objectKey, null, null).toString()).toString();
      }
      catch (Exception e)
      {
         throw new RuntimeException(e);
      }
   }

   public static String getServiceUrlHost(String url)
   {
      String host = null;

      try
      {
         host = new JMXServiceURL(url).getHost();
      }
      catch (Exception e)
      {
      }

      if (StringUtils.isBlank(host))
      {
         try
         {
            host = new URI(new JMXServiceURL(url).getURLPath().replaceFirst("/jndi/", "")).getHost();
         }
         catch (Exception e)
         {
         }
      }

      if (StringUtils.isBlank(host))
      {
         host = "0.0.0.0";
      }

      return host;
   }

   public static String getServiceUrlPath(String url)
   {
      String path = null;

      try
      {
         path = new JMXServiceURL(url).getURLPath();
      }
      catch (Exception e)
      {
      }

      if (StringUtils.isBlank(path) || !path.startsWith("/jndi/"))
      {
         try
         {
            path = new URI(new JMXServiceURL(url).getURLPath().replaceFirst("/jndi/", "")).getPath();
         }
         catch (Exception e)
         {
         }
      }

      if (!StringUtils.isBlank(path))
      {
         path = path.replaceFirst("/jndi/", "");
      }
      else
      {
         path = "/";
      }

      return path;
   }

   public static int getServiceUrlPort(String url)
   {
      int port = 0;

      try
      {
         port = new JMXServiceURL(url).getPort();
      }
      catch (Exception e)
      {
      }

      if (port <= 0)
      {
         try
         {
            port = new URI(new JMXServiceURL(url).getURLPath().replaceFirst("/jndi/", "")).getPort();
         }
         catch (Exception e)
         {
         }
      }

      if (port <= 0)
      {
         port = 0;
      }

      return port;
   }

   public static boolean isEqualServiceUrls(String url1, String url2)
   {
      try
      {
         return new JMXServiceURL(url1).equals(new JMXServiceURL(url2));
      }
      catch (MalformedURLException e)
      {
         return false;
      }
   }

   public static boolean isEqualServiceUrlHosts(String url1, String url2)
   {
      return NetUtils.hasSameInetAddress(getServiceUrlHost(url1), getServiceUrlHost(url2));
   }

   public static boolean isBlankServiceUrl(String url)
   {
      return (StringUtils.isBlank(url) || (isBlankHost(JmxUtils.getServiceUrlHost(url)) && JmxUtils.getServiceUrlPort(url) <= 0));
   }

   public static boolean isBlankHost(String host)
   {
      return StringUtils.isBlank(host) || NetUtils.isWildcardAddress(host);
   }

   public static boolean isIncompleteServiceUrl(String url)
   {
      return JmxUtils.isBlankServiceUrl(url) || JmxUtils.isBlankHost(JmxUtils.getServiceUrlHost(url))
            || JmxUtils.getServiceUrlPort(url) <= 0;
   }
}
