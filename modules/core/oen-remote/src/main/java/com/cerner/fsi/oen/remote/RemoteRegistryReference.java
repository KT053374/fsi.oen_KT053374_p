package com.cerner.fsi.oen.remote;

import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Set;

public interface RemoteRegistryReference extends Remote
{
   RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException, NotBoundException;

   Set<LocalRegistration> getLocalRegistrations() throws RemoteException;

   String getLocalRemoteHost() throws RemoteException;

   int getLocalRemotePort() throws RemoteException;
}
