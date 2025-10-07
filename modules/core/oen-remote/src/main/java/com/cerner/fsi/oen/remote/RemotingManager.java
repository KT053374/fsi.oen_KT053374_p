package com.cerner.fsi.oen.remote;

import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Set;

public interface RemotingManager extends RemoteRegistry
{
   void registerObject(RemoteObjectKey key, Remote object, int remotePriority) throws RemoteException;

   RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException;

   boolean connect() throws RemoteException;

   void disconnect() throws RemoteException, NotBoundException;

   boolean isConnecting();

   boolean isConnected();

   String getBindName();

   boolean isHostingDiscoveryRegistry();

   Set<String> getDiscoveredRemotingManagerBindNames();
}
