package com.cerner.fsi.oen.remote;

import java.rmi.RemoteException;
import java.util.Set;

public interface DiscoveredRemotingManager extends RemoteRegistryReference
{
   RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException;

   void registerRemoteObject(RemoteObjectKey key, String discoveredRemotingManagerBindName, int remotePriority)
         throws RemoteException;

   void unregisterRemoteObject(RemoteObjectKey key, String discoveredRemotingManagerBindName) throws RemoteException;

   Set<LocalRegistration> getLocalRegistrations() throws RemoteException;

   void addDiscoveredRemotingManager(DiscoveredRemotingManager discoveredRemotingManager, String discoveredRemotingManagerBindName,
         Set<LocalRegistration> localRegistrations) throws RemoteException;

   void removeDiscoveredRemotingManager(String discoveredRemotingManagerBindName, Set<LocalRegistration> localRegistrations)
         throws RemoteException;

   void refreshDiscoveryRegistry(String discoveryRegistryRemoteHost, int discoveryRegistryRemotePort) throws RemoteException;

   String getBindName() throws RemoteException;
}
