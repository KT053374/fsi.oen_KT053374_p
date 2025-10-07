package com.cerner.fsi.oen.remote;

import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;
import com.cerner.fsi.oen.remote.i18n.OenRemoteI18n;

public class RemoteRegistryImpl implements RemoteRegistry
{
   private static final Logger log = LoggerFactory.getLogger(RemoteRegistry.class);

   protected volatile Registry localRegistry;

   protected volatile String localRemoteHost;

   protected volatile int localRemotePort = -1;

   protected volatile RegistryInfoDirectory registryInfoDirectory;

   protected final Map<RemoteObjectKey, LocalRegistration> localRegistrations = new HashMap<RemoteObjectKey, LocalRegistration>();

   protected final ReentrantReadWriteLock remoteLock = new ReentrantReadWriteLock();

   public void registerObject(RemoteObjectKey key, Remote object) throws RemoteException
   {
      registerLocalObject(key, object, DEFAULT_REMOTE_PRIORITY);
   }

   protected void registerLocalObject(RemoteObjectKey key, Remote object, int remotePriority) throws RemoteException
   {
      registerLocalObject(key, object, remotePriority, true);
   }

   protected void registerLocalObjectNoRemoteExport(RemoteObjectKey key, Remote object, int remotePriority) throws RemoteException
   {
      registerLocalObject(key, object, remotePriority, false);
   }

   protected void registerLocalObject(RemoteObjectKey key, Remote object, int remotePriority, boolean remoteExport)
         throws RemoteException
   {
      if (remotePriority < 1)
      {
         throw new IllegalArgumentException("Can only register object with a remote priority > 1, not " + remotePriority
               + "; key = " + key);
      }

      final String bindName = key.toBindName();

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.remote_registry.register_object.registering", localRemotePort, bindName,
               remotePriority));
      }

      remoteLock.writeLock().lock();
      try
      {
         // May replace an existing registration.
         final LocalRegistration existingRegistration = localRegistrations.get(key);

         if (log.isTraceEnabled())
         {
            log.trace("[key = " + key + "]");
            log.trace("[existingRegistration = " + existingRegistration + "]");
         }

         if (existingRegistration != null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.remote_registry.register_object.exists", localRemotePort, bindName));
            }
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.remote_registry.register_object.binding", localRemotePort, bindName));
         }

         try
         {
            if (getLocalRegistry() == null)
            {
               throw new IllegalStateException("Cannot register objects without a local registry.");
            }

            if (log.isTraceEnabled())
            {
               log.trace("[remoteExport = " + remoteExport + "]");
            }

            if (remoteExport)
            {
               UnicastRemoteObject.exportObject(object, localRemotePort);
            }

            getLocalRegistry().rebind(bindName, object);

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.remote_registry.register_object.bound", localRemotePort, bindName));
            }
         }
         catch (RemoteException e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenRemoteI18n.get("oen.remote.err.remote_registry.register_object.exception", localRemotePort, bindName,
                     remotePriority), e);
            }

            throw e;
         }

         LocalRegistration localRegistration = new LocalRegistration(key, remotePriority, object);
         localRegistrations.put(key, localRegistration);

         if (log.isTraceEnabled())
         {
            log.trace("[localRegistration = " + localRegistration + "]");
            log.trace("[localRegistrations = " + localRegistrations + "]");
         }
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.remote_registry.register_object.registered", localRemotePort, bindName,
               remotePriority));
      }
   }

   public void unregisterObject(RemoteObjectKey key) throws RemoteException
   {
      unregisterObject(key, true);
   }

   public void unregisterObjectNoRemoteUnexport(RemoteObjectKey key) throws RemoteException
   {
      unregisterObject(key, false);
   }

   protected void unregisterObject(RemoteObjectKey key, boolean remoteUnexport) throws RemoteException
   {
      final String bindName = key.toBindName();

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.remote_registry.unregister_object.unregistering", localRemotePort, bindName));
      }

      final LocalRegistration localRegistration;

      remoteLock.writeLock().lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[key = " + key + "]");
            log.trace("[localRegistrations = " + localRegistrations + "]");
         }

         localRegistration = localRegistrations.remove(key);

         if (localRegistration == null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.remote_registry.unregister_object.not_found", localRemotePort, bindName));
            }

            return;
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.unregister_object.unbinding", localRemotePort, bindName));
         }

         try
         {
            if (getLocalRegistry() == null)
            {
               throw new IllegalStateException("Cannot unregister objects without a local registry.");
            }

            if (log.isTraceEnabled())
            {
               log.trace("[remoteUnexport = " + remoteUnexport + "]");
            }

            if (remoteUnexport)
            {
               UnicastRemoteObject.unexportObject(localRegistration.object, true);
            }

            getLocalRegistry().unbind(bindName);

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.unregister_object.unbound", localRemotePort, bindName));
            }
         }
         catch (RemoteException e)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenRemoteI18n.get("oen.remote.err.unregister_object.unbind.exception", localRemotePort, bindName,
                     localRegistration.remotePriority), e);
            }
         }
         catch (NotBoundException e)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenRemoteI18n.get("oen.remote.err.unregister_object.unbind.exception", localRemotePort, bindName,
                     localRegistration.remotePriority), e);
            }
         }
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.remote_registry.unregister_object.unregistered", localRemotePort, bindName,
               localRegistration.remotePriority));
      }
   }

   public RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException, NotBoundException
   {
      return retrieveLocalObject(key);
   }

   protected RemoteRegistration retrieveLocalObject(RemoteObjectKey key) throws RemoteException, NotBoundException
   {
      final String bindName = key.toBindName();

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.remote_registry.retrieve_local_object.retrieving", localRemotePort, bindName));
      }

      if (log.isTraceEnabled())
      {
         log.trace("[key = " + key + "]");
         log.trace("[localRegistrations = " + localRegistrations + "]");
      }

      final RemoteRegistration remoteRegistration;

      remoteLock.readLock().lock();
      try
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.remote_registry.retrieve_local_object.lookup", localRemotePort, bindName));
         }

         remoteRegistration = new RemoteRegistrationImpl(getLocalRegistry().lookup(key.toBindName()));

         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.remote_registry.retrieve_local_object.lookup_success", localRemotePort,
                  bindName));
         }
      }
      catch (NotBoundException e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenRemoteI18n.get("oen.remote.remote_registry.retrieve_local_object.exception", localRemotePort, bindName), e);
         }

         throw e;
      }
      catch (RemoteException e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenRemoteI18n.get("oen.remote.remote_registry.retrieve_local_object.exception", localRemotePort, bindName), e);
         }

         throw e;
      }
      finally
      {
         remoteLock.readLock().unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.remote_registry.retrieve_local_object.retrieved", localRemotePort, bindName));
      }

      return remoteRegistration;
   }

   public Set<LocalRegistration> getLocalRegistrations()
   {
      remoteLock.readLock().lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[localRegistrations = " + localRegistrations + "]");
         }

         return Collections.unmodifiableSet(new HashSet<LocalRegistration>(localRegistrations.values()));
      }
      finally
      {
         remoteLock.readLock().unlock();
      }
   }

   public void clearLocalRegistrations()
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.remote_registry.clear_local_registrations.clearing", localRemotePort));
      }

      final Collection<LocalRegistration> cleared = new LinkedList<LocalRegistration>();

      remoteLock.writeLock().lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[localRegistrations = " + localRegistrations + "]");
         }

         for (LocalRegistration localRegistration : getLocalRegistrations())
         {
            try
            {
               unregisterObject(localRegistration);
               cleared.add(localRegistration);
            }
            catch (RemoteException e)
            {
               if (log.isWarnEnabled())
               {
                  log.warn(
                        OenRemoteI18n.get("oen.remote.err.clear_local_registrations.exception", localRemotePort,
                              localRegistration.toBindName()), e);
               }
            }
         }
      }
      finally
      {
         remoteLock.writeLock().unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.remote_registry.clear_local_registrations.cleared", localRemotePort, cleared));
      }
   }

   public Registry getLocalRegistry() throws RemoteException
   {
      Registry localRegistry = this.localRegistry;
      if (localRegistry == null)
      {
         localRegistry = lookupLocalRegistry();
         this.localRegistry = localRegistry;
      }
      return localRegistry;
   }

   private Registry lookupLocalRegistry() throws RemoteException
   {
      RegistryInfo registryInfo = refreshLocalRegistryInfo();

      if (registryInfo.port < 0)
      {
         if (log.isTraceEnabled())
         {
            log.trace("Remote port not set and cannot be determined via lookup; returning null local RMI registry.");
         }

         return null;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenRemoteI18n.get("oen.remote.remote_registry.lookup", registryInfo.host, registryInfo.port));
      }

      Registry localRegistry = RegistryUtils.locateRegistry(registryInfo.host, registryInfo.port);

      if (log.isTraceEnabled())
      {
         log.trace("RMI registry located at remoteHost [" + registryInfo.host + "] remotePort [" + registryInfo.port + "]: "
               + localRegistry);
      }

      return localRegistry;
   }

   protected RegistryInfo refreshLocalRegistryInfo()
   {
      // Get a snapshot of previous remote host and port info.
      String remoteHost = this.localRemoteHost;
      int remotePort = this.localRemotePort;

      RegistryInfo refreshedRegistryInfo = RegistryUtils.refreshRegistryInfo(getRegistryInfoDirectory(), getRemoteRegistryType(),
            remoteHost, remotePort);

      // Set the refreshed host and port info.
      this.localRemoteHost = refreshedRegistryInfo.host;
      this.localRemotePort = refreshedRegistryInfo.port;

      if (refreshedRegistryInfo.host.equals(remoteHost) && refreshedRegistryInfo.port == remotePort)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.remote_registry.refresh_info.unchanged", remoteHost, remotePort));
         }
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.remote_registry.refresh_info.changed", remoteHost, remotePort,
                  refreshedRegistryInfo.host, refreshedRegistryInfo.port));
         }
      }

      return refreshedRegistryInfo;
   }

   protected Class<? extends RemoteRegistryReference> getRemoteRegistryType()
   {
      return RemoteRegistry.class;
   }

   public void setLocalRegistry(Registry localRegistry)
   {
      this.localRegistry = localRegistry;
   }

   public String getLocalRemoteHost()
   {
      String localRemoteHost = this.localRemoteHost;

      if (localRemoteHost == null)
      {
         localRemoteHost = RegistryUtils.ensureLocalRemoteHost(localRemoteHost);
         this.localRemoteHost = localRemoteHost;
      }

      return localRemoteHost;
   }

   public void setLocalRemoteHost(String localRemoteHost)
   {
      this.localRemoteHost = localRemoteHost;
   }

   public int getLocalRemotePort()
   {
      return localRemotePort;
   }

   public void setLocalRemotePort(int localRemotePort)
   {
      this.localRemotePort = localRemotePort;
   }

   private RegistryInfoDirectory getRegistryInfoDirectory()
   {
      RegistryInfoDirectory registryInfoDirectory = this.registryInfoDirectory;
      if (registryInfoDirectory == null)
      {
         registryInfoDirectory = new RegistryInfoDirectoryImpl();
         this.registryInfoDirectory = registryInfoDirectory;
      }
      return registryInfoDirectory;
   }

   public void setRegistryInfoDirectory(RegistryInfoDirectory registryInfoDirectory)
   {
      this.registryInfoDirectory = registryInfoDirectory;
   }
}
