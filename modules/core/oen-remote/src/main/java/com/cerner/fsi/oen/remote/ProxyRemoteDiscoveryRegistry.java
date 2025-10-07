package com.cerner.fsi.oen.remote;

import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;
import java.rmi.server.RMIClientSocketFactory;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;
import com.cerner.fsi.oen.remote.i18n.OenRemoteI18n;

public class ProxyRemoteDiscoveryRegistry extends BaseProxyRemoteRegistry implements DiscoveryRegistry
{
   private static final Logger log = LoggerFactory.getLogger(ProxyRemoteDiscoveryRegistry.class);

   private volatile DiscoveryRegistry discoveryRegistry;

   private final RegistryInfoDirectory registryInfoDirectory;

   private volatile RMIClientSocketFactory discoveryRegistryClientSocketFactory;

   private volatile RMIClientSocketFactory discoveredManagerClientSocketFactory;

   private final List<DiscoveryRegistryListener> listeners = new CopyOnWriteArrayList<DiscoveryRegistryListener>();

   public ProxyRemoteDiscoveryRegistry(String remoteHost, int remotePort, RegistryInfoDirectory registryInfoDirectory)
   {
      super(remoteHost, remotePort);

      this.registryInfoDirectory = registryInfoDirectory;
   }

   @Override
   public void registerObject(RemoteObjectKey key, Remote object) throws RemoteException
   {
      DiscoveryRegistry discoveryRegistry = getDiscoveryRegistry();

      RemoteException remoteException = null;

      for (int attempt = 0; attempt < maxAttempts; attempt++)
      {
         if (log.isTraceEnabled())
         {
            log.trace("[key = " + key + "]");
            log.trace("[attempt = " + attempt + "]");
            log.trace("[discoveryRegistry = " + discoveryRegistry + "]");
         }

         try
         {
            discoveryRegistry.registerObject(key, object);
            return;
         }
         catch (RemoteException e)
         {
            remoteException = e;

            if (discoveryRegistry instanceof OfflineRemoteDiscoveryRegistry)
            {
               break;
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovery_registry.register_object.exception", remoteHost,
                     remotePort, key.toBindName()), e);
            }

            discoveryRegistry = refreshDiscoveryRegistry(attempt);
         }
      }

      assert remoteException != null;
      throw remoteException;
   }

   @Override
   public void unregisterObject(RemoteObjectKey key) throws RemoteException
   {
      DiscoveryRegistry discoveryRegistry = getDiscoveryRegistry();

      RemoteException remoteException = null;

      for (int attempt = 0; attempt < maxAttempts; attempt++)
      {
         if (log.isTraceEnabled())
         {
            log.trace("[key = " + key + "]");
            log.trace("[attempt = " + attempt + "]");
            log.trace("[discoveryRegistry = " + discoveryRegistry + "]");
         }

         try
         {
            discoveryRegistry.unregisterObject(key);
            return;
         }
         catch (RemoteException e)
         {
            remoteException = e;

            if (discoveryRegistry instanceof OfflineRemoteDiscoveryRegistry)
            {
               throw e;
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovery_registry.unregister_object.exception", remoteHost,
                     remotePort, key.toBindName()), e);
            }

            discoveryRegistry = refreshDiscoveryRegistry(attempt);
         }
      }

      assert remoteException != null;
      throw remoteException;
   }

   @Override
   public RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException, NotBoundException
   {
      DiscoveryRegistry discoveryRegistry = getDiscoveryRegistry();

      RemoteException remoteException = null;
      NotBoundException notBoundException = null;

      for (int attempt = 0; attempt < maxAttempts; attempt++)
      {
         if (log.isTraceEnabled())
         {
            log.trace("[key = " + key + "]");
            log.trace("[attempt = " + attempt + "]");
            log.trace("[discoveryRegistry = " + discoveryRegistry + "]");
         }

         try
         {
            return discoveryRegistry.retrieveObject(key);
         }
         catch (RemoteException e)
         {
            remoteException = e;
         }
         catch (NotBoundException e)
         {
            notBoundException = e;
         }

         if (discoveryRegistry instanceof OfflineRemoteDiscoveryRegistry)
         {
            break;
         }

         Exception e = (remoteException != null ? remoteException : notBoundException);

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovery_registry.retrieve_object.exception", remoteHost,
                  remotePort, key.toBindName()), e);
         }

         discoveryRegistry = refreshDiscoveryRegistry(attempt);
      }

      assert remoteException != null || notBoundException != null;
      if (remoteException != null)
         throw remoteException;
      else
         throw notBoundException;
   }

   @Override
   public Set<LocalRegistration> getLocalRegistrations() throws RemoteException
   {
      DiscoveryRegistry discoveryRegistry = getDiscoveryRegistry();

      RemoteException remoteException = null;

      for (int attempt = 0; attempt < maxAttempts; attempt++)
      {
         if (log.isTraceEnabled())
         {
            log.trace("[attempt = " + attempt + "]");
            log.trace("[discoveryRegistry = " + discoveryRegistry + "]");
         }

         try
         {
            return discoveryRegistry.getLocalRegistrations();
         }
         catch (RemoteException e)
         {
            remoteException = e;

            if (discoveryRegistry instanceof OfflineRemoteDiscoveryRegistry)
            {
               break;
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovery_registry.get_local_registrations.exception", remoteHost,
                     remotePort), e);
            }

            discoveryRegistry = refreshDiscoveryRegistry(attempt);
         }
      }

      assert remoteException != null;
      throw remoteException;
   }

   @Override
   public void clearLocalRegistrations() throws RemoteException
   {
      DiscoveryRegistry discoveryRegistry = getDiscoveryRegistry();

      RemoteException remoteException = null;

      for (int attempt = 0; attempt < maxAttempts; attempt++)
      {
         if (log.isTraceEnabled())
         {
            log.trace("[attempt = " + attempt + "]");
            log.trace("[discoveryRegistry = " + discoveryRegistry + "]");
         }

         try
         {
            discoveryRegistry.clearLocalRegistrations();
            return;
         }
         catch (RemoteException e)
         {
            remoteException = e;

            if (discoveryRegistry instanceof OfflineRemoteDiscoveryRegistry)
            {
               break;
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovery_registry.clear_local_registrations.exception",
                     remoteHost, remotePort), e);
            }

            discoveryRegistry = refreshDiscoveryRegistry(attempt);
         }
      }

      assert remoteException != null;
      throw remoteException;
   }

   @Override
   public String getLocalRemoteHost()
   {
      return remoteHost;
   }

   public void setLocalRemoteHost(String remoteHost)
   {
      this.remoteHost = remoteHost;
   }

   @Override
   public int getLocalRemotePort()
   {
      return remotePort;
   }

   public void setLocalRemotePort(int remotePort)
   {
      this.remotePort = remotePort;
   }

   public boolean isOnline()
   {
      DiscoveryRegistry discoveryRegistry = getDiscoveryRegistry();

      if (log.isTraceEnabled())
      {
         log.trace("[discoveryRegistry = " + discoveryRegistry + "]");
      }

      if (!(discoveryRegistry instanceof OfflineRemoteDiscoveryRegistry))
      {
         // Test the discovery registry.
         try
         {
            int port = discoveryRegistry.getLocalRemotePort();

            if (log.isTraceEnabled())
            {
               log.trace("[online test: remote port found = " + port + "]");
            }

            return true;
         }
         catch (RemoteException e)
         {
            if (log.isTraceEnabled())
            {
               log.trace("Error testing discovery registry to check if it is online.", e);
            }
         }
      }

      return false;
   }

   @Override
   public void refresh()
   {
      refreshDiscoveryRegistry(0);
   }

   private DiscoveryRegistry refreshDiscoveryRegistry(int attempt)
   {
      discoveryRegistry = null;

      // No timeout on first attempt.
      long timeout = getRefreshTimeout(attempt);

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.proxy_discovery_registry.refresh", remoteHost, remotePort, attempt + 1, timeout));
      }

      try
      {
         Thread.sleep(timeout);
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         throw new RuntimeException(e);
      }

      DiscoveryRegistry discoveryRegistry = getDiscoveryRegistry();

      if (discoveryRegistry instanceof OfflineRemoteDiscoveryRegistry)
      {
         ((OfflineRemoteDiscoveryRegistry) discoveryRegistry).refresh();
      }

      return discoveryRegistry;
   }

   protected RegistryInfo refreshRegistryInfo()
   {
      // Get a snapshot of previous remote host and port info.
      String remoteHost = this.remoteHost;
      int remotePort = this.remotePort;

      RegistryInfo refreshedRegistryInfo = RegistryUtils.refreshRegistryInfo(registryInfoDirectory, DiscoveryRegistry.class,
            remoteHost, remotePort, true);

      // Set the refreshed host and port info.
      this.remoteHost = refreshedRegistryInfo.host;
      this.remotePort = refreshedRegistryInfo.port;

      if (refreshedRegistryInfo.host.equals(remoteHost) && refreshedRegistryInfo.port == remotePort)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.proxy_discovery_registry.refresh_info.unchanged", remoteHost, remotePort));
         }
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.proxy_discovery_registry.refresh_info.changed", remoteHost, remotePort,
                  refreshedRegistryInfo.host, refreshedRegistryInfo.port));
         }
      }

      return refreshedRegistryInfo;
   }

   private DiscoveryRegistry getDiscoveryRegistry()
   {
      // Use an actual, online DiscoveryRegisty looked up in RMI if available.
      // Attempt to look it up if it has never been looked up before or is offline.
      if (discoveryRegistry != null && !(discoveryRegistry instanceof OfflineRemoteDiscoveryRegistry))
      {
         return discoveryRegistry;
      }

      DiscoveryRegistry discoveryRegistry = null;

      try
      {
         RegistryInfo registryInfo = refreshRegistryInfo();
         String remoteHost = registryInfo.host;
         int remotePort = registryInfo.port;

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.proxy_discovery_registry.lookup", remoteHost, remotePort));
         }

         Registry rmiRegistry = RegistryUtils.locateRegistry(remoteHost, remotePort, discoveryRegistryClientSocketFactory);

         if (log.isTraceEnabled())
         {
            log.trace("RMI registry located at remoteHost [" + remoteHost + "] remotePort [" + remotePort + "]: " + rmiRegistry);
         }

         discoveryRegistry = (DiscoveryRegistry) rmiRegistry.lookup(DiscoveryRegistryFactory.DISCOVERY_REGISTRY_BIND_NAME);

         discoveryRegistryOnline(discoveryRegistry);
      }
      catch (RemoteException e)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovery_registry.lookup.exception", remoteHost, remotePort), e);
         }

         discoveryRegistry = discoveryRegistryOffline();
      }
      catch (NotBoundException e)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovery_registry.lookup.exception", remoteHost, remotePort),
                  e.getMessage());
         }

         discoveryRegistry = discoveryRegistryOffline();
      }

      return discoveryRegistry;
   }

   private OfflineRemoteDiscoveryRegistry discoveryRegistryOffline()
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.proxy_discovery_registry.offline", remoteHost, remotePort));
      }

      OfflineRemoteDiscoveryRegistry discoveryRegistry;

      if (!(this.discoveryRegistry instanceof OfflineRemoteDiscoveryRegistry))
      {
         discoveryRegistry = new OfflineRemoteDiscoveryRegistry(remoteHost, remotePort, registryInfoDirectory);
         discoveryRegistry.setDiscoveredManagerClientSocketFactory(discoveredManagerClientSocketFactory);

         this.discoveryRegistry = discoveryRegistry;
      }
      else
      {
         discoveryRegistry = (OfflineRemoteDiscoveryRegistry) this.discoveryRegistry;
      }

      return discoveryRegistry;
   }

   public void setDiscoveredManagerClientSocketFactory(RMIClientSocketFactory discoveredManagerClientSocketFactory)
   {
      this.discoveredManagerClientSocketFactory = discoveredManagerClientSocketFactory;
   }

   public void setDiscoveryRegistryClientSocketFactory(RMIClientSocketFactory discoveryRegistryClientSocketFactory)
   {
      this.discoveryRegistryClientSocketFactory = discoveryRegistryClientSocketFactory;
   }

   private void discoveryRegistryOnline(DiscoveryRegistry discoveryRegistry) throws RemoteException
   {
      this.discoveryRegistry = discoveryRegistry;

      // Discovery Registry is online.

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.proxy_discovery_registry.online", remoteHost, remotePort));
      }

      for (DiscoveryRegistryListener listener : listeners)
      {
         listener.notifyOnline(discoveryRegistry);
      }
   }

   public void addListener(DiscoveryRegistryListener listener)
   {
      if (!listeners.contains(listener))
      {
         listeners.add(listener);
      }
   }

   public void removeListener(DiscoveryRegistryListener listener)
   {
      listeners.remove(listener);
   }

   public void clearListeners()
   {
      listeners.clear();
   }

   public static class DiscoveryRegistryListener
   {
      public void notifyOnline(DiscoveryRegistry discoveryRegistry) throws RemoteException
      {
      }
   }
}
