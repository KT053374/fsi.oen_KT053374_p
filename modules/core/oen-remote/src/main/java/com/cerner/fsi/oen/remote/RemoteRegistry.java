package com.cerner.fsi.oen.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteRegistry extends RemoteRegistryReference
{
   int DEFAULT_REMOTE_PRIORITY = 1;

   void registerObject(RemoteObjectKey key, Remote object) throws RemoteException;

   void unregisterObject(RemoteObjectKey key) throws RemoteException;
   
   void clearLocalRegistrations() throws RemoteException;
}
