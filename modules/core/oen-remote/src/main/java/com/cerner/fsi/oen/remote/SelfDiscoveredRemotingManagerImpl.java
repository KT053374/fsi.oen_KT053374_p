package com.cerner.fsi.oen.remote;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.remote.i18n.OenRemoteI18n;

public class SelfDiscoveredRemotingManagerImpl implements SelfDiscoveredRemotingManager
{
   private static final Logger log = LoggerFactory.getLogger(DiscoveredRemotingManager.class);

   private final RemotingManagerImpl remotingManager;

   public SelfDiscoveredRemotingManagerImpl(RemotingManagerImpl remotingManager)
   {
      this.remotingManager = remotingManager;
   }

   @Override
   public RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException
   {
      if (log.isTraceEnabled())
      {
         log.trace("retrieveObject() called remotely by thread " + Thread.currentThread().getName());
      }

      try
      {
         return remotingManager.retrieveLocalObject(key);
      }
      catch (NotBoundException nbe)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenRemoteI18n.get("oen.remote.err.retrieve_local_object.exception", key, remotingManager.localRemotePort),
                  nbe);
         }
      }

      return null;
   }

   @Override
   public void registerRemoteObject(RemoteObjectKey key, String discoveredRemotingManagerBindName, int remotePriority)
   {
      if (log.isTraceEnabled())
      {
         log.trace("registerRemoteObject() called remotely by thread " + Thread.currentThread().getName());
      }

      remotingManager.remoteRegisterRemoteObject(key, discoveredRemotingManagerBindName, remotePriority);
   }

   @Override
   public void unregisterRemoteObject(RemoteObjectKey key, String discoveredRemotingManagerBindName)
   {
      if (log.isTraceEnabled())
      {
         log.trace("unregisterRemoteObject() called remotely by thread " + Thread.currentThread().getName());
      }

      remotingManager.remoteUnregisterRemoteObject(key, discoveredRemotingManagerBindName);
   }

   @Override
   public Set<LocalRegistration> getLocalRegistrations()
   {
      if (log.isTraceEnabled())
      {
         log.trace("getLocalRegistrations() called remotely by thread " + Thread.currentThread().getName());
      }

      return remotingManager.getLocalRegistrations();
   }

   @Override
   public void addDiscoveredRemotingManager(DiscoveredRemotingManager discoveredRemotingManager,
         String discoveredRemotingManagerBindName, Set<LocalRegistration> localRegistrations) throws RemoteException
   {
      if (log.isTraceEnabled())
      {
         log.trace("addDiscoveredRemotingManager() called remotely by thread " + Thread.currentThread().getName());
      }

      remotingManager.remoteAddDiscoveredRemotingManager(discoveredRemotingManager, discoveredRemotingManagerBindName,
            localRegistrations);
   }

   @Override
   public void removeDiscoveredRemotingManager(String discoveredRemotingManagerBindName, Set<LocalRegistration> localRegistrations)
         throws RemoteException
   {
      if (log.isTraceEnabled())
      {
         log.trace("removeDiscoveredRemotingManager() called remotely by thread " + Thread.currentThread().getName());
      }

      remotingManager.remoteRemoveDiscoveredRemotingManager(discoveredRemotingManagerBindName, localRegistrations);
   }

   @Override
   public void refreshDiscoveryRegistry(String discoveryRegistryRemoteHost, int discoveryRegistryRemotePort) throws RemoteException
   {
      if (log.isTraceEnabled())
      {
         log.trace("refreshDiscoveryRegistry() called remotely by thread " + Thread.currentThread().getName());
      }

      remotingManager.refreshDiscoveryRegistry(discoveryRegistryRemoteHost, discoveryRegistryRemotePort);
   }

   @Override
   public String getBindName()
   {
      if (log.isTraceEnabled())
      {
         log.trace("getBindName() called remotely by thread " + Thread.currentThread().getName());
      }

      return remotingManager.getBindName();
   }

   @Override
   public String getLocalRemoteHost() throws RemoteException
   {
      if (log.isTraceEnabled())
      {
         log.trace("getLocalRemoteHost() called remotely by thread " + Thread.currentThread().getName());
      }

      return remotingManager.getLocalRemoteHost();
   }

   @Override
   public int getLocalRemotePort() throws RemoteException
   {
      if (log.isTraceEnabled())
      {
         log.trace("getLocalRemotePort() called remotely by thread " + Thread.currentThread().getName());
      }

      return remotingManager.getLocalRemotePort();
   }
}
