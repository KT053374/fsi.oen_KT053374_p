package com.cerner.fsi.oen.remote;

import java.rmi.AlreadyBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;
import java.rmi.server.RMIClientSocketFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;
import com.cerner.fsi.oen.remote.i18n.OenRemoteI18n;

public class DiscoveryRegistryFactoryImpl implements DiscoveryRegistryFactory
{
   private static final Logger log = LoggerFactory.getLogger(DiscoveryRegistryFactory.class);

   private volatile String remoteHost;

   private volatile int remotePort;

   private volatile int maxActiveRefreshes = DEFAULT_MAX_ACTIVE_REFRESHES;

   private volatile int maxRefreshAttempts = DEFAULT_MAX_REFRESH_ATTEMPTS;

   private volatile long refreshDelayPeriod = DEFAULT_REFRESH_DELAY_PERIOD;

   private volatile RegistryInfoDirectory registryInfoDirectory;

   private volatile Registry localRegistry;

   private volatile RMIClientSocketFactory discoveryRegistryClientSocketFactory;

   private volatile RMIClientSocketFactory discoveredManagerClientSocketFactory;

   public DiscoveryRegistryFactoryImpl()
   {
   }

   public DiscoveryRegistryFactoryImpl(String remoteHost, int remotePort)
   {
      this.remoteHost = remoteHost;
      this.remotePort = remotePort;
   }

   public ProxyRemoteDiscoveryRegistry lookup(String discoveryRemoteHost, int discoveryRemotePort)
   {
      ProxyRemoteDiscoveryRegistry proxyRemoteDiscoveryRegistry = new ProxyRemoteDiscoveryRegistry(discoveryRemoteHost,
            discoveryRemotePort, getRegistryInfoDirectory());
      proxyRemoteDiscoveryRegistry.setDiscoveryRegistryClientSocketFactory(discoveryRegistryClientSocketFactory);
      proxyRemoteDiscoveryRegistry.setDiscoveredManagerClientSocketFactory(discoveredManagerClientSocketFactory);

      return proxyRemoteDiscoveryRegistry;
   }

   public synchronized LocalDiscoveryRegistry create(String discoveryRemoteHost, int discoveryRemotePort) throws RemoteException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.discovery_registry_factory.creating", discoveryRemoteHost, discoveryRemotePort));
      }

      RegistryInfo registryInfo = refreshRegistryInfo();
      discoveryRemoteHost = registryInfo.host;
      discoveryRemotePort = registryInfo.port;

      final LocalDiscoveryRegistry localDiscoveryRegistry = new LocalDiscoveryRegistry(getRegistryInfoDirectory(),
            maxActiveRefreshes, maxRefreshAttempts, refreshDelayPeriod);

      try
      {
         localDiscoveryRegistry.setLocalRemoteHost(discoveryRemoteHost);
         localDiscoveryRegistry.setLocalRemotePort(discoveryRemotePort);
         localDiscoveryRegistry.setLocalRegistry(localRegistry);
         localDiscoveryRegistry.setRegistryInfoDirectory(getRegistryInfoDirectory());
         localDiscoveryRegistry.setDiscoveredManagerClientSocketFactory(discoveredManagerClientSocketFactory);

         localDiscoveryRegistry.init();

         discoveryRemoteHost = localDiscoveryRegistry.getLocalRemoteHost();
         discoveryRemotePort = localDiscoveryRegistry.getLocalRemotePort();

         this.remoteHost = discoveryRemoteHost;
         this.remotePort = discoveryRemotePort;
         localRegistry = localDiscoveryRegistry.getLocalRegistry();

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.discovery_registry_factory.created", discoveryRemoteHost, discoveryRemotePort));
         }

         return localDiscoveryRegistry;
      }
      catch (RemoteException e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenRemoteI18n.get("oen.remote.err.discovery_registry_factory.create.exception", discoveryRemoteHost,
                  discoveryRemotePort), e);
         }

         localDiscoveryRegistry.destroy();

         throw e;
      }
      catch (AlreadyBoundException e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenRemoteI18n.get("oen.remote.err.discovery_registry_factory.create.exception", discoveryRemoteHost,
                  discoveryRemotePort), e);
         }

         localDiscoveryRegistry.destroy();

         return null;
      }
   }

   public RegistryInfo refreshRegistryInfo()
   {
      // Get a snapshot of previous remote host and port info.
      String remoteHost = this.remoteHost;
      int remotePort = this.remotePort;

      RegistryInfo refreshedRegistryInfo = RegistryUtils.refreshRegistryInfo(getRegistryInfoDirectory(), DiscoveryRegistry.class,
            remoteHost, remotePort, true);

      // Set the refreshed host and port info.
      this.remoteHost = refreshedRegistryInfo.host;
      this.remotePort = refreshedRegistryInfo.port;

      if (refreshedRegistryInfo.host.equals(remoteHost) && refreshedRegistryInfo.port == remotePort)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.discovery_registry_factory.refresh_info.unchanged", remoteHost, remotePort));
         }
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.discovery_registry_factory.refresh_info.changed", remoteHost, remotePort,
                  refreshedRegistryInfo.host, refreshedRegistryInfo.port));
         }
      }

      return refreshedRegistryInfo;
   }

   public String getRemoteHost()
   {
      return remoteHost;
   }

   public void setRemoteHost(String remoteHost)
   {
      this.remoteHost = remoteHost;
   }

   public int getRemotePort()
   {
      return remotePort;
   }

   public void setRemotePort(int remotePort)
   {
      this.remotePort = remotePort;
   }

   public synchronized RegistryInfoDirectory getRegistryInfoDirectory()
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

   public void setMaxActiveRefreshes(int maxActiveRefreshes)
   {
      this.maxActiveRefreshes = maxActiveRefreshes;
   }

   public void setMaxRefreshAttempts(int maxRefreshAttempts)
   {
      this.maxRefreshAttempts = maxRefreshAttempts;
   }

   public void setRefreshDelayPeriod(long refreshDelayPeriod)
   {
      this.refreshDelayPeriod = refreshDelayPeriod;
   }

   public void setLocalRegistry(Registry localRegistry)
   {
      this.localRegistry = localRegistry;
   }

   public void setDiscoveryRegistryClientSocketFactory(RMIClientSocketFactory discoveryRegistryClientSocketFactory)
   {
      this.discoveryRegistryClientSocketFactory = discoveryRegistryClientSocketFactory;
   }

   public void setDiscoveredManagerClientSocketFactory(RMIClientSocketFactory discoveredManagerClientSocketFactory)
   {
      this.discoveredManagerClientSocketFactory = discoveredManagerClientSocketFactory;
   }
}
