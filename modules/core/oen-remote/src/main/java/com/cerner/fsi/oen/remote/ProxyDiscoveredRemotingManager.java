package com.cerner.fsi.oen.remote;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.server.RMIClientSocketFactory;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.remote.i18n.OenRemoteI18n;

public class ProxyDiscoveredRemotingManager extends BaseProxyRemoteRegistry implements DiscoveredRemotingManager
{
   private static final Logger log = LoggerFactory.getLogger(ProxyDiscoveredRemotingManager.class);

   volatile DiscoveredRemotingManager discoveredManager;

   private final String bindName;

   private final RMIClientSocketFactory clientSocketFactory;

   public ProxyDiscoveredRemotingManager(String remoteHost, int remotePort, RMIClientSocketFactory clientSocketFactory)
   {
      super(remoteHost, remotePort);

      bindName = RegistryUtils.buildRemoteObjectKey(remoteHost, remotePort, DiscoveredRemotingManager.class).toBindName();
      this.clientSocketFactory = clientSocketFactory;
   }

   @Override
   public void registerRemoteObject(RemoteObjectKey key, String discoveredRemotingManagerBindName, int remotePriority)
         throws RemoteException
   {
      RemoteException remoteException = null;

      DiscoveredRemotingManager discoveredManager;

      try
      {
         for (int attempt = 0; attempt < maxAttempts; attempt++)
         {
            if (log.isTraceEnabled())
            {
               log.trace("[key = " + key + "]");
               log.trace("[attempt = " + attempt + "]");
            }

            try
            {
               discoveredManager = getDiscoveredManager();

               if (log.isTraceEnabled())
               {
                  log.trace("[discoveredManager = " + discoveredManager + "]");
               }

               discoveredManager.registerRemoteObject(key, discoveredRemotingManagerBindName, remotePriority);
               return;
            }
            catch (RemoteException e)
            {
               remoteException = e;

               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.register_remote_object.exception", bindName,
                        remoteHost, remotePort, key.toBindName()), e);
               }

               discoveredManager = refreshDiscoveredManager(attempt);
            }
         }
      }
      catch (NotBoundException e)
      {
         // No retries.
         throw new RemoteException(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.register_remote_object.exception",
               bindName, remoteHost, remotePort, key.toBindName()), e);
      }

      assert remoteException != null;
      throw remoteException;
   }

   @Override
   public void unregisterRemoteObject(RemoteObjectKey key, String discoveredRemotingManagerBindName) throws RemoteException
   {
      RemoteException remoteException = null;

      DiscoveredRemotingManager discoveredManager;

      try
      {
         for (int attempt = 0; attempt < maxAttempts; attempt++)
         {
            if (log.isTraceEnabled())
            {
               log.trace("[key = " + key + "]");
               log.trace("[attempt = " + attempt + "]");
            }

            try
            {
               discoveredManager = getDiscoveredManager();

               if (log.isTraceEnabled())
               {
                  log.trace("[discoveredManager = " + discoveredManager + "]");
               }

               discoveredManager.unregisterRemoteObject(key, discoveredRemotingManagerBindName);
               return;
            }
            catch (RemoteException e)
            {
               remoteException = e;

               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.unregister_remote_object.exception",
                        bindName, remoteHost, remotePort, key.toBindName()), e);
               }

               discoveredManager = refreshDiscoveredManager(attempt);
            }
         }
      }
      catch (NotBoundException e)
      {
         // No retries.
         throw new RemoteException(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.unregister_remote_object.exception",
               bindName, remoteHost, remotePort, key.toBindName()), e);
      }

      assert remoteException != null;
      throw remoteException;
   }

   @Override
   public RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException
   {
      RemoteException remoteException = null;

      DiscoveredRemotingManager discoveredManager;

      try
      {
         for (int attempt = 0; attempt < maxAttempts; attempt++)
         {
            if (log.isTraceEnabled())
            {
               log.trace("[key = " + key + "]");
               log.trace("[attempt = " + attempt + "]");
            }

            try
            {
               discoveredManager = getDiscoveredManager();

               if (log.isTraceEnabled())
               {
                  log.trace("[discoveredManager = " + discoveredManager + "]");
               }

               return discoveredManager.retrieveObject(key);
            }
            catch (RemoteException e)
            {
               remoteException = e;

               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.retrieve_object.exception", bindName,
                        remoteHost, remotePort, key.toBindName()), e);
               }

               discoveredManager = refreshDiscoveredManager(attempt);
            }
         }
      }
      catch (NotBoundException e)
      {
         // No retries.
         throw new RemoteException(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.retrieve_object.exception", bindName,
               remoteHost, remotePort, key.toBindName()), e);
      }

      assert remoteException != null;
      throw remoteException;
   }

   @Override
   public Set<LocalRegistration> getLocalRegistrations() throws RemoteException
   {
      RemoteException remoteException = null;

      DiscoveredRemotingManager discoveredManager;

      try
      {
         for (int attempt = 0; attempt < maxAttempts; attempt++)
         {
            if (log.isTraceEnabled())
            {
               log.trace("[attempt = " + attempt + "]");
            }

            try
            {
               discoveredManager = getDiscoveredManager();

               if (log.isTraceEnabled())
               {
                  log.trace("[discoveredManager = " + discoveredManager + "]");
               }

               return discoveredManager.getLocalRegistrations();
            }
            catch (RemoteException e)
            {
               remoteException = e;

               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.get_local_registrations.exception",
                        bindName, remoteHost, remotePort), e);
               }

               discoveredManager = refreshDiscoveredManager(attempt);
            }
         }
      }
      catch (NotBoundException e)
      {
         // No retries.
         throw new RemoteException(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.get_local_registrations.exception",
               bindName, remoteHost, remotePort), e);
      }

      assert remoteException != null;
      throw remoteException;
   }

   @Override
   public void addDiscoveredRemotingManager(DiscoveredRemotingManager discoveredRemotingManager,
         String discoveredRemotingManagerBindName, Set<LocalRegistration> localRegistrations) throws RemoteException
   {
      RemoteException remoteException = null;

      DiscoveredRemotingManager discoveredManager;

      try
      {
         for (int attempt = 0; attempt < maxAttempts; attempt++)
         {
            if (log.isTraceEnabled())
            {
               log.trace("[discoveredRemotingManagerBindName = " + discoveredRemotingManagerBindName + "]");
               log.trace("[localRegistrations = " + localRegistrations + "]");
               log.trace("[attempt = " + attempt + "]");
            }

            try
            {
               discoveredManager = getDiscoveredManager();

               if (log.isTraceEnabled())
               {
                  log.trace("[discoveredManager = " + discoveredManager + "]");
               }

               discoveredManager.addDiscoveredRemotingManager(discoveredRemotingManager, discoveredRemotingManagerBindName,
                     localRegistrations);
               return;
            }
            catch (RemoteException e)
            {
               remoteException = e;

               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.add_discovered_manager.exception", bindName,
                        remoteHost, remotePort, discoveredRemotingManagerBindName, localRegistrations), e);
               }

               discoveredManager = refreshDiscoveredManager(attempt);
            }
         }
      }
      catch (NotBoundException e)
      {
         // No retries.
         throw new RemoteException(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.add_discovered_manager.exception",
               bindName, remoteHost, remotePort, discoveredRemotingManagerBindName, localRegistrations), e);
      }

      assert remoteException != null;
      throw remoteException;
   }

   @Override
   public void removeDiscoveredRemotingManager(String discoveredRemotingManagerBindName, Set<LocalRegistration> localRegistrations)
         throws RemoteException
   {
      RemoteException remoteException = null;

      DiscoveredRemotingManager discoveredManager;

      try
      {
         for (int attempt = 0; attempt < maxAttempts; attempt++)
         {
            if (log.isTraceEnabled())
            {
               log.trace("[discoveredRemotingManagerBindName = " + discoveredRemotingManagerBindName + "]");
               log.trace("[localRegistrations = " + localRegistrations + "]");
               log.trace("[attempt = " + attempt + "]");
            }

            try
            {
               discoveredManager = getDiscoveredManager();

               if (log.isTraceEnabled())
               {
                  log.trace("[discoveredManager = " + discoveredManager + "]");
               }

               discoveredManager.removeDiscoveredRemotingManager(discoveredRemotingManagerBindName, localRegistrations);
               return;
            }
            catch (RemoteException e)
            {
               remoteException = e;

               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.remove_discovered_manager.exception",
                        bindName, remoteHost, remotePort, discoveredRemotingManagerBindName, localRegistrations), e);
               }

               discoveredManager = refreshDiscoveredManager(attempt);
            }
         }
      }
      catch (NotBoundException e)
      {
         // No retries.
         throw new RemoteException(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.remove_discovered_manager.exception",
               bindName, remoteHost, remotePort, discoveredRemotingManagerBindName, localRegistrations), e);
      }

      assert remoteException != null;
      throw remoteException;
   }

   @Override
   public void refreshDiscoveryRegistry(String discoveryRegistryRemoteHost, int discoveryRegistryRemotePort) throws RemoteException
   {
      // The LocalDiscoveryRegistry will call this method only directly on a Discovered Manager
      // remote reference.
      throw new UnsupportedOperationException("refreshDiscoveryRegistry");
   }

   public boolean isOnline()
   {
      return discoveredManager != null;
   }

   public void refresh()
   {
      try
      {
         refreshDiscoveredManager(0);
      }
      catch (RemoteException e)
      {
         if (log.isDebugEnabled())
         {
            log.debug(
                  OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.refresh.exception", bindName, remoteHost, remotePort),
                  e);
         }
      }
      catch (NotBoundException e)
      {
         if (log.isDebugEnabled())
         {
            log.debug(
                  OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.refresh.exception", bindName, remoteHost, remotePort),
                  e);
         }
      }
   }

   @Override
   public String getBindName()
   {
      return bindName;
   }

   private DiscoveredRemotingManager refreshDiscoveredManager(int attempt) throws RemoteException, NotBoundException
   {
      discoveredManager = null;

      // No timeout on first attempt.
      long timeout = getRefreshTimeout(attempt);

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.proxy_discovered_manager.refresh", bindName, remoteHost, remotePort, attempt + 1,
               timeout));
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

      DiscoveredRemotingManager discoveredManager = getDiscoveredManager();

      return discoveredManager;
   }

   private DiscoveredRemotingManager getDiscoveredManager() throws RemoteException, NotBoundException
   {
      // Use an actual, online DiscoveredRemotingManager looked up in RMI if available.
      // Attempt to look it up if it has never been looked up before or is offline.
      if (discoveredManager != null)
      {
         return discoveredManager;
      }

      DiscoveredRemotingManager discoveredManager = null;

      try
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.proxy_discovered_manager.lookup", bindName, remoteHost, remotePort));
         }

         discoveredManager = RegistryUtils.discoverRemotingManager(remoteHost, remotePort, clientSocketFactory);
      }
      catch (RemoteException e)
      {
         if (log.isDebugEnabled())
         {
            log.debug(
                  OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.lookup.exception", bindName, remoteHost, remotePort),
                  e);
         }

         throw e;
      }

      if (discoveredManager == null)
      {
         throw new NotBoundException(OenRemoteI18n.get("oen.remote.err.proxy_discovered_manager.discovered_not_found", bindName,
               remoteHost, remotePort));
      }

      return discoveredManager;
   }

   @Override
   public String toString()
   {
      return "ProxyDiscoveredRemotingManager [bindName=" + bindName + ", discoveredManager=" + discoveredManager + "]";
   }

}
