package com.cerner.fsi.oen.remote;

import java.net.InetAddress;
import java.rmi.AlreadyBoundException;
import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.server.RMIClientSocketFactory;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.net.NetUtils;
import com.cerner.fsi.oen.common.state.Initializable;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.remote.LocalDiscoveryRegistry.LocalDiscoveryRegistryDiscoveryRequestProcessor.DiscoveryRequest.DiscoveryRequestType;
import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;
import com.cerner.fsi.oen.remote.i18n.OenRemoteI18n;

public class LocalDiscoveryRegistry extends RemoteRegistryImpl implements DiscoveryRegistry, Initializable
{
   private static final Logger log = LoggerFactory.getLogger(DiscoveryRegistry.class);

   private final RegistryInfoDirectory registryInfoDirectory;

   private volatile RemoteDiscoveryRegistry selfRemoteDiscoveryRegistry;

   private final ScheduledExecutorService executorService;

   private final int maxActiveRefreshes;

   private final int maxRefreshAttempts;

   private final long refreshDelayPeriod;

   private volatile boolean refreshing;

   private final Condition refreshingCompleteCondition;

   private volatile boolean init;

   private volatile RMIClientSocketFactory discoveredManagerClientSocketFactory;

   private volatile LocalDiscoveryRegistryDiscoveryRequestProcessor remoteDiscoveryRequestProcessor;

   public LocalDiscoveryRegistry(RegistryInfoDirectory registryInfoDirectory, int maxActiveRefreshes, int maxRefreshAttempts,
         long refreshDelayPeriod)
   {
      this.registryInfoDirectory = registryInfoDirectory;

      this.maxActiveRefreshes = maxActiveRefreshes;
      this.maxRefreshAttempts = maxRefreshAttempts;
      this.refreshDelayPeriod = refreshDelayPeriod;

      executorService = Executors.newScheduledThreadPool(maxActiveRefreshes);

      refreshingCompleteCondition = remoteLock.writeLock().newCondition();
   }

   public void init() throws RemoteException, AlreadyBoundException
   {
      remoteLock.writeLock().lock();
      try
      {
         if (isInit())
         {
            if (log.isTraceEnabled())
            {
               log.trace("Local Discovery Registry already initialized.");
            }

            return;
         }

         remoteDiscoveryRequestProcessor = new LocalDiscoveryRegistryDiscoveryRequestProcessor(this);

         RegistryInfo registryInfo = refreshLocalRegistryInfo();
         String localRemoteHost = registryInfo.host;
         int localRemotePort = registryInfo.port;

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.init.creating", localRemoteHost, localRemotePort));
         }

         selfRemoteDiscoveryRegistry = new RemoteDiscoveryRegistry(this);
         UnicastRemoteObject.exportObject(selfRemoteDiscoveryRegistry, localRemotePort);
         getLocalRegistry().bind(DiscoveryRegistryFactory.DISCOVERY_REGISTRY_BIND_NAME, selfRemoteDiscoveryRegistry);

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.init.created", localRemoteHost, localRemotePort));
         }
      }
      catch (RemoteException e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenRemoteI18n.get("oen.remote.err.local_discovery_registry.init.create.exception", localRemoteHost,
                  localRemotePort), e);
         }

         throw e;
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }

      init = true;
   }

   public boolean isInit()
   {
      return init;
   }

   @Override
   public void registerObject(RemoteObjectKey key, Remote object) throws RemoteException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.register_object.registering", localRemoteHost,
               localRemotePort, key.toBindName()));
      }

      verifyKeyType(key);

      registerLocalObjectNoRemoteExport(key, object, DEFAULT_REMOTE_PRIORITY);

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.register_object.registered", localRemoteHost,
               localRemotePort, key.toBindName()));
      }
   }

   @Override
   public void unregisterObject(RemoteObjectKey key) throws RemoteException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.unregister_object.unregistering", localRemoteHost,
               localRemotePort, key.toBindName()));
      }

      verifyKeyType(key);

      super.unregisterObjectNoRemoteUnexport(key);

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.unregister_object.unregistering", localRemoteHost,
               localRemotePort, key.toBindName()));
      }
   }

   @Override
   public RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException, NotBoundException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.retrieve_object.retrieving", localRemoteHost,
               localRemotePort, key.toBindName()));
      }

      RemoteRegistration registration = super.retrieveObject(key);

      if (log.isTraceEnabled())
      {
         log.trace("[registration = " + registration + "]");
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.retrieve_object.retrieved", localRemoteHost,
               localRemotePort, key.toBindName()));
      }

      return registration;
   }

   @Override
   public Set<LocalRegistration> getLocalRegistrations()
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.get_local_registrations", localRemoteHost,
               localRemotePort));
      }

      remoteLock.writeLock().lock();
      try
      {
         // Don't allow registrations to be retrieved while refreshing is occurring.
         try
         {
            pauseUntilRefreshingComplete(-1);
         }
         catch (InterruptedException e)
         {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
         }

         remoteLock.readLock().lock();
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }

      try
      {
         return super.getLocalRegistrations();
      }
      finally
      {
         remoteLock.readLock().unlock();
      }
   }

   private void verifyKeyType(RemoteObjectKey key)
   {
      if (!(DiscoveredRemotingManager.class.getName().equals(key.type)))
      {
         throw new IllegalArgumentException("key type " + key.type + " not valid for Discovery Registry.");
      }
   }

   @Override
   public void refresh()
   {
      final Collection<RegistryInfo> registryInfos = lookupRegistryInfosNotSelf();

      if (registryInfos.isEmpty())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.no_refresh", localRemoteHost, localRemotePort));
         }

         return;
      }

      final Map<RegistryInfo, ScheduledFuture<?>> scheduledRefreshes = new ConcurrentHashMap<RegistryInfo, ScheduledFuture<?>>(
            registryInfos.size());

      remoteLock.writeLock().lock();
      try
      {
         if (isRefreshing())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.already_refreshing", localRemoteHost,
                     localRemotePort));
            }

            try
            {
               pauseUntilRefreshingComplete(-1);
            }
            catch (InterruptedException e)
            {
               Thread.currentThread().interrupt();
               throw new RuntimeException(e);
            }
         }

         // Refreshing.
         refreshing = true;

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.refreshing", localRemoteHost, localRemotePort));
         }

         remoteLock.readLock().lock();
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }

      try
      {
         for (final RegistryInfo registryInfo : registryInfos)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.scheduling_refresh", localRemoteHost,
                     localRemotePort, registryInfo.host, registryInfo.port));
            }

            ScheduledFuture<?> scheduled = executorService.scheduleAtFixedRate(new Runnable()
            {
               int attempt = 0;

               public void run()
               {
                  attempt++;

                  if (log.isDebugEnabled())
                  {
                     log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.refresh_attempt", localRemoteHost,
                           localRemotePort, registryInfo.host, registryInfo.port, attempt));
                  }

                  try
                  {
                     DiscoveredRemotingManager discovered = RegistryUtils.discoverRemotingManager(registryInfo.host,
                           registryInfo.port, discoveredManagerClientSocketFactory);

                     final String localRemoteHost = LocalDiscoveryRegistry.this.localRemoteHost;
                     final int localRemotePort = LocalDiscoveryRegistry.this.localRemotePort;

                     if (log.isTraceEnabled())
                     {
                        log.trace("[localRemoteHost = " + localRemoteHost + ", localRemotePort = " + localRemotePort + "]");
                        log.trace("[discovered = " + discovered + "]");
                     }

                     // Null simply returned when Discovered Manager is safely/cleanly offline.
                     if (discovered != null)
                     {
                        discovered.refreshDiscoveryRegistry(localRemoteHost, localRemotePort);
                     }
                     else
                     {
                        if (log.isDebugEnabled())
                        {
                           log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.refresh_done.registry_offline",
                                 localRemoteHost, localRemotePort, registryInfo.host, registryInfo.port));
                        }
                     }
                  }
                  catch (RemoteException e)
                  {
                     if (attempt < maxRefreshAttempts)
                     {
                        if (log.isDebugEnabled())
                        {
                           log.debug(OenRemoteI18n.get("oen.remote.err.local_discovery_registry.refresh_exception_retry",
                                 localRemoteHost, localRemotePort, registryInfo.host, registryInfo.port, attempt), e);
                        }

                        // Failure; maintain schedule and try again.
                        return;
                     }
                     else
                     {
                        if (log.isWarnEnabled())
                        {
                           log.warn(OenRemoteI18n.get("oen.remote.err.local_discovery_registry.refresh_exception_done",
                                 localRemoteHost, localRemotePort, registryInfo.host, registryInfo.port, attempt), e);
                        }

                        // Failure, but max attempts reached; fall through and cancel.
                     }
                  }

                  remoteLock.writeLock().lock();
                  try
                  {
                     // Cancel scheduled refreshes.
                     scheduledRefreshes.remove(registryInfo).cancel(true);

                     if (log.isTraceEnabled())
                     {
                        log.trace("[scheduledRefreshes = " + scheduledRefreshes + "]");
                     }

                     if (scheduledRefreshes.isEmpty())
                     {
                        if (log.isDebugEnabled())
                        {
                           log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.refreshing_done", localRemoteHost,
                                 localRemotePort, registryInfo.host, registryInfo.port, attempt));
                        }

                        // Refreshing complete.
                        refreshing = false;
                        refreshingCompleteCondition.signalAll();
                     }
                     else
                     {
                        if (log.isDebugEnabled())
                        {
                           log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.refreshing_continue", localRemoteHost,
                                 localRemotePort, registryInfo.host, registryInfo.port, attempt, scheduledRefreshes.size()));
                        }
                     }
                  }
                  finally
                  {
                     remoteLock.writeLock().unlock();
                  }
               }
            }, 0, refreshDelayPeriod, TimeUnit.MILLISECONDS);

            scheduledRefreshes.put(registryInfo, scheduled);
         }
      }
      finally
      {
         remoteLock.readLock().unlock();
      }
   }

   private Collection<RegistryInfo> lookupRegistryInfosNotSelf()
   {
      Collection<RegistryInfo> allRegistryInfos = registryInfoDirectory.lookupRegistryInfo(DiscoveredRemotingManager.class);
      Collection<RegistryInfo> registryInfosNotSelf = new ArrayList<RegistryInfo>(allRegistryInfos.size());

      for (RegistryInfo registryInfo : allRegistryInfos)
      {
         if (NetUtils.isLocalHost(registryInfo.host) && registryInfo.port == localRemotePort)
         {
            if (log.isDebugEnabled())
            {
               List<InetAddress> hostAddrs = NetUtils.getInetAddresses(registryInfo.host);

               log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.skip_self", localRemoteHost, localRemotePort,
                     registryInfo.host, hostAddrs, registryInfo.port));
            }

            continue;
         }

         registryInfosNotSelf.add(registryInfo);
      }

      return registryInfosNotSelf;
   }

   public void destroy()
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.destroying", localRemoteHost, localRemotePort));
      }

      remoteLock.writeLock().lock();
      try
      {
         clearLocalRegistrations();

         try
         {
            UnicastRemoteObject.unexportObject(selfRemoteDiscoveryRegistry, true);
            getLocalRegistry().unbind(DiscoveryRegistryFactory.DISCOVERY_REGISTRY_BIND_NAME);
         }
         catch (RemoteException e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenRemoteI18n.get("oen.remote.err.local_discovery_registry.destroy.exception", localRemoteHost,
                     localRemotePort), e);
            }
         }
         catch (NotBoundException e)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenRemoteI18n.get("oen.remote.err.local_discovery_registry.destroy.exception", localRemoteHost,
                     localRemotePort), e);
            }
         }
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }

      executorService.shutdownNow();

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.local_discovery_registry.destroyed", localRemoteHost, localRemotePort));
      }
   }

   public int getMaxActiveRefreshes()
   {
      return maxActiveRefreshes;
   }

   public long getRefreshDelayPeriod()
   {
      return refreshDelayPeriod;
   }

   public boolean isRefreshing()
   {
      return refreshing;
   }

   public void setDiscoveredManagerClientSocketFactory(RMIClientSocketFactory discoveredManagerClientSocketFactory)
   {
      this.discoveredManagerClientSocketFactory = discoveredManagerClientSocketFactory;
   }

   private boolean pauseUntilRefreshingComplete(long timeout) throws InterruptedException
   {
      if (isRefreshing())
      {
         if (log.isTraceEnabled())
         {
            log.trace("Local Discovery Registry is waiting for refreshing to complete.");
         }

         return new LockThreadPauser(remoteLock.writeLock(), refreshingCompleteCondition)
         {
            @Override
            protected boolean wakeupCondition()
            {
               return !isRefreshing();
            }
         }.pause(timeout);
      }

      return true;
   }

   @Override
   protected Class<? extends RemoteRegistryReference> getRemoteRegistryType()
   {
      return DiscoveryRegistry.class;
   }

   void remoteRegisterObject(RemoteObjectKey key, Remote remote)
   {
      LocalDiscoveryRegistryDiscoveryRequestProcessor remoteDiscoveryRequestProcessor = this.remoteDiscoveryRequestProcessor;
      if (remoteDiscoveryRequestProcessor != null)
      {
         remoteDiscoveryRequestProcessor.remoteRegisterObject(key, remote);
      }
   }

   void remoteUnregisterObject(RemoteObjectKey key)
   {
      LocalDiscoveryRegistryDiscoveryRequestProcessor remoteDiscoveryRequestProcessor = this.remoteDiscoveryRequestProcessor;
      if (remoteDiscoveryRequestProcessor != null)
      {
         remoteDiscoveryRequestProcessor.remoteUnregisterObject(key);
      }
   }

   static class DiscoveredRegistrationSet
   {
      final LocalRegistration remoteRegistration;

      DiscoveredRegistrationSet(LocalRegistration remoteRegistration)
      {
         this.remoteRegistration = remoteRegistration;
      }

      @Override
      public String toString()
      {
         return "DiscoveredRegistrationSet [remoteRegistration=" + remoteRegistration + "]";
      }
   }

   static class LocalDiscoveryRegistryDiscoveryRequestProcessor extends
         RemoteDiscoveryRequestProcessor<LocalDiscoveryRegistryDiscoveryRequestProcessor.DiscoveryRequest>
   {
      final LocalDiscoveryRegistry localDiscoveryRegistry;

      LocalDiscoveryRegistryDiscoveryRequestProcessor(LocalDiscoveryRegistry localDiscoveryRegistry)
      {
         super(DiscoveryRegistryFactory.DISCOVERY_REGISTRY_BIND_NAME);
         this.localDiscoveryRegistry = localDiscoveryRegistry;
      }

      @Override
      protected Logger getLog()
      {
         return LocalDiscoveryRegistry.log;
      }

      void remoteRegisterObject(RemoteObjectKey key, Remote remote)
      {
         processDiscoveryRequests(new DiscoveryRequest(DiscoveryRequestType.REGISTER_OBJECT, new DiscoveredRegistrationSet(
               new LocalRegistration(key, DEFAULT_REMOTE_PRIORITY, remote))));
      }

      void remoteUnregisterObject(RemoteObjectKey key)
      {
         processDiscoveryRequests(new DiscoveryRequest(DiscoveryRequestType.UNREGISTER_OBJECT, new DiscoveredRegistrationSet(
               new LocalRegistration(key))));
      }

      static class DiscoveryRequest extends RemoteDiscoveryRequestProcessor.DiscoveryRequest
      {
         enum DiscoveryRequestType
         {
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
               try
               {
                  switch (dr.type)
                  {
                     case REGISTER_OBJECT:
                        localDiscoveryRegistry.registerObject(
                              new RemoteObjectKey(dr.discoveredRegistrationSet.remoteRegistration.toBindName()),
                              dr.discoveredRegistrationSet.remoteRegistration.object);
                        break;

                     case UNREGISTER_OBJECT:
                        localDiscoveryRegistry.unregisterObject(new RemoteObjectKey(
                              dr.discoveredRegistrationSet.remoteRegistration.toBindName()));
                        break;
                  }
               }
               catch (RemoteException e)
               {
                  if (log.isErrorEnabled())
                  {
                     log.error("", e);
                  }
               }
            }
         };
      }
   }
}
