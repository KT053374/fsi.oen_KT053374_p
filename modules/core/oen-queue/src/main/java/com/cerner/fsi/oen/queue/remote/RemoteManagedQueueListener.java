package com.cerner.fsi.oen.queue.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteManagedQueueListener extends Remote
{
   int getSize() throws RemoteException;

   boolean trigger(long[] triggerIds) throws RemoteException;

   boolean openContributorContext(String contributorName) throws RemoteException;

   boolean closeContributorContext(String contributorName) throws RemoteException;
   
   long[] suspendTriggers(long[] triggerIds) throws RemoteException;
   
   long[] skipTriggers(long[] triggerIds) throws RemoteException;
   
   long[] nukeTriggers(long[] triggerIds) throws RemoteException;
   
   long[] replayTriggers(long[] triggerIds) throws RemoteException;
}
