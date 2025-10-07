package com.cerner.fsi.oen.remote;

import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RemoteDiscoveryRegistry implements DiscoveryRegistry
{
   private static final Logger log = LoggerFactory.getLogger(RemoteDiscoveryRegistry.class);

   private final LocalDiscoveryRegistry discoveryRegistry;

   public RemoteDiscoveryRegistry(LocalDiscoveryRegistry discoveryRegistry)
   {
      this.discoveryRegistry = discoveryRegistry;
   }

   public void registerObject(RemoteObjectKey key, Remote object) throws RemoteException
   {
      if (log.isTraceEnabled())
      {
         log.trace("registerObject() called remotely by thread " + Thread.currentThread().getName());
      }

      discoveryRegistry.remoteRegisterObject(key, object);
   }

   public RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException, NotBoundException
   {
      if (log.isTraceEnabled())
      {
         log.trace("retrieveObject() called remotely by thread " + Thread.currentThread().getName());
      }

      return discoveryRegistry.retrieveObject(key);
   }

   public void unregisterObject(RemoteObjectKey key) throws RemoteException
   {
      if (log.isTraceEnabled())
      {
         log.trace("unregisterObject() called remotely by thread " + Thread.currentThread().getName());
      }

      discoveryRegistry.remoteUnregisterObject(key);
   }

   public Set<LocalRegistration> getLocalRegistrations() throws RemoteException
   {
      if (log.isTraceEnabled())
      {
         log.trace("getLocalRegistrations() called remotely by thread " + Thread.currentThread().getName());
      }

      return discoveryRegistry.getLocalRegistrations();
   }

   public void clearLocalRegistrations() throws RemoteException
   {
      throw new UnsupportedOperationException();
   }

   @Override
   public void refresh()
   {
      throw new UnsupportedOperationException();
   }

   @Override
   public String getLocalRemoteHost() throws RemoteException
   {
      if (log.isTraceEnabled())
      {
         log.trace("getLocalRemoteHost() called remotely by thread " + Thread.currentThread().getName());
      }

      return discoveryRegistry.getLocalRemoteHost();
   }

   public int getLocalRemotePort() throws RemoteException
   {
      if (log.isTraceEnabled())
      {
         log.trace("getLocalRemotePort() called remotely by thread " + Thread.currentThread().getName());
      }

      return discoveryRegistry.getLocalRemotePort();
   }
}
