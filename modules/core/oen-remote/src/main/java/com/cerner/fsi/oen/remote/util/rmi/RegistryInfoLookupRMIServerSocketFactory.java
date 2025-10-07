package com.cerner.fsi.oen.remote.util.rmi;

import java.io.IOException;
import java.net.ServerSocket;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.RMISocketFactory;
import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.remote.RegistryInfoDirectory;
import com.cerner.fsi.oen.remote.RegistryInfoDirectoryImpl;
import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;
import com.cerner.fsi.oen.remote.RemoteRegistryReference;
import com.cerner.fsi.oen.remote.SelfDiscoveredRemotingManager;

public class RegistryInfoLookupRMIServerSocketFactory implements RMIServerSocketFactory
{
   private static final Logger log = LoggerFactory.getLogger(RegistryInfoLookupRMIServerSocketFactory.class);

   private volatile RegistryInfoDirectory registryInfoDirectory;

   private volatile RMIServerSocketFactory socketFactory;

   private volatile Class<? extends RemoteRegistryReference> remoteRegistryType;

   @Override
   public ServerSocket createServerSocket(int port) throws IOException
   {
      if (port <= 0)
      {
         RegistryInfoDirectory registryInfoDirectory = getRegistryInfoDirectory();

         Collection<RegistryInfo> registryInfos = registryInfoDirectory.lookupRegistryInfo(getRemoteRegistryType());
         if (!registryInfos.isEmpty())
         {
            RegistryInfo registryInfo = registryInfos.iterator().next();
            port = registryInfo.port;
         }
      }

      return getSocketFactory().createServerSocket(port);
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

   public synchronized RMIServerSocketFactory getSocketFactory()
   {
      RMIServerSocketFactory socketFactory = this.socketFactory;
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

   public void setSocketFactory(RMIServerSocketFactory socketFactory)
   {
      if (log.isTraceEnabled())
      {
         log.trace("[socketFactory = " + socketFactory + "]");
      }

      this.socketFactory = socketFactory;
   }

}
