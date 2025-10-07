package com.cerner.fsi.oen.remote.util.rmi;

import java.io.IOException;
import java.net.Socket;
import java.rmi.server.RMIClientSocketFactory;
import java.rmi.server.RMISocketFactory;
import java.util.Collection;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.jmx.JmxUtils;
import com.cerner.fsi.oen.common.net.NetUtils;
import com.cerner.fsi.oen.remote.RegistryInfoDirectory;
import com.cerner.fsi.oen.remote.RegistryInfoDirectoryImpl;
import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;
import com.cerner.fsi.oen.remote.RemoteRegistryReference;
import com.cerner.fsi.oen.remote.SelfDiscoveredRemotingManager;

public class RegistryInfoLookupRMIClientSocketFactory implements RMIClientSocketFactory
{
   private static final Logger log = LoggerFactory.getLogger(RegistryInfoLookupRMIClientSocketFactory.class);

   private volatile RegistryInfoDirectory registryInfoDirectory;

   private volatile RegistryInfo registryInfo;

   private volatile RMIClientSocketFactory socketFactory;

   private volatile Class<? extends RemoteRegistryReference> remoteRegistryType;

   @Override
   public Socket createSocket(String host, int port) throws IOException
   {
      if (log.isTraceEnabled())
      {
         log.trace("[host = " + host + "], [port = " + port + "]");
      }

      if (StringUtils.isBlank(host) || NetUtils.isWildcardAddress(host) || port <= 0)
      {
         if (log.isTraceEnabled())
         {
            log.trace("Host and/or port info indicates wildcard, using RegistryInfoLookup.");
         }

         RegistryInfo registryInfo = this.registryInfo;
         if (registryInfo == null)
         {
            registryInfo = lookupRegistryInfo();
         }

         if (registryInfo != null)
         {
            host = !JmxUtils.isBlankHost(registryInfo.host) ? registryInfo.host : host;
            port = registryInfo.port > 0 ? registryInfo.port : port;
         }
      }

      Socket socket;

      try
      {
         socket = getSocketFactory().createSocket(host, port);
      }
      catch (IOException e)
      {
         if (log.isTraceEnabled())
         {
            log.trace("Problem connecting to host " + host + " and port " + port + ". Looking up via GetServiceUri call.", e);
         }

         RegistryInfo registryInfo = lookupRegistryInfo();

         if (registryInfo != null && (!host.equalsIgnoreCase(registryInfo.host) || (port != registryInfo.port)))
         {
            if (log.isTraceEnabled())
            {
               log.trace("Using looked up RegistryInfo for new host and port info.");
            }

            host = registryInfo.host;
            port = registryInfo.port;
         }
         else
         {
            if (log.isTraceEnabled())
            {
               log.trace("No change in host and port info after lookup via GetServiceUri.");
            }
         }

         socket = getSocketFactory().createSocket(host, port);
      }

      return socket;
   }

   private RegistryInfo lookupRegistryInfo()
   {
      RegistryInfo registryInfo = null;

      RegistryInfoDirectory registryInfoDirectory = getRegistryInfoDirectory();

      Collection<RegistryInfo> registryInfos = registryInfoDirectory.lookupRegistryInfo(getRemoteRegistryType());
      if (!registryInfos.isEmpty())
      {
         registryInfo = registryInfos.iterator().next();
      }

      this.registryInfo = registryInfo;
      return registryInfo;
   }

   private synchronized RegistryInfoDirectory getRegistryInfoDirectory()
   {
      if (registryInfoDirectory == null)
      {
         registryInfoDirectory = new RegistryInfoDirectoryImpl();
      }
      return registryInfoDirectory;
   }

   public void setRegistryInfoDirectory(RegistryInfoDirectory registryInfoDirectory)
   {
      this.registryInfoDirectory = registryInfoDirectory;
   }

   private synchronized Class<? extends RemoteRegistryReference> getRemoteRegistryType()
   {
      if (remoteRegistryType == null)
      {
         remoteRegistryType = SelfDiscoveredRemotingManager.class;
      }
      return remoteRegistryType;
   }

   public void setRemoteRegistryType(Class<? extends RemoteRegistryReference> remoteRegistryType)
   {
      this.remoteRegistryType = remoteRegistryType;
   }

   public synchronized RMIClientSocketFactory getSocketFactory()
   {
      RMIClientSocketFactory socketFactory = this.socketFactory;
      if (socketFactory == null)
      {
         socketFactory = RMISocketFactory.getDefaultSocketFactory();
         this.socketFactory = socketFactory;
      }

      if (log.isTraceEnabled())
      {
         log.trace("[socketFactory = " + socketFactory + "]");
      }

      return socketFactory;
   }

   public void setSocketFactory(RMIClientSocketFactory socketFactory)
   {
      if (log.isTraceEnabled())
      {
         log.trace("[socketFactory = " + socketFactory + "]");
      }

      this.socketFactory = socketFactory;
   }

}
