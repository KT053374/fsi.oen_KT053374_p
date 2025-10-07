package com.cerner.fsi.oen.remote;

import java.rmi.RemoteException;

public interface DiscoveryRegistry extends RemoteRegistry
{
   void refresh() throws RemoteException;
}
