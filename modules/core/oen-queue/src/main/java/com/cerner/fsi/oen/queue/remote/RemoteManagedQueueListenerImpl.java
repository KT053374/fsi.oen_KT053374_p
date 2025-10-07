package com.cerner.fsi.oen.queue.remote;

import java.rmi.RemoteException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.queue.i18n.OenQueueI18n;
import com.cerner.fsi.oen.queue.model.ManagedQueueListener;
import com.cerner.fsi.oen.queue.model.QueueException;

public class RemoteManagedQueueListenerImpl implements RemoteManagedQueueListener
{
   protected static final Logger log = LoggerFactory.getLogger(RemoteManagedQueueListenerImpl.class);
   private static final long[] EMPTY_LIST = new long[0];
   private final ManagedQueueListener listener;

   public RemoteManagedQueueListenerImpl(ManagedQueueListener listener)
   {
      this.listener = listener;
   }

   public int getSize() throws RemoteException
   {
      return listener.getSize();
   }

   public boolean trigger(long[] triggerIds) throws RemoteException
   {
      return listener.trigger(triggerIds);
   }

   public boolean openContributorContext(String contributorName) throws RemoteException
   {
      return listener.openContributorContext(contributorName);
   }

   public boolean closeContributorContext(String contributorName) throws RemoteException
   {
      return listener.closeContributorContext(contributorName);
   }

   @Override
   public long[] suspendTriggers(long[] triggerIds) throws RemoteException
   {
      try
      {
         return listener.suspendTriggers(triggerIds);
      }
      catch (QueueException e)
      {
         log.error(OenQueueI18n.get("oen.queue.listener.err.suspend", listener.getListenerAlias()), e);
         return EMPTY_LIST;
      }
   }

   @Override
   public long[] skipTriggers(long[] triggerIds) throws RemoteException
   {
      try
      {
         return listener.skipTriggers(triggerIds);
      }
      catch (QueueException e)
      {
         log.error(OenQueueI18n.get("oen.queue.listener.err.skip", listener.getListenerAlias()), e);
         return EMPTY_LIST;
      }
   }

   @Override
   public long[] nukeTriggers(long[] triggerIds) throws RemoteException
   {
      try
      {
         return listener.nukeTriggers(triggerIds);
      }
      catch (QueueException e)
      {
         log.error(OenQueueI18n.get("oen.queue.listener.err.nuke", listener.getListenerAlias()), e);
         return EMPTY_LIST;
      }
   }

   @Override
   public long[] replayTriggers(long[] triggerIds) throws RemoteException
   {
      try
      {
         return listener.replayTriggers(triggerIds);
      }
      catch (QueueException e)
      {
         log.error(OenQueueI18n.get("oen.queue.listener.err.replay", listener.getListenerAlias()), e);
         return EMPTY_LIST;
      }
   }
}
