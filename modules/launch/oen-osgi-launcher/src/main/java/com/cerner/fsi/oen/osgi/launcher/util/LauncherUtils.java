package com.cerner.fsi.oen.osgi.launcher.util;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.apache.commons.lang.StringUtils;

import com.cerner.fsi.oen.common.jmx.JmxUtils;
import com.cerner.fsi.oen.osgi.launcher.OenOsgiLauncher.ServerType;

public class LauncherUtils
{
   public static String buildServiceUrl(String serverType, String hostName, int remotePort)
   {
      serverType = determineServerType(serverType).name().toLowerCase();

      return JmxUtils.buildServiceUrl(hostName, remotePort, serverType + "connector");
   }

   public static String getLocalHostName()
   {
      String hostName;
      try
      {
         hostName = InetAddress.getLocalHost().getCanonicalHostName();
      }
      catch (UnknownHostException e)
      {
         throw new RuntimeException(e);
      }
      return hostName;
   }

   public static ServerType determineServerType(String serverType)
   {
      return StringUtils.isBlank(serverType) ? ServerType.COMSERVER : ServerType.valueOf(serverType.toUpperCase().trim());
   }
}
