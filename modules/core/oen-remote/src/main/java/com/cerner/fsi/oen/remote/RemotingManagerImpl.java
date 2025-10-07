package com.cerner.fsi.oen.remote;

import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.locks.Condition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.net.NetUtils;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.remote.ProxyRemoteDiscoveryRegistry.DiscoveryRegistryListener;
import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;
import com.cerner.fsi.oen.remote.RemotingManagerImpl.RemotingManagerDiscoveryRequestProcessor.DiscoveryRequest;
import com.cerner.fsi.oen.remote.RemotingManagerImpl.RemotingManagerDiscoveryRequestProcessor.DiscoveryRequest.DiscoveryRequestType;
import com.cerner.fsi.oen.remote.i18n.OenRemoteI18n;

public class RemotingManagerImpl extends RemoteRegistryImpl implements RemotingManager
{
   private static final Logger log = LoggerFactory.getLogger(RemotingManager.class);

   private enum RemotingManagerState
   {
      DISCONNECTED,
      CONNECTING,
      CONNECTED
   }

   private volatile RemotingManagerState state = RemotingManagerState.DISCONNECTED;

   private final Condition connectingCompleteCondition;

   protected volatile SelfDiscoveredRemotingManagerImpl selfDiscoveredRemotingManager;

   protected volatile RemoteObjectKey selfDiscoveredRemotingManagerRemoteObjectKey;

   protected volatile DiscoveryRegistryFactory discoveryRegistryFactory;

   protected volatile DiscoveryRegistry discoveryRegistry;

   protected final Map<RemoteObjectKey, RemoteObjectLookupEntry> remoteObjectLookup = new HashMap<RemoteObjectKey, RemoteObjectLookupEntry>();

   protected final Map<String, DiscoveredRemotingManager> discoveredRemotingManagers = Collections.synchronizedMap(new HashMap<String, DiscoveredRemotingManager>());

   protected volatile boolean staleDiscoveries;

   private volatile Boolean isHostingDiscoveryRegistry = null;

   private volatile RegistryInfoLookup<SelfDiscoveredRemotingManager> selfRegistryInfoLookup;

   protected volatile RemotingManagerDiscoveryRequestProcessor remoteDiscoveryRequestProcessor;

   public RemotingManagerImpl()
   {
      connectingCompleteCondition = remoteLock.writeLock().newCondition();
   }

   @Override
   public boolean connect() throws RemoteException
   {
      remoteLock.writeLock().lock();
      try
      {
         if (isConnecting())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenRemoteI18n.get("oen.remote.err.connect.already_connecting"));
            }

            try
            {
               pauseUntilConnectingComplete(-1);
            }
            catch (InterruptedException e)
            {
               Thread.currentThread().interrupt();
               return false;
            }
         }

         if (isConnected())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenRemoteI18n.get("oen.remote.err.connect.already_connected", localRemotePort));
            }

            return true;
         }

         state = RemotingManagerState.CONNECTING;

         if (log.isTraceEnabled())
         {
            log.trace("[state = " + state + "]");
         }

         remoteDiscoveryRequestProcessor = new RemotingManagerDiscoveryRequestProcessor(this);

         // If a local registry exists then proxy this remoting manager (self) with the discovered
         // interface other remoting managers will use to communicate with it after discovering.
         if (getLocalRegistry() != null)
         {
            selfDiscoveredRemotingManager = new SelfDiscoveredRemotingManagerImpl(this);

            if (log.isTraceEnabled())
            {
               log.trace(OenRemoteI18n.get("oen.remote.connect.binding_local_registry", getBindName(), localRemotePort));
            }

            try
            {
               if (log.isTraceEnabled())
               {
                  log.trace("[selfDiscoveredRemotingManager = " + selfDiscoveredRemotingManager + "]");
                  log.trace("[localRemotePort = " + localRemotePort + "]");
               }

               UnicastRemoteObject.exportObject(selfDiscoveredRemotingManager, localRemotePort);
               getLocalRegistry().rebind(getBindName(), selfDiscoveredRemotingManager);

               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.connect.bound_local_registry", getBindName(), localRemotePort));
               }
            }
            catch (RemoteException e)
            {
               if (log.isErrorEnabled())
               {
                  log.error(
                        OenRemoteI18n.get("oen.remote.err.connect.bind_local_registry.exception", getBindName(), localRemotePort),
                        e);
               }

               disconnect();
               connectingCompleteCondition.signalAll();
               throw e;
            }
         }
         else
         {
            if (log.isTraceEnabled())
            {
               log.trace("No local registry to bind.");
            }

            if (localRemotePort >= 0)
            {
               throw new IllegalStateException("Local remote port is set to " + localRemotePort
                     + "; local RMI registry expected to be set as well.");
            }
         }
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }

      try
      {
         String discoveryRegistryRemoteHost = discoveryRegistryFactory.getRemoteHost();
         int discoveryRegistryRemotePort = discoveryRegistryFactory.getRemotePort();

         DiscoveryRegistry discoveryRegistry = refreshDiscoveryRegistry(discoveryRegistryRemoteHost, discoveryRegistryRemotePort);
         if (discoveryRegistry == null)
         {
            if (log.isTraceEnabled())
            {
               log.trace("Discovery Registry not created or looked up.");
            }

            disconnect();
            return false;
         }

         discoverRemotingManagers(discoveryRegistry);
         publish();
      }
      catch (RuntimeException e)
      {
         throw new RemoteException(e.getMessage(), e);
      }
      catch (RemoteException e)
      {
         disconnect();
         throw e;
      }
      finally
      {
         remoteLock.writeLock().lock();
         try
         {
            // May have been disconnected, but if still connecting, move to completed connected
            // state.
            if (RemotingManagerState.CONNECTING.equals(state))
            {
               state = RemotingManagerState.CONNECTED;

               if (log.isTraceEnabled())
               {
                  log.trace("[state = " + state + "]");
               }
            }

            connectingCompleteCondition.signalAll();
         }
         finally
         {
            remoteLock.writeLock().unlock();
         }
      }

      return true;
   }

   @Override
   public void disconnect()
   {
      remoteLock.readLock().lock();
      try
      {
         if (!isActive())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenRemoteI18n.get("oen.remote.err.disconnect.already_disconnected", localRemotePort));
            }

            return;
         }

         DiscoveredRemotingManager selfDiscoveredRemotingManager = this.selfDiscoveredRemotingManager;
         DiscoveryRegistry discoveryRegistry = this.discoveryRegistry;

         if (selfDiscoveredRemotingManager != null)
         {
            if (discoveryRegistry != null)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.disconnect.unregistering_from_discovery", getBindName(), localRemotePort,
                        getDiscoveryRemoteHost(), getDiscoveryRemotePort()));
               }

               try
               {
                  // Unregister self from the discovery registry to prevent new discoveries of this
                  // manager.
                  discoveryRegistry.unregisterObject(getRemoteObjectKey());

                  if (log.isDebugEnabled())
                  {
                     log.debug(OenRemoteI18n.get("oen.remote.disconnect.unregistered_from_discovery", getBindName(),
                           localRemotePort, getDiscoveryRemoteHost(), getDiscoveryRemotePort()));
                  }
               }
               catch (RemoteException e)
               {
                  if (log.isWarnEnabled())
                  {
                     log.warn(OenRemoteI18n.get("oen.remote.err.disconnect.unregister_from_discovery.exception", getBindName(),
                           localRemotePort, getDiscoveryRemoteHost(), getDiscoveryRemotePort()), e);
                  }
               }
            }

            // First unpublish while holding the read lock. Removing a manager is guaranteed to
            // complete before returning from the RMI call, so after unregistering from the
            // discovery registry and unpublishing self from other managers, we are safe to
            // unpublish a second time while holding the write lock to catch any spurious adds that
            // occur.
            unpublish();
         }
      }
      finally
      {
         remoteLock.readLock().unlock();
      }

      remoteLock.writeLock().lock();
      try
      {
         if (!isActive())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenRemoteI18n.get("oen.remote.err.disconnect.already_disconnected", localRemotePort));
            }

            return;
         }

         if (discoveryRegistry instanceof ProxyRemoteDiscoveryRegistry)
         {
            ((ProxyRemoteDiscoveryRegistry) discoveryRegistry).clearListeners();
         }

         if (localRegistry != null)
         {
            // Unpublish again while holding the write lock (is safe to do so at this point) to
            // remove any managers that could have been added while switching from the read to the
            // write lock.
            unpublish();

            // Unbind self from the local RMI registry.
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.disconnect.unbinding_local_registry", getBindName(), localRemotePort));
            }

            try
            {
               UnicastRemoteObject.unexportObject(selfDiscoveredRemotingManager, true);

               if (!isHostingDiscoveryRegistry())
               {
                  getLocalRegistry().unbind(getBindName());
               }

               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.disconnect.unbound_local_registry", getBindName(), localRemotePort));
               }
            }
            catch (RemoteException e)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.err.disconnect.unbind_local_registry.exception", getBindName(),
                        localRemotePort), e);
               }
            }
            catch (NotBoundException e)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.err.disconnect.unbind_local_registry.exception", getBindName(),
                        localRemotePort), e);
               }
            }
         }

         clearLocalRegistrations();

         if (discoveryRegistry instanceof LocalDiscoveryRegistry)
         {
            ((LocalDiscoveryRegistry) discoveryRegistry).destroy();
         }
      }
      finally
      {
         remoteDiscoveryRequestProcessor = null;

         selfDiscoveredRemotingManager = null;
         selfDiscoveredRemotingManagerRemoteObjectKey = null;
         discoveryRegistry = null;

         remoteObjectLookup.clear();
         discoveredRemotingManagers.clear();

         state = RemotingManagerState.DISCONNECTED;

         if (log.isTraceEnabled())
         {
            log.trace("[state = " + state + "]");
         }

         remoteLock.writeLock().unlock();
      }
   }

   protected DiscoveryRegistry refreshDiscoveryRegistry(String discoveryRegistryRemoteHost, int discoveryRegistryRemotePort)
         throws RemoteException
   {
      final DiscoveryRegistry discoveryRegistry;
      final DiscoveredRemotingManager selfDiscoveredRemotingManager;

      remoteLock.writeLock().lock();
      try
      {
         selfDiscoveredRemotingManager = this.selfDiscoveredRemotingManager;

         if (log.isTraceEnabled())
         {
            log.trace("[selfDiscoveredRemotingManager = " + selfDiscoveredRemotingManager + "]");
            log.trace("[discoveryRemoteHost = " + discoveryRegistryRemoteHost + ", discoveryRemotePort = "
                  + discoveryRegistryRemotePort + "]");
         }

         final boolean hostingDiscoveryRegistry = isHostingDiscoveryRegistry();

         // If hosting the discovery registry, refreshing entails creating a new local discovery
         // registry.
         if (hostingDiscoveryRegistry)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.refresh_discovery_registry.is_hosting_discovery_registry", getBindName(),
                     discoveryRegistryRemoteHost, discoveryRegistryRemotePort));
            }

            // Destroy the existing local discovery registry if it exists.
            if (this.discoveryRegistry instanceof LocalDiscoveryRegistry)
            {
               ((LocalDiscoveryRegistry) this.discoveryRegistry).destroy();
            }

            // Create a new local discovery registry.
            discoveryRegistry = discoveryRegistryFactory.create(discoveryRegistryRemoteHost, discoveryRegistryRemotePort);
            this.discoveryRegistry = discoveryRegistry;
         }
         // Otherwise there is no local discovery registry and a remote one must be looked up.
         else
         {
            if (this.discoveryRegistry == null)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.refresh_discovery_registry.not_hosting_discovery_registry.new",
                        getBindName(), discoveryRegistryRemoteHost, discoveryRegistryRemotePort));
               }

               // Lookup the remote discovery registry using a proxy.
               discoveryRegistry = discoveryRegistryFactory.lookup(discoveryRegistryRemoteHost, discoveryRegistryRemotePort);

               // Attach a listener to refresh discovered managers when the remote discovery
               // registry goes online.
               ((ProxyRemoteDiscoveryRegistry) discoveryRegistry).addListener(new DiscoveryRegistryListener()
               {
                  public void notifyOnline(DiscoveryRegistry discoveryRegistry) throws RemoteException
                  {
                     if (log.isTraceEnabled())
                     {
                        log.trace("Notifying Remoting Manager listener for Discovery Registry online.");
                     }

                     staleDiscoveries = true;

                     if (log.isTraceEnabled())
                     {
                        log.trace("[staleDiscoveries = true]");
                     }
                  }
               });

               this.discoveryRegistry = discoveryRegistry;
            }
            else
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.refresh_discovery_registry.not_hosting_discovery_registry.existing",
                        getBindName(), discoveryRegistryRemoteHost, discoveryRegistryRemotePort));
               }

               discoveryRegistry = this.discoveryRegistry;
               ((ProxyRemoteDiscoveryRegistry) discoveryRegistry).setLocalRemoteHost(discoveryRegistryRemoteHost);
               ((ProxyRemoteDiscoveryRegistry) discoveryRegistry).setLocalRemotePort(discoveryRegistryRemotePort);
            }
         }

         remoteLock.readLock().lock();
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }

      try
      {
         discoveryRegistry.refresh();

         if (discoveryRegistry instanceof ProxyRemoteDiscoveryRegistry)
         {
            // Check online.
            final boolean online = ((ProxyRemoteDiscoveryRegistry) discoveryRegistry).isOnline();

            if (online)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.refresh_discovery_registry.not_hosting_discovery_registry.online",
                        getBindName(), getDiscoveryRemoteHost(), getDiscoveryRemotePort()));
               }
            }
            else
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.refresh_discovery_registry.not_hosting_discovery_registry.offline",
                        getBindName(), getDiscoveryRemoteHost(), getDiscoveryRemotePort()));
               }
            }
         }

         // Register self to the discovery registry.
         if (discoveryRegistry != null && selfDiscoveredRemotingManager != null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.refresh_discovery_registry.registering_to_discovery", getBindName(),
                     localRemotePort, getDiscoveryRemoteHost(), getDiscoveryRemotePort()));
            }

            // Ensure self is registered to the Registry Info Directory (at least in process
            // memory for this ClassLoader).
            discoveryRegistryFactory.getRegistryInfoDirectory().registerRegistryInfoLookup(getSelfRegistryInfoLookup());

            try
            {
               discoveryRegistry.registerObject(getRemoteObjectKey(), selfDiscoveredRemotingManager);

               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.refresh_discovery_registry.registered_to_discovery", getBindName(),
                        localRemotePort, getDiscoveryRemoteHost(), getDiscoveryRemotePort()));
               }
            }
            catch (RemoteException e)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenRemoteI18n.get("oen.remote.err.refresh_discovery_registry.register_to_discovery.exception",
                        getBindName(), localRemotePort, getDiscoveryRemoteHost(), getDiscoveryRemotePort()), e);
               }

               throw e;
            }
         }
      }
      finally
      {
         remoteLock.readLock().unlock();
      }

      return discoveryRegistry;
   }

   private void discoverRemotingManagers(DiscoveryRegistry discoveryRegistry) throws RemoteException
   {
      if (discoveryRegistry == null)
      {
         if (log.isTraceEnabled())
         {
            log.trace("Discovery Registry is null; cannot discover.");
         }

         return;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.discover_remoting_managers.discovering", getBindName(), getDiscoveryRemoteHost(),
               getDiscoveryRemotePort()));
      }

      final Set<DiscoveredRegistrationSet> discoveredRegistrationSets = new LinkedHashSet<DiscoveredRegistrationSet>();

      // Use read lock to avoid this manager and another manager attempting to communicate
      // with each other over RMI at the same time while both holding write locks and
      // deadlocking.
      // Some discovered managers may have been spuriously added while the write lock was
      // released after this remoting manager was bound and refreshed in the discovery registry
      // and they will be re-discovered now.
      // Additional discovered managers will queue up to be added while read lock is held and
      // finally added once released.
      remoteLock.readLock().lock();
      try
      {
         if (!isActive())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenRemoteI18n.get("oen.remote.err.not_connected"));
            }

            return;
         }

         final Set<LocalRegistration> localRegistrations = discoveryRegistry.getLocalRegistrations();

         if (log.isTraceEnabled())
         {
            log.trace("[localRegistrations = " + localRegistrations + "]");
         }

         for (LocalRegistration localRegistration : localRegistrations)
         {
            if (log.isTraceEnabled())
            {
               log.trace("[localRegistration = " + localRegistration + "]");
            }

            if (!DiscoveredRemotingManager.class.getName().equals(localRegistration.type))
            {
               if (log.isTraceEnabled())
               {
                  log.trace("localRegistration.type is " + localRegistration.type + " not "
                        + DiscoveredRemotingManager.class.getName() + "; skipping.");
               }

               continue;
            }

            final DiscoveredRemotingManager discovered;
            final String discoveredBindName = localRegistration.toBindName();

            // Do not discover self here.
            if (getBindName().equals(discoveredBindName))
            {
               if (log.isTraceEnabled())
               {
                  log.trace("Skipping self: " + discoveredBindName + ".");
               }

               continue;
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.discover_remoting_managers.discovering_manager", getBindName(),
                     discoveredBindName, getDiscoveryRemoteHost(), getDiscoveryRemotePort()));
            }

            try
            {
               RemoteRegistration remoteRegistration = discoveryRegistry.retrieveObject(localRegistration);
               discovered = remoteRegistration != null ? (DiscoveredRemotingManager) remoteRegistration.getRegisteredObject()
                     : null;

               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.discover_remoting_managers.discovered_manager", getBindName(),
                        discoveredBindName, getDiscoveryRemoteHost(), getDiscoveryRemotePort()));
               }
            }
            catch (NotBoundException e)
            {
               if (log.isWarnEnabled())
               {
                  log.warn(OenRemoteI18n.get("oen.remote.err.discover_remoting_managers.discover_manager.exception", getBindName(),
                        discoveredBindName, getDiscoveryRemoteHost(), getDiscoveryRemotePort()), e);
               }

               continue;
            }
            catch (RemoteException e)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenRemoteI18n.get("oen.remote.err.discover_remoting_managers.discover_manager.exception",
                        getBindName(), discoveredBindName, getDiscoveryRemoteHost(), getDiscoveryRemotePort()), e);
               }

               continue;
            }

            if (log.isTraceEnabled())
            {
               log.trace("[discoveredBindName = " + discoveredBindName + "]");
               log.trace("[discovered = " + discovered + "]");
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.discover_remoting_managers.retrieving_local_registrations", getBindName(),
                     discoveredBindName));
            }

            // Make a remote call to get the local registrations of the discovered manager.
            Set<LocalRegistration> discoveredLocalRegistrations;
            try
            {
               discoveredLocalRegistrations = discovered.getLocalRegistrations();

               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.discover_remoting_managers.retrieved_local_registrations", getBindName(),
                        discoveredBindName, discoveredLocalRegistrations));
               }
            }
            catch (RemoteException e)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.err.discover_remoting_managers.retrieve_local_registrations.exception",
                        getBindName(), discoveredBindName), e);
               }

               continue;
            }

            discoveredRegistrationSets.add(new DiscoveredRegistrationSet(discovered, discoveredBindName,
                  discoveredLocalRegistrations));

            if (log.isTraceEnabled())
            {
               log.trace("[discoveredRegistrationSets = " + discoveredRegistrationSets + "]");
            }
         }
      }
      finally
      {
         remoteLock.readLock().unlock();
      }

      if (log.isTraceEnabled())
      {
         log.trace("Adding the following discovered managers / registration sets: " + discoveredRegistrationSets + ".");
      }

      for (DiscoveredRegistrationSet discoveredRegistrationSet : discoveredRegistrationSets)
      {
         if (log.isTraceEnabled())
         {
            log.trace("Adding discovered manager / registration set: " + discoveredRegistrationSet + ".");
         }

         remoteDiscoveryRequestProcessor.submitDiscoveryRequests(new DiscoveryRequest(DiscoveryRequestType.ADD_MANAGER,
               discoveredRegistrationSet));
      }

      // Wait for all discovery requests to process.
      remoteDiscoveryRequestProcessor.processDiscoveryRequests();

      remoteLock.writeLock().lock();
      try
      {
         // Add self as a discovered remoting manager interface to facilitate searching through all
         // remote manager interfaces equally.
         addDiscoveredRemotingManager(selfDiscoveredRemotingManager, getBindName(), getLocalRegistrations());

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.discover_remoting_managers.discovered", getBindName(),
                  getDiscoveryRemoteHost(), getDiscoveryRemotePort(), discoveredRemotingManagers));
         }

         staleDiscoveries = false;

         if (log.isTraceEnabled())
         {
            log.trace("[staleDiscoveries = false]");
         }
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }
   }

   private void publish() throws RemoteException
   {
      remoteLock.readLock().lock();
      try
      {
         if (!isActive())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenRemoteI18n.get("oen.remote.err.not_connected"));
            }

            return;
         }

         // Prevent services without a local RMI registry from attempting to publish.
         if (getLocalRegistry() == null)
         {
            if (log.isTraceEnabled())
            {
               log.trace("No local RMI registry; will not publish.");
            }

            return;
         }

         final String remotingManagerBindName = getBindName();

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.connect.publishing", remotingManagerBindName, getDiscoveryRemoteHost(),
                  getDiscoveryRemotePort()));
         }

         final Set<Entry<String, DiscoveredRemotingManager>> discoveredRemotingManagers = this.discoveredRemotingManagers.entrySet();
         final Collection<String> publishedToDiscovered = new LinkedList<String>();

         // Publish this remote manager to discovered remoting manager interfaces.
         for (Entry<String, DiscoveredRemotingManager> discoveredEntry : discoveredRemotingManagers)
         {
            String discoveredBindName = discoveredEntry.getKey();
            DiscoveredRemotingManager discovered = discoveredEntry.getValue();

            if (log.isTraceEnabled())
            {
               log.trace("[discovered = " + discovered + "]");
            }

            // Do not publish to self.
            if (getBindName().equals(discoveredBindName))
            {
               if (log.isTraceEnabled())
               {
                  log.trace("Skipping self: " + discoveredBindName + ".");
               }

               continue;
            }

            try
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.connect.publishing_to_discovered", remotingManagerBindName,
                        discoveredBindName));
               }

               // Publish over RMI this remoting manager to the current discovered manager's own
               // discovery list.
               discovered.addDiscoveredRemotingManager(selfDiscoveredRemotingManager, remotingManagerBindName,
                     getLocalRegistrations());
               publishedToDiscovered.add(discoveredBindName);
            }
            catch (RemoteException re)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenRemoteI18n.get("oen.remote.err.connect.publish.exception", remotingManagerBindName,
                        discoveredBindName, getDiscoveryRemoteHost(), getDiscoveryRemotePort()), re);
               }
            }
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.connect.published", remotingManagerBindName, getDiscoveryRemoteHost(),
                  getDiscoveryRemotePort(), publishedToDiscovered));
         }
      }
      finally
      {
         remoteLock.readLock().unlock();
      }
   }

   private void unpublish()
   {
      if (selfDiscoveredRemotingManager == null)
      {
         return;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.disconnect.unpublishing", getBindName(), getDiscoveryRemoteHost(),
               getDiscoveryRemotePort()));
      }

      if (log.isTraceEnabled())
      {
         log.trace("[discoveredRemotingManagers = " + discoveredRemotingManagers + "]");
      }

      final Set<Entry<String, DiscoveredRemotingManager>> discoveredRemotingManagers = this.discoveredRemotingManagers.entrySet();
      final Collection<String> unpublishedFromDiscovered = new LinkedList<String>();

      for (Entry<String, DiscoveredRemotingManager> discoveredEntry : discoveredRemotingManagers)
      {
         String discoveredBindName = discoveredEntry.getKey();
         DiscoveredRemotingManager discovered = discoveredEntry.getValue();

         if (log.isTraceEnabled())
         {
            log.trace("[discovered = " + discovered + "]");
         }

         // Do not unpublish from self here.
         if (getBindName().equals(discoveredBindName))
         {
            if (log.isTraceEnabled())
            {
               log.trace("Skipping self: " + discoveredBindName + ".");
            }

            continue;
         }

         try
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.disconnect.unpublishing_from_discovered", getBindName(), discoveredBindName));
            }

            // Unpublish over RMI this remoting manager from the current discovered manager's own
            // discovery list.
            discovered.removeDiscoveredRemotingManager(getBindName(), getLocalRegistrations());
            unpublishedFromDiscovered.add(discoveredBindName);

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.disconnect.unpublished_from_discovered", getBindName(), discoveredBindName));
            }
         }
         catch (RemoteException re)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenRemoteI18n.get("oen.remote.err.disconnect.unpublish_from_discovered.exception", getBindName(),
                     discoveredBindName, getDiscoveryRemoteHost(), getDiscoveryRemotePort()), re);
            }
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.disconnect.unpublished", getBindName(), getDiscoveryRemoteHost(),
               getDiscoveryRemotePort(), unpublishedFromDiscovered));
      }
   }

   @Override
   public void registerObject(RemoteObjectKey key, Remote object, int remotePriority) throws RemoteException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.register_object.registering", getBindName(), key.toBindName(), remotePriority));
      }

      if (remotePriority < 1)
      {
         throw new IllegalArgumentException("Can only register object with a remote priority > 1, not " + remotePriority
               + "; key = " + key);
      }

      final Set<Entry<String, DiscoveredRemotingManager>> discoveredRemotingManagers;
      final Collection<String> registeredToDiscovered = new LinkedList<String>();

      if (!isConnected())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.err.not_connected"));
         }

         // Lazy connect attempt.
         if (!connect())
         {
            throw new RemoteException(OenRemoteI18n.get("oen.remote.err.not_connected"));
         }
      }

      remoteLock.writeLock().lock();
      try
      {
         if (!isConnected())
         {
            throw new RemoteException(OenRemoteI18n.get("oen.remote.err.not_connected"));
         }

         if (getLocalRegistry() == null)
         {
            throw new IllegalStateException("Cannot register objects without a local registry.");
         }

         registerLocalObject(key, object, remotePriority);

         // Register as a remote object to self.
         registerRemoteObject(key, remotePriority, getBindName());

         // Get a snapshot of the discovered managers at time of registering this remote object.
         discoveredRemotingManagers = this.discoveredRemotingManagers.entrySet();

         // Switch to read lock to avoid this manager and another manager attempting to communicate
         // with each other over RMI at the same time while both holding write locks and
         // deadlocking.
         // Additional discovered managers that are added while the read lock is held will get the
         // registered object as a local registration.
         remoteLock.readLock().lock();
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }

      if (log.isTraceEnabled())
      {
         log.trace("[discoveredRemotingManagers = " + discoveredRemotingManagers + "]");
      }

      try
      {
         for (Entry<String, DiscoveredRemotingManager> discoveredEntry : discoveredRemotingManagers)
         {
            String discoveredBindName = discoveredEntry.getKey();
            DiscoveredRemotingManager discovered = discoveredEntry.getValue();

            if (selfDiscoveredRemotingManager != discovered)
            {
               if (log.isTraceEnabled())
               {
                  log.trace("[discoveredBindName = " + discoveredBindName + "]");
                  log.trace("[discovered = " + discovered + "]");
               }

               try
               {
                  if (log.isDebugEnabled())
                  {
                     log.debug(OenRemoteI18n.get("oen.remote.register_object.registering_to_discovered", getBindName(),
                           key.toBindName(), remotePriority, discoveredBindName));
                  }

                  // Register over RMI this remote object to the current discovered manager's remote
                  // object lookup.
                  discovered.registerRemoteObject(key, getBindName(), remotePriority);
                  registeredToDiscovered.add(discoveredBindName);

                  if (log.isDebugEnabled())
                  {
                     log.debug(OenRemoteI18n.get("oen.remote.register_object.registered_to_discovered", getBindName(),
                           key.toBindName(), remotePriority, discoveredBindName));
                  }
               }
               catch (RemoteException e)
               {
                  if (log.isErrorEnabled())
                  {
                     log.error(OenRemoteI18n.get("oen.remote.err.register_object.register_to_discovered.exception",
                           key.toBindName(), remotePriority, discoveredBindName), e);
                  }

                  // Do not throw; keep trying other discovered managers.
               }
            }
         }
      }
      finally
      {
         remoteLock.readLock().unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.register_object.registered", getBindName(), key.toBindName(), remotePriority,
               registeredToDiscovered));
      }
   }

   @Override
   public void unregisterObject(RemoteObjectKey key) throws RemoteException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.unregister_object.unregistering", getBindName(), key.toBindName()));
      }

      final Collection<String> unregisteredFromDiscovered = new LinkedList<String>();
      final LocalRegistration localRegistration;

      remoteLock.readLock().lock();
      try
      {
         if (!isConnected())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.err.not_connected"));
            }

            // The remoting manager has been disconnected so objects are already unregistered.
            return;
         }

         if (getLocalRegistry() == null)
         {
            throw new IllegalStateException("Cannot register objects without a local registry.");
         }

         localRegistration = localRegistrations.get(key);
         if (localRegistration == null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.unregister_object.not_found", getBindName(), key.toBindName()));
            }
         }
         else
         {
            final Set<Entry<String, DiscoveredRemotingManager>> discoveredRemotingManagers = this.discoveredRemotingManagers.entrySet();

            if (log.isTraceEnabled())
            {
               log.trace("[discoveredRemotingManagers = " + discoveredRemotingManagers + "]");
            }

            for (Entry<String, DiscoveredRemotingManager> discoveredEntry : discoveredRemotingManagers)
            {
               String discoveredBindName = discoveredEntry.getKey();
               DiscoveredRemotingManager discovered = discoveredEntry.getValue();

               if (selfDiscoveredRemotingManager != discovered)
               {
                  if (log.isTraceEnabled())
                  {
                     log.trace("[discoveredBindName = " + discoveredBindName + "]");
                     log.trace("[discovered = " + discovered + "]");
                  }

                  if (log.isDebugEnabled())
                  {
                     log.debug(OenRemoteI18n.get("oen.remote.unregister_object.unregistering_from_discovered", getBindName(),
                           key.toBindName(), localRegistration.remotePriority, discoveredBindName));
                  }

                  try
                  {
                     // Unregister over RMI this remote object from the current discovered manager's
                     // remote object lookup.
                     discovered.unregisterRemoteObject(key, getBindName());
                     unregisteredFromDiscovered.add(discoveredBindName);

                     if (log.isDebugEnabled())
                     {
                        log.debug(OenRemoteI18n.get("oen.remote.unregister_object.unregistered_from_discovered", getBindName(),
                              key.toBindName(), localRegistration.remotePriority, discoveredBindName));
                     }
                  }
                  catch (RemoteException e)
                  {
                     if (log.isWarnEnabled())
                     {
                        log.warn(OenRemoteI18n.get("oen.remote.err.register_object.unregister_from_discovered.exception",
                              getBindName(), key.toBindName(), localRegistration.remotePriority, discoveredBindName), e);
                     }

                     // Do not throw; keep trying other discovered managers.
                  }
               }
            }
         }
      }
      finally
      {
         remoteLock.readLock().unlock();
      }

      remoteLock.writeLock().lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[key = " + key + "]");
            log.trace("[localRegistrations = " + localRegistrations + "]");
         }

         unregisterRemoteObject(key, getBindName());
         super.unregisterObject(key);
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }

      if (localRegistration != null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.unregister_object.unregistered", getBindName(), key.toBindName(),
                  localRegistration.remotePriority, unregisteredFromDiscovered));
         }
      }
   }

   private void registerRemoteObject(RemoteObjectKey key, int remotePriority, String discoveredBindName)
   {
      remoteLock.writeLock().lock();
      try
      {
         if (!isActive())
         {
            if (log.isErrorEnabled())
            {
               log.error(OenRemoteI18n.get("oen.remote.err.not_connected"));
            }

            return;
         }

         if (remotePriority < 1)
         {
            throw new IllegalArgumentException("remotePriority < 1");
         }

         if (log.isTraceEnabled())
         {
            log.trace("[remoteObjectLookup = " + remoteObjectLookup + "]");
         }

         int oldSize;

         RemoteObjectLookupEntry lookupEntry = remoteObjectLookup.get(key);

         String[] newBindNames;

         if (lookupEntry == null)
         {
            lookupEntry = new RemoteObjectLookupEntry();
            remoteObjectLookup.put(key, lookupEntry);

            newBindNames = new String[remotePriority];
            oldSize = 0;

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.register_remote_object.new", getBindName(), key.toBindName(),
                     remotePriority, discoveredBindName));
            }
         }
         else
         {
            // Flag the lookup entry as stale since it is being changed.
            lookupEntry.stale = true;

            oldSize = lookupEntry.discoveredBindNames.size();

            // Resize the array if the number of priority slots has grown.
            int newSize = Math.max(oldSize, remotePriority);
            newBindNames = new String[newSize];
            for (int i = 0; i < oldSize; i++)
            {
               newBindNames[i] = lookupEntry.discoveredBindNames.get(i);
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.register_remote_object.existing", getBindName(), key.toBindName(),
                     remotePriority, discoveredBindName, lookupEntry.discoveredBindNames));
            }
         }

         // Create null slots for non-contiguous priorities.
         for (int i = oldSize; i < remotePriority - 1; i++)
         {
            newBindNames[i] = null;
         }

         newBindNames[remotePriority - 1] = discoveredBindName;
         lookupEntry.discoveredBindNames = Arrays.asList(newBindNames);

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.register_remote_object.registered", getBindName(), key.toBindName(),
                  remotePriority, discoveredBindName, lookupEntry.discoveredBindNames));
         }

         if (log.isTraceEnabled())
         {
            log.trace("[remoteObjectLookup = " + remoteObjectLookup + "]");
         }
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }
   }

   private void unregisterRemoteObject(RemoteObjectKey key, String discoveredRemotingManagerBindName)
   {
      remoteLock.writeLock().lock();
      try
      {
         if (!isActive())
         {
            if (log.isTraceEnabled())
            {
               log.error(OenRemoteI18n.get("oen.remote.err.not_connected"));
            }

            return;
         }

         if (log.isTraceEnabled())
         {
            log.trace("[remoteObjectLookup = " + remoteObjectLookup + "]");
         }

         RemoteObjectLookupEntry lookupEntry = remoteObjectLookup.get(key);
         if (lookupEntry == null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.unregister_remote_object.not_found", getBindName(), key.toBindName(),
                     discoveredRemotingManagerBindName));
            }

            return;
         }

         // Flag the lookup entry as stale since it has changed.
         lookupEntry.stale = true;

         int remotePriority = 0;

         List<String> discoveredBindNames = lookupEntry.discoveredBindNames;

         // Remove the discovered remoting manager bind name from its priority slot for this object.
         for (int i = 0; i < discoveredBindNames.size(); i++)
         {
            if (discoveredRemotingManagerBindName.equals(discoveredBindNames.get(i)))
            {
               discoveredBindNames.set(i, null);
               remotePriority = i + 1;
               break;
            }
         }

         if (remotePriority > 0)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.unregister_remote_object.unregistered", getBindName(), key.toBindName(),
                     remotePriority, discoveredRemotingManagerBindName, discoveredBindNames));
            }
         }
         else
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.unregister_remote_object.not_found_to_discovered", getBindName(),
                     key.toBindName(), discoveredRemotingManagerBindName, discoveredBindNames));
            }
         }

         if (log.isTraceEnabled())
         {
            log.trace("[remoteObjectLookup = " + remoteObjectLookup + "]");
         }
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }
   }

   @Override
   public RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.retrieve_object.retrieving", getBindName(), key.toBindName()));
      }

      if (!isConnected())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.err.not_connected"));
         }

         if (log.isTraceEnabled())
         {
            log.trace("Attempting lazy connect.");
         }

         // Lazy connect attempt.
         if (!connect())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.err.not_connected"));
            }

            if (log.isTraceEnabled())
            {
               log.trace("Lazy connect failed; returning null.");
            }

            return null;
         }
      }

      final Registry localRegistry = this.getLocalRegistry();
      final DiscoveryRegistry discoveryRegistry = this.discoveryRegistry;

      // Potentially the discovered managers should be searched again preemptively to ensure
      // remoting managers for the highest priority objects are discovered.
      // If there is no local registry, the remoting manager will not receive refresh notifications
      // to know about higher priority objects in other discovered managers; search every time.
      // If there is a local registry, refresh notifications will mark the discoveries as stale so
      // search again when this occurs.
      if (localRegistry == null || staleDiscoveries)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.retrieve_object.stale_discoveries", getBindName(), key.toBindName()));
         }

         discoverRemotingManagers(discoveryRegistry);
      }

      RemoteSearchResult remoteSearchResult = searchDiscoveredRemotingManagers(key);

      if (remoteSearchResult == null && localRegistry != null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.retrieve_object.not_found_before_discover", getBindName(), key.toBindName()));
         }

         discoverRemotingManagers(discoveryRegistry);
         remoteSearchResult = searchDiscoveredRemotingManagers(key);
      }

      if (log.isTraceEnabled())
      {
         log.trace("[remoteSearchResult = " + remoteSearchResult + "]");
      }

      if (remoteSearchResult == null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.err.retrieve_object.not_found", getBindName(), key.toBindName(),
                  discoveredRemotingManagers));
         }
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.retrieve_object.retrieved", getBindName(), key.toBindName()));
         }
      }

      return remoteSearchResult != null ? new ProxyRemoteRegistration(this, key, remoteSearchResult.registration,
            remoteSearchResult.lookupEntry) : null;
   }

   private RemoteSearchResult searchDiscoveredRemotingManagers(RemoteObjectKey key)
   {
      remoteLock.readLock().lock();
      try
      {
         if (!isConnected())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.err.not_connected"));
            }

            return null;
         }

         if (log.isTraceEnabled())
         {
            log.trace("[key = " + key + "], [remoteObjectLookup = " + remoteObjectLookup + "], [discoveredRemotingManagers = "
                  + discoveredRemotingManagers + "]");
         }

         RemoteRegistration registration = null;

         RemoteObjectLookupEntry lookupEntry = remoteObjectLookup.get(key);

         if (log.isTraceEnabled())
         {
            log.trace("[lookupEntry = " + lookupEntry + "]");
         }

         if (lookupEntry == null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.search_discovered.no_discovered_at_all_priorities", getBindName(),
                     key.toBindName(), getDiscoveredRemotingManagerBindNames()));
            }
         }
         else
         {
            List<String> discoveredBindNames = lookupEntry.discoveredBindNames;

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.search_discovered.searching", getBindName(), key.toBindName(),
                     discoveredBindNames));
            }

            for (int i = 0; i < discoveredBindNames.size(); i++)
            {
               final String discoveredBindName = discoveredBindNames.get(i);
               final int remotePriority = i + 1;

               if (log.isTraceEnabled())
               {
                  log.trace("[discoveredRemotingManagerBindName = " + discoveredBindName + "]");
                  log.trace("[remotePriority = " + remotePriority + "]");
               }

               if (discoveredBindName == null)
               {
                  if (log.isDebugEnabled())
                  {
                     log.debug(OenRemoteI18n.get("oen.remote.search_discovered.no_discovered_at_priority", getBindName(),
                           key.toBindName(), remotePriority, discoveredBindNames));
                  }

                  continue;
               }
               else
               {
                  DiscoveredRemotingManager discovered = discoveredRemotingManagers.get(discoveredBindName);

                  if (log.isTraceEnabled())
                  {
                     log.trace("[discovered = " + discovered + "]");
                  }

                  if (discovered == null)
                  {
                     if (log.isDebugEnabled())
                     {
                        log.debug(OenRemoteI18n.get("oen.remote.search_discovered.no_discovered_at_priority", getBindName(),
                              key.toBindName(), remotePriority, discoveredBindNames));
                     }

                     continue;
                  }
                  else
                  {
                     if (log.isDebugEnabled())
                     {
                        log.debug(OenRemoteI18n.get("oen.remote.search_discovered.retrieving_object", getBindName(),
                              key.toBindName(), discoveredBindName, remotePriority));
                     }

                     try
                     {
                        registration = discovered.retrieveObject(key);

                        if (log.isTraceEnabled())
                        {
                           log.trace("[registration = " + registration + "]");
                        }

                        if (registration != null)
                        {
                           if (log.isDebugEnabled())
                           {
                              log.debug(OenRemoteI18n.get("oen.remote.search_discovered.retrieved_object", getBindName(),
                                    key.toBindName(), discoveredBindName, remotePriority));
                           }

                           break;
                        }
                        else
                        {
                           if (log.isDebugEnabled())
                           {
                              log.debug(OenRemoteI18n.get("oen.remote.err.search_discovered.retrieve_object.not_found",
                                    getBindName(), key.toBindName(), discoveredBindName, remotePriority));
                           }
                        }
                     }
                     catch (RemoteException re)
                     {
                        if (log.isDebugEnabled())
                        {
                           log.debug(OenRemoteI18n.get("oen.remote.err.search_discovered.exception", getBindName(),
                                 key.toBindName(), discoveredBindName, remotePriority), re);
                        }
                     }
                  }
               }
            }
         }

         return registration != null ? new RemoteSearchResult(registration, lookupEntry) : null;
      }
      finally
      {
         remoteLock.readLock().unlock();
      }
   }

   @Override
   public String getBindName()
   {
      return getRemoteObjectKey().toBindName();
   }

   private synchronized RemoteObjectKey getRemoteObjectKey()
   {
      if (selfDiscoveredRemotingManagerRemoteObjectKey == null)
      {
         RegistryInfo registryInfo = refreshLocalRegistryInfo();
         String localRemoteHost = registryInfo.host;
         int localRemotePort = registryInfo.port;

         selfDiscoveredRemotingManagerRemoteObjectKey = RegistryUtils.buildRemoteObjectKey(localRemoteHost, localRemotePort,
               DiscoveredRemotingManager.class);
      }

      return selfDiscoveredRemotingManagerRemoteObjectKey;
   }

   private void addDiscoveredRemotingManager(DiscoveredRemotingManager discovered, String discoveredBindName,
         Set<LocalRegistration> discoveryLocalRegistrations)
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.add_discovered_remoting_manager.adding_discovered", getBindName(),
               discoveredBindName, discoveryLocalRegistrations));
      }

      remoteLock.writeLock().lock();
      try
      {
         if (!isActive())
         {
            if (log.isErrorEnabled())
            {
               log.error(OenRemoteI18n.get("oen.remote.err.not_connected"));
            }

            return;
         }

         // Check to see if overwriting previous instance of Discovered Manager with same bind name.
         DiscoveredRemotingManager previousSameDiscovered = discoveredRemotingManagers.get(discoveredBindName);

         if (log.isTraceEnabled())
         {
            log.trace("[discovered = " + discovered + "]");
            log.trace("[previousSameDiscovered = " + previousSameDiscovered + "]");
            log.trace("[discoveredRemotingManagers = " + discoveredRemotingManagers + "]");
         }

         // If the Discovered Manager is being overwritten, remove its existing remote
         // registrations.
         if (previousSameDiscovered != null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.add_discovered_remoting_manager.unregistering_stale", getBindName(),
                     discoveredBindName, discoveryLocalRegistrations));
            }

            removeDiscoveredRemotingManager(discoveredBindName, discoveryLocalRegistrations);
         }

         discoveredRemotingManagers.put(discoveredBindName, discovered);

         // Register the discovered remoting manager's local objects as this manager's remote
         // objects.
         for (LocalRegistration localRegistration : discoveryLocalRegistrations)
         {
            registerRemoteObject(localRegistration, localRegistration.remotePriority, discoveredBindName);
         }

         if (previousSameDiscovered == null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.add_discovered_remoting_manager.added_discovered", getBindName(),
                     discoveredBindName, discoveryLocalRegistrations));
            }
         }
         else
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.add_discovered_remoting_manager.added_discovered.replaced", getBindName(),
                     discoveredBindName, discoveryLocalRegistrations));
            }
         }
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }
   }

   private void removeDiscoveredRemotingManager(String discoveredBindName, Set<LocalRegistration> discoveryLocalRegistrations)
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.remove_discovered_remoting_manager.removing_discovered", getBindName(),
               discoveredBindName, discoveryLocalRegistrations));
      }

      remoteLock.writeLock().lock();
      try
      {
         if (!isActive())
         {
            if (log.isErrorEnabled())
            {
               log.error(OenRemoteI18n.get("oen.remote.err.not_connected"));
            }

            return;
         }

         // Remove the discovered remoting manager from this local remoting manager's list.
         DiscoveredRemotingManager discovered = discoveredRemotingManagers.remove(discoveredBindName);

         if (log.isTraceEnabled())
         {
            log.trace("[discovered = " + discovered + "]");
         }

         // Unregister the discovered remoting manager's local objects as this manager's remote
         // objects.
         for (LocalRegistration localRegistration : discoveryLocalRegistrations)
         {
            unregisterRemoteObject(localRegistration, discoveredBindName);
         }

         // Find any additional "orphaned" remote objects that might have been registered on a
         // previous instance of a Discovered Manager with the same bind name, but were not
         // explicitly included in the remote registrations local to the Discovered Manager being
         // removed.
         List<RemoteObjectKey> orphanedRegistrations = new LinkedList<RemoteObjectKey>();

         for (Map.Entry<RemoteObjectKey, RemoteObjectLookupEntry> remoteObjectLookupEntry : remoteObjectLookup.entrySet())
         {
            List<String> existingDiscoveredBindNames = remoteObjectLookupEntry.getValue().discoveredBindNames;
            if (existingDiscoveredBindNames.contains(discoveredBindName))
            {
               orphanedRegistrations.add(remoteObjectLookupEntry.getKey());
            }
         }

         if (log.isTraceEnabled())
         {
            log.trace("[orphanedRegistrations = " + orphanedRegistrations + "]");
         }

         if (orphanedRegistrations.size() > 0)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenRemoteI18n.get("oen.remote.remove_discovered_remoting_manager.unregistering_orphaned", getBindName(),
                     discoveredBindName, orphanedRegistrations));
            }

            for (RemoteObjectKey staleRemoteObjectKey : orphanedRegistrations)
            {
               unregisterRemoteObject(staleRemoteObjectKey, discoveredBindName);
            }
         }

         if (log.isTraceEnabled())
         {
            log.trace("[discoveredRemotingManagers = " + discoveredRemotingManagers + "]");
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.remove_discovered_remoting_manager.removed_discovered", getBindName(),
                  discoveredBindName, discoveryLocalRegistrations));
         }
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }
   }

   @Override
   public synchronized boolean isHostingDiscoveryRegistry()
   {
      if (isHostingDiscoveryRegistry == null)
      {
         discoveryRegistryFactory.refreshRegistryInfo();
         String discoveryHost = getDiscoveryRemoteHost();
         int discoveryPort = getDiscoveryRemotePort();

         // to be hosting the discovery registry, the remoting manager ...
         isHostingDiscoveryRegistry =
         // must have a non-wildcard discovery host node
         !NetUtils.isWildcardAddress(discoveryHost) //
               // must be local to the discovery host node
               && NetUtils.isLocalHost(discoveryHost) //
               // same node as discovery host
               && NetUtils.hasSameInetAddress(discoveryHost, getLocalRemoteHost()) //
               // and same port as discovery port
               && discoveryPort == getLocalRemotePort();
      }
      return isHostingDiscoveryRegistry;
   }

   @Override
   public Set<String> getDiscoveredRemotingManagerBindNames()
   {
      remoteLock.readLock().lock();
      try
      {
         Set<String> discoveredRemotingManagerBindNames = new HashSet<String>(discoveredRemotingManagers.keySet());
         discoveredRemotingManagerBindNames.remove(getBindName());

         if (log.isTraceEnabled())
         {
            log.trace("[discoveredRemotingManagerBindNames = " + discoveredRemotingManagerBindNames + "]");
         }

         return discoveredRemotingManagerBindNames;
      }
      finally
      {
         remoteLock.readLock().unlock();
      }
   }

   @Override
   public boolean equals(Object obj)
   {
      if (obj instanceof RemotingManager)
      {
         return getBindName().equals(((RemotingManager) obj).getBindName());
      }

      return false;
   }

   @Override
   public int hashCode()
   {
      return getBindName().hashCode();
   }

   @Override
   public boolean isConnecting()
   {
      return RemotingManagerState.CONNECTING.equals(state);
   }

   @Override
   public boolean isConnected()
   {
      return RemotingManagerState.CONNECTED.equals(state);
   }

   public void setDiscoveryRegistryFactory(DiscoveryRegistryFactory discoveryRegistryFactory)
   {
      this.discoveryRegistryFactory = discoveryRegistryFactory;
   }

   private boolean isActive()
   {
      return isConnected() || isConnecting();
   }

   @Override
   public String toString()
   {
      Registry localRegistry = this.localRegistry;

      return "RemotingManagerImpl [registry=" + (localRegistry != null ? localRegistry : "[]") + "]";
   }

   private boolean pauseUntilConnectingComplete(long timeout) throws InterruptedException
   {
      return new LockThreadPauser(remoteLock.writeLock(), connectingCompleteCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return !isConnecting();
         }
      }.pause(timeout);
   }

   private String getDiscoveryRemoteHost()
   {
      DiscoveryRegistry discoveryRegistry = this.discoveryRegistry;
      DiscoveryRegistryFactory discoveryRegistryFactory = this.discoveryRegistryFactory;
      try
      {
         return discoveryRegistry != null ? discoveryRegistry.getLocalRemoteHost()
               : discoveryRegistryFactory != null ? discoveryRegistryFactory.getRemoteHost() : null;
      }
      catch (RemoteException e)
      {
         return discoveryRegistryFactory != null ? discoveryRegistryFactory.getRemoteHost() : null;
      }
   }

   private int getDiscoveryRemotePort()
   {
      DiscoveryRegistry discoveryRegistry = this.discoveryRegistry;
      DiscoveryRegistryFactory discoveryRegistryFactory = this.discoveryRegistryFactory;
      try
      {
         return discoveryRegistry != null ? discoveryRegistry.getLocalRemotePort()
               : discoveryRegistryFactory != null ? discoveryRegistryFactory.getRemotePort() : -1;
      }
      catch (RemoteException e)
      {
         return discoveryRegistryFactory != null ? discoveryRegistryFactory.getRemotePort() : -1;
      }
   }

   private synchronized RegistryInfoLookup<SelfDiscoveredRemotingManager> getSelfRegistryInfoLookup()
   {
      if (selfRegistryInfoLookup == null)
      {
         selfRegistryInfoLookup = new RegistryInfoLookup<SelfDiscoveredRemotingManager>()
         {
            @Override
            @SuppressWarnings("unchecked")
            public Class<SelfDiscoveredRemotingManager>[] getRegistryTypes()
            {
               return new Class[] { SelfDiscoveredRemotingManager.class };
            }

            @Override
            public Collection<RegistryInfo> lookupRegistryInfo()
            {
               return Collections.singletonList(new RegistryInfo(getLocalRemoteHost(), getLocalRemotePort()));
            }
         };
      }
      return selfRegistryInfoLookup;
   }

   @Override
   protected Class<? extends RemoteRegistryReference> getRemoteRegistryType()
   {
      return SelfDiscoveredRemotingManager.class;
   }

   private static class RemoteSearchResult
   {
      final RemoteRegistration registration;

      final RemoteObjectLookupEntry lookupEntry;

      public RemoteSearchResult(RemoteRegistration registration, RemoteObjectLookupEntry lookupEntry)
      {
         this.registration = registration;
         this.lookupEntry = lookupEntry;
      }

      @Override
      public String toString()
      {
         return "RemoteSearchResult [registration=" + registration + ", lookupEntry=" + lookupEntry + "]";
      }
   }

   private static class RemoteObjectLookupEntry
   {
      boolean stale;

      List<String> discoveredBindNames = Collections.emptyList();

      @Override
      public String toString()
      {
         return "RemoteObjectLookupEntry [stale=" + stale + ", discoveredBindNames=" + discoveredBindNames + "]";
      }
   }

   private static class ProxyRemoteRegistration implements RemoteRegistration
   {
      private static final long serialVersionUID = 4039173615038452811L;

      private final RemotingManagerImpl remotingManager;

      private final RemoteObjectKey key;

      private volatile RemoteRegistration registration;

      private volatile RemoteObjectLookupEntry lookupEntry;

      private volatile Remote object;

      public ProxyRemoteRegistration(RemotingManagerImpl remotingManager, RemoteObjectKey key, RemoteRegistration registration,
            RemoteObjectLookupEntry lookupEntry)
      {
         this.remotingManager = remotingManager;
         this.key = key;
         this.registration = registration;
         this.lookupEntry = lookupEntry;
      }

      @Override
      public synchronized Remote getRegisteredObject() throws RemoteException
      {
         boolean staleDiscoveries = remotingManager.staleDiscoveries;
         Registry localRegistry = remotingManager.localRegistry;

         if (log.isTraceEnabled())
         {
            log.trace("[staleDiscoveries = " + staleDiscoveries + "]");
            log.trace("[localRegistry = " + localRegistry + "]");
         }

         if (staleDiscoveries || localRegistry == null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.proxy_remote_registration.stale", key.toBindName()));
            }

            remotingManager.discoverRemotingManagers(remotingManager.discoveryRegistry);
         }

         boolean stale = lookupEntry.stale || staleDiscoveries || localRegistry == null;

         if (log.isTraceEnabled())
         {
            log.trace("[stale = " + stale + "]");
            log.trace("[registration = " + registration + "]");
            log.trace("[lookupEntry = " + lookupEntry + "]");
            log.trace("[object = " + object + "]");
         }

         if (stale)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.proxy_remote_registration.stale", key.toBindName()));
            }

            refreshRemoteObject();
         }

         if (object == null || stale)
         {
            try
            {
               object = registration.getRegisteredObject();
            }
            catch (RemoteException e1)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.err.proxy_remote_registration.refreshing.exception", key.toBindName()),
                        e1);
               }

               try
               {
                  refreshRemoteObject();
               }
               catch (RemoteException e2)
               {
                  if (log.isErrorEnabled())
                  {
                     log.error(
                           OenRemoteI18n.get("oen.remote.err.proxy_remote_registration.refreshing.exception", key.toBindName()), e2);
                  }

                  throw e2;
               }

               object = registration.getRegisteredObject();
            }
         }

         if (log.isTraceEnabled())
         {
            log.trace("[object = " + object + "]");
         }

         return object;
      }

      private void refreshRemoteObject() throws RemoteException
      {
         RemoteSearchResult remoteSearchResult = remotingManager.searchDiscoveredRemotingManagers(key);

         if (remoteSearchResult == null)
         {
            throw new RemoteException(OenRemoteI18n.get(
                  "oen.remote.err.proxy_remote_registration.refreshing.no_refreshed_object_found", key.toBindName()));
         }

         registration = remoteSearchResult.registration;
         lookupEntry = remoteSearchResult.lookupEntry;

         if (log.isTraceEnabled())
         {
            log.trace("[registration = " + registration + "]");
            log.trace("[lookupEntry = " + lookupEntry + "]");
         }
      }

      @Override
      public String toString()
      {
         return "ProxyRemoteObject [key=" + key + ", registration=" + registration + ", lookupEntry=" + lookupEntry + ", object="
               + object + "]";
      }
   }

   void remoteAddDiscoveredRemotingManager(DiscoveredRemotingManager discoveredRemotingManager,
         String discoveredRemotingManagerBindName, Set<LocalRegistration> localRegistrations)
   {
      RemotingManagerDiscoveryRequestProcessor remoteDiscoveryRequestProcessor = this.remoteDiscoveryRequestProcessor;
      if (remoteDiscoveryRequestProcessor != null)
      {
         remoteDiscoveryRequestProcessor.processDiscoveryRequests(new DiscoveryRequest(DiscoveryRequestType.ADD_MANAGER,
               new DiscoveredRegistrationSet(discoveredRemotingManager, discoveredRemotingManagerBindName, localRegistrations)));
      }
   }

   void remoteRemoveDiscoveredRemotingManager(String discoveredRemotingManagerBindName, Set<LocalRegistration> localRegistrations)
   {
      RemotingManagerDiscoveryRequestProcessor remoteDiscoveryRequestProcessor = this.remoteDiscoveryRequestProcessor;
      if (remoteDiscoveryRequestProcessor != null)
      {
         remoteDiscoveryRequestProcessor.processDiscoveryRequests(new DiscoveryRequest(DiscoveryRequestType.REMOVE_MANAGER,
               new DiscoveredRegistrationSet(discoveredRemotingManagerBindName, localRegistrations)));
      }
   }

   void remoteRegisterRemoteObject(RemoteObjectKey key, String discoveredRemotingManagerBindName, int remotePriority)
   {
      RemotingManagerDiscoveryRequestProcessor remoteDiscoveryRequestProcessor = this.remoteDiscoveryRequestProcessor;
      if (remoteDiscoveryRequestProcessor != null)
      {
         remoteDiscoveryRequestProcessor.processDiscoveryRequests(new DiscoveryRequest(DiscoveryRequestType.REGISTER_OBJECT,
               new DiscoveredRegistrationSet(discoveredRemotingManagerBindName, new LocalRegistration(key, remotePriority))));
      }
   }

   void remoteUnregisterRemoteObject(RemoteObjectKey key, String discoveredRemotingManagerBindName)
   {
      RemotingManagerDiscoveryRequestProcessor remoteDiscoveryRequestProcessor = this.remoteDiscoveryRequestProcessor;
      if (remoteDiscoveryRequestProcessor != null)
      {
         remoteDiscoveryRequestProcessor.processDiscoveryRequests(new DiscoveryRequest(DiscoveryRequestType.UNREGISTER_OBJECT,
               new DiscoveredRegistrationSet(discoveredRemotingManagerBindName, new LocalRegistration(key))));
      }
   }

   static class DiscoveredRegistrationSet
   {
      final DiscoveredRemotingManager manager;

      final String bindName;

      final Set<LocalRegistration> localRegistrations;

      final LocalRegistration remoteRegistration;

      DiscoveredRegistrationSet(DiscoveredRemotingManager manager, String bindName, Set<LocalRegistration> localRegistrations)
      {
         this.manager = manager;
         this.bindName = bindName;
         this.localRegistrations = localRegistrations;
         this.remoteRegistration = null;
      }

      DiscoveredRegistrationSet(String bindName, Set<LocalRegistration> localRegistrations)
      {
         this.manager = null;
         this.bindName = bindName;
         this.localRegistrations = localRegistrations;
         this.remoteRegistration = null;
      }

      DiscoveredRegistrationSet(String bindName, LocalRegistration remoteRegistration)
      {
         this.manager = null;
         this.bindName = bindName;
         this.localRegistrations = null;
         this.remoteRegistration = remoteRegistration;
      }

      @Override
      public String toString()
      {
         return "DiscoveredRegistrationSet [manager=" + manager + ", bindName=" + bindName + ", localRegistrations="
               + localRegistrations + ", remoteRegistration=" + remoteRegistration + "]";
      }
   }

   static class RemotingManagerDiscoveryRequestProcessor extends
         RemoteDiscoveryRequestProcessor<RemotingManagerDiscoveryRequestProcessor.DiscoveryRequest>
   {
      final RemotingManagerImpl remotingManager;

      RemotingManagerDiscoveryRequestProcessor(RemotingManagerImpl remotingManager)
      {
         super(remotingManager.getBindName());
         this.remotingManager = remotingManager;
      }

      @Override
      protected Logger getLog()
      {
         return RemotingManagerImpl.log;
      }

      void remoteAddDiscoveredRemotingManager(DiscoveredRemotingManager discoveredRemotingManager,
            String discoveredRemotingManagerBindName, Set<LocalRegistration> localRegistrations)
      {
         processDiscoveryRequests(new DiscoveryRequest(DiscoveryRequestType.ADD_MANAGER, new DiscoveredRegistrationSet(
               discoveredRemotingManager, discoveredRemotingManagerBindName, localRegistrations)));
      }

      void remoteRemoveDiscoveredRemotingManager(DiscoveredRemotingManager discoveredRemotingManager,
            String discoveredRemotingManagerBindName, Set<LocalRegistration> localRegistrations)
      {
         processDiscoveryRequests(new DiscoveryRequest(DiscoveryRequestType.REMOVE_MANAGER, new DiscoveredRegistrationSet(
               discoveredRemotingManager, discoveredRemotingManagerBindName, localRegistrations)));
      }

      void remoteRegisterRemoteObject(RemoteObjectKey key, String discoveredRemotingManagerBindName, int remotePriority)
      {
         processDiscoveryRequests(new DiscoveryRequest(DiscoveryRequestType.REGISTER_OBJECT, new DiscoveredRegistrationSet(
               discoveredRemotingManagerBindName, new LocalRegistration(key, remotePriority))));
      }

      void remoteUnregisterRemoteObject(RemoteObjectKey key, String discoveredRemotingManagerBindName)
      {
         processDiscoveryRequests(new DiscoveryRequest(DiscoveryRequestType.UNREGISTER_OBJECT, new DiscoveredRegistrationSet(
               discoveredRemotingManagerBindName, new LocalRegistration(key))));
      }

      static class DiscoveryRequest extends RemoteDiscoveryRequestProcessor.DiscoveryRequest
      {
         enum DiscoveryRequestType
         {
            ADD_MANAGER,
            REMOVE_MANAGER,
            REGISTER_OBJECT,
            UNREGISTER_OBJECT
         }

         final DiscoveryRequestType type;

         final DiscoveredRegistrationSet discoveredRegistrationSet;

         DiscoveryRequest(DiscoveryRequestType type, DiscoveredRegistrationSet discoveredRegistrationSet)
         {
            this.type = type;
            this.discoveredRegistrationSet = discoveredRegistrationSet;
         }

         @Override
         public String toString()
         {
            return "DiscoveryRequest [type=" + type + ", discoveredRegistrationSet=" + discoveredRegistrationSet + "]";
         }
      }

      @Override
      protected RemoteDiscoveryRequestProcessor<DiscoveryRequest>.DiscoveryRequestQueueProcessor initQueueProcessor()
      {
         return new DiscoveryRequestQueueProcessor()
         {
            @Override
            protected void processDiscoveryRequest(DiscoveryRequest dr)
            {
               switch (dr.type)
               {
                  case ADD_MANAGER:
                     remotingManager.addDiscoveredRemotingManager(dr.discoveredRegistrationSet.manager,
                           dr.discoveredRegistrationSet.bindName, dr.discoveredRegistrationSet.localRegistrations);
                     break;

                  case REMOVE_MANAGER:
                     remotingManager.removeDiscoveredRemotingManager(dr.discoveredRegistrationSet.bindName,
                           dr.discoveredRegistrationSet.localRegistrations);
                     break;

                  case REGISTER_OBJECT:
                     remotingManager.registerRemoteObject(
                           new RemoteObjectKey(dr.discoveredRegistrationSet.remoteRegistration.toBindName()),
                           dr.discoveredRegistrationSet.remoteRegistration.remotePriority, dr.discoveredRegistrationSet.bindName);
                     break;

                  case UNREGISTER_OBJECT:
                     remotingManager.unregisterRemoteObject(
                           new RemoteObjectKey(dr.discoveredRegistrationSet.remoteRegistration.toBindName()),
                           dr.discoveredRegistrationSet.bindName);
                     break;
               }
            }
         };
      }
   }
}
