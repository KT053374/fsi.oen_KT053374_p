package com.cerner.fsi.oen.remote;

import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.server.RMIClientSocketFactory;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;
import com.cerner.fsi.oen.remote.i18n.OenRemoteI18n;

public class OfflineRemoteDiscoveryRegistry implements DiscoveryRegistry
{
   private static final Logger log = LoggerFactory.getLogger(OfflineRemoteDiscoveryRegistry.class);

   protected final RegistryInfoDirectory registryInfoDirectory;

   protected final Map<RemoteObjectKey, LocalRegistration> localRegistrations = new ConcurrentHashMap<RemoteObjectKey, LocalRegistration>();

   protected static final Pattern keyRegistryInfoPattern = Pattern.compile("oen_(?:\\{host:([A-Za-z0-9\\-\\.]+)\\})?\\{port:([0-9]+)\\}");

   private final ReentrantLock lock = new ReentrantLock();

   private final String remoteHost;

   private final int remotePort;

   private volatile RMIClientSocketFactory discoveredManagerClientSocketFactory;

   public OfflineRemoteDiscoveryRegistry(String remoteHost, int remotePort, RegistryInfoDirectory registryInfoDirectory)
   {
      this.remoteHost = remoteHost;
      this.remotePort = remotePort;
      this.registryInfoDirectory = registryInfoDirectory;
   }

   @Override
   public void registerObject(RemoteObjectKey key, Remote object) throws RemoteException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.register_object.registering", remoteHost, remotePort,
               key.toBindName()));
      }

      verifyKeyType(key);

      final RegistryInfo keyRegistryInfo = parseRegistryInfoFromKey(key);
      if (keyRegistryInfo == null)
      {
         throw new RemoteException(OenRemoteI18n.get("oen.remote.err.offline_discovery_registry.invalid_key_name", remoteHost,
               remotePort, key.name));
      }

      lock.lock();
      try
      {
         // May replace an existing registration.
         final LocalRegistration existingRegistration = localRegistrations.get(key);

         if (log.isTraceEnabled())
         {
            log.trace("[key = " + key + "]");
            log.trace("[keyRegistryInfo = " + keyRegistryInfo + "]");
            log.trace("[existingRegistration = " + existingRegistration + "]");
         }

         if (existingRegistration != null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.register_object.exists", remoteHost, remotePort,
                     key.toBindName()));
            }

            return;
         }

         final Collection<RegistryInfo> registryInfos = lookupRegistryInfos();

         if (registryInfos.contains(keyRegistryInfo))
         {
            // Add to local registrations.

            localRegistrations.put(key, new LocalRegistration(key, DEFAULT_REMOTE_PRIORITY, object));

            if (log.isTraceEnabled())
            {
               log.trace("[localRegistrations = " + localRegistrations + "]");
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.register_object.registered", remoteHost,
                     remotePort, key.toBindName()));
            }

            return;
         }

         // Only objects found in the Registry Info directory can be registered.
         throw new RemoteException(OenRemoteI18n.get(
               "oen.remote.err.offline_discovery_registry.register_object.cannot_register_not_found", remoteHost, remotePort, key,
               registryInfos));
      }
      finally
      {
         lock.unlock();
      }
   }

   private static RegistryInfo parseRegistryInfoFromKey(RemoteObjectKey key) throws RemoteException
   {
      Matcher matcher = keyRegistryInfoPattern.matcher(key.name);

      if (!matcher.matches())
      {
         return null;
      }

      String host = matcher.groupCount() > 0 ? matcher.group(1) : null;
      int port = matcher.groupCount() > 1 ? Integer.parseInt(matcher.group(2)) : -1;

      return (host != null && port != -1) ? new RegistryInfo(host, port) : null;
   }

   private void verifyKeyType(RemoteObjectKey key) throws RemoteException
   {
      if (!(DiscoveredRemotingManager.class.getName().equals(key.type)))
      {
         throw new RemoteException("key type " + key.type + " not valid for Discovery Registry.");
      }
   }

   @Override
   public void unregisterObject(RemoteObjectKey key) throws RemoteException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.unregister_object.unregistering", remoteHost,
               remotePort, key.toBindName()));
      }

      verifyKeyType(key);

      if (!localRegistrations.containsKey(key))
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.unregister_object.not_found", remoteHost,
                  remotePort, key.toBindName()));
         }

         return;
      }

      localRegistrations.remove(key);

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.unregister_object.unregistered", remoteHost,
               remotePort, key.toBindName()));
      }
   }

   @Override
   public RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException, NotBoundException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.retrieve_object.retrieving", remoteHost, remotePort,
               key.toBindName()));
      }

      if (log.isTraceEnabled())
      {
         log.trace("[localRegistrations = " + localRegistrations + "]");
      }

      final RemoteRegistration registration;

      final LocalRegistration localRegistration = localRegistrations.get(key);
      if (localRegistration != null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.retrieve_object.local_found", remoteHost,
                  remotePort, key.toBindName()));
         }

         registration = new RemoteRegistrationImpl(localRegistration.object);
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.retrieve_object.local_not_found", remoteHost,
                  remotePort, key.toBindName()));
         }

         final RegistryInfo keyRegistryInfo = parseRegistryInfoFromKey(key);

         // Registration is not local; simulate a remote lookup from a remote Discovery Registry by
         // attempting to lookup the Discovered Manager from its origin Remoting Manager remote
         // registry rather than a true Discovery Registry.
         Collection<RegistryInfo> registryInfos = registryInfoDirectory.lookupRegistryInfo(DiscoveredRemotingManager.class);
         registryInfos.addAll(registryInfoDirectory.lookupRegistryInfo(SelfDiscoveredRemotingManager.class));

         if (log.isTraceEnabled())
         {
            log.trace("[registryInfos = " + registryInfos + "]");
         }

         if (!registryInfos.contains(keyRegistryInfo))
         {
            throw new NotBoundException(OenRemoteI18n.get("oen.remote.err.offline_discovery_registry.retrieve_object.not_found",
                  remoteHost, remotePort, key.toBindName(), keyRegistryInfo.host, keyRegistryInfo.host, registryInfos));
         }

         // Confirmed registry info can be found in the directory. Try to retrieve the Discovered
         // Manager remote object.
         DiscoveredRemotingManager discoveredRemotingManager;
         try
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.retrieve_object.remote_retrieving", remoteHost,
                     remotePort, key.toBindName(), keyRegistryInfo.host, keyRegistryInfo.port));
            }

            discoveredRemotingManager = RegistryUtils.discoverRemotingManager(keyRegistryInfo.host, keyRegistryInfo.port);

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.retrieve_object.remote_retrieved", remoteHost,
                     remotePort, key.toBindName(), keyRegistryInfo.host, keyRegistryInfo.host, discoveredRemotingManager));
            }
         }
         catch (RemoteException e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenRemoteI18n.get("oen.remote.err.offline_discovery_registry.retrieve_object.remote_retrieve.exception",
                     remoteHost, remotePort, key.toBindName(), keyRegistryInfo.host, keyRegistryInfo.host), e);
            }

            throw e;
         }

         registration = new RemoteRegistrationImpl(discoveredRemotingManager);
      }

      if (log.isTraceEnabled())
      {
         log.trace("[registration = " + registration + "]");
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.retrieve_object.retrieved", remoteHost, remotePort,
               key.toBindName()));
      }

      return registration;
   }

   @Override
   public void refresh()
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.refresh.refreshing", remoteHost, remotePort));
      }

      localRegistrations.clear();

      Collection<RegistryInfo> registryInfos = lookupRegistryInfos();

      if (log.isTraceEnabled())
      {
         log.trace("[registryInfos = " + registryInfos + "]");
      }

      for (RegistryInfo registryInfo : registryInfos)
      {
         ProxyDiscoveredRemotingManager proxyDiscoveredManager = new ProxyDiscoveredRemotingManager(registryInfo.host,
               registryInfo.port, discoveredManagerClientSocketFactory);

         if (log.isTraceEnabled())
         {
            log.trace("[proxyDiscoveredManager = " + proxyDiscoveredManager + "]");
         }

         String bindName = proxyDiscoveredManager.getBindName();

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.refresh.remote_retrieving", remoteHost, remotePort,
                  registryInfo.host, registryInfo.port));
         }

         proxyDiscoveredManager.refresh();

         try
         {
            if (proxyDiscoveredManager.isOnline())
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.refresh.remote_retrieved_registering",
                        remoteHost, remotePort, registryInfo.host, registryInfo.port, bindName));
               }
            }
            else
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.refresh.remote_not_retrieved_registering",
                        remoteHost, remotePort, registryInfo.host, registryInfo.port, bindName));
               }
            }

            registerObject(new RemoteObjectKey(bindName), proxyDiscoveredManager);
         }
         catch (RemoteException e)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.err.offline_discovery_registry.refresh.remote_retrieve_register.exception",
                     remoteHost, remotePort, registryInfo.host, registryInfo.port), e);
            }
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.offline_discovery_registry.refresh.refreshed", remoteHost, remotePort));
      }
   }

   @Override
   public Set<LocalRegistration> getLocalRegistrations()
   {
      return Collections.unmodifiableSet(new HashSet<LocalRegistration>(localRegistrations.values()));
   }

   @Override
   public void clearLocalRegistrations() throws RemoteException
   {
      localRegistrations.clear();
   }

   private Collection<RegistryInfo> lookupRegistryInfos()
   {
      // Add to a hash set to enforce uniqueness.
      Set<RegistryInfo> registryInfos = new HashSet<RegistryInfo>(
            registryInfoDirectory.lookupRegistryInfo(DiscoveredRemotingManager.class));

      if (log.isTraceEnabled())
      {
         log.trace("[registryInfos = " + registryInfos + "]");
      }

      Collection<RegistryInfo> selfRegistryInfos = registryInfoDirectory.lookupRegistryInfo(SelfDiscoveredRemotingManager.class);

      if (log.isTraceEnabled())
      {
         log.trace("[selfRegistryInfos = " + selfRegistryInfos + "]");
      }

      // Add self to the set.
      registryInfos.addAll(selfRegistryInfos);

      return registryInfos;
   }

   @Override
   public String getLocalRemoteHost() throws RemoteException
   {
      return remoteHost;
   }

   @Override
   public int getLocalRemotePort() throws RemoteException
   {
      return remotePort;
   }

   public void setDiscoveredManagerClientSocketFactory(RMIClientSocketFactory discoveredManagerClientSocketFactory)
   {
      this.discoveredManagerClientSocketFactory = discoveredManagerClientSocketFactory;
   }
}
