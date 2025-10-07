package com.cerner.fsi.oen.queue.model;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.zip.DataFormatException;

import org.apache.commons.lang.ArrayUtils;

import com.cerner.fsi.oen.common.util.ThreadPauser.ObjectMonitorThreadPauser;
import com.cerner.fsi.oen.model.endpoint.EndpointReference;
import com.cerner.fsi.oen.queue.dao.data.ContributorDo;
import com.cerner.fsi.oen.queue.dao.data.ListenerDo;
import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;
import com.cerner.fsi.oen.queue.i18n.OenQueueI18n;
import com.cerner.fsi.oen.queue.remote.RemoteManagedQueueListener;
import com.cerner.fsi.oen.queue.remote.RemoteManagedQueueListenerImpl;
import com.cerner.fsi.oen.remote.RemoteObjectKey;
import com.cerner.fsi.oen.remote.RemotingManager;

public abstract class BaseManagedQueueListener<Q extends QueueEntry, E extends QueueEntryDo, L extends ListenerDo, C extends ContributorDo>
      extends BaseManagedQueue<Q, E, L, C> implements ManagedQueueListener
{
   private static final int REMOTE_LISTENER_PRIORITY = 1;

   private volatile QueueEntry peekedQueueEntry;

   private final List<QueueEntry> nukedQueueEntries = new LinkedList<QueueEntry>();

   // Highest priority trigger list. Recovered triggers existed before the managed queue listener was opened.
   // Replays are also considered part of the recovered list, since they are replays of existing triggers.
   private final List<Long> recoveredTriggerIds = new LinkedList<Long>();

   // Second priority trigger list. Triggers from pending or recovered lists are moved to the 
   // scheduled list when their scheduled time is discovered to be in the future when the trigger's queue
   // entry is loaded.
   private final SortedMap<Long, Long> scheduledTriggerIds = new TreeMap<Long, Long>();

   // Absolute time in milliseconds from the epoch when the next scheduled trigger is to be processed.
   private volatile long nextScheduledTriggerTime;

   // Lowest priority trigger list. These are "real-time" triggers the managed queue listener receives just 
   // as they are written. Not to be confused with replay triggers, which are considered part of the recovered
   // trigger list.
   private final List<Long> pendingTriggerIds = new LinkedList<Long>();

   private final List<ManagedQueueListenerCallback> managedQueueListenerCallbacks = new LinkedList<ManagedQueueListenerCallback>();

   private final Set<String> contributorContexts = new HashSet<String>();

   private final Set<String> activeContributorContexts = new HashSet<String>();

   private final List<String> contributorContextsToClose = new LinkedList<String>();

   public BaseManagedQueueListener(EndpointReference endpoint, RemotingManager remotingManager)
   {
      super(endpoint, remotingManager);
   }

   @Override
   public String registerListener()
   {
      return registerListener0(true);
   }

   private String registerListener0(boolean forceRegistration)
   {
      synchronized (queueLock)
      {
         if (!retrieveListener())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenQueueI18n.get("oen.queue.listener.do_open.no_retrieve_listener", endpoint.getName(), getName()));
            }

            if (forceRegistration)
            {
               if (log.isTraceEnabled())
               {
                  log.trace(OenQueueI18n.get("oen.queue.listener.do_open.force_registration", endpoint.getName(), getName()));
               }

               if (listenerAlias == null)
               {
                  throw new NullPointerException("listenerAlias");
               }

               L listenerDo = managedQueueModel.createListenerDo(listenerAlias);
               managedQueueModel.getQueueListenerDao().add(listenerDo);

               if (log.isTraceEnabled())
               {
                  log.trace("listenerDo = " + listenerDo + "]");
               }

               this.listenerDo = listenerDo;
            }
            else
            {
               return null;
            }
         }
      }

      return listenerAlias;
   }

   @Override
   protected boolean retrieveListener()
   {
      synchronized (queueLock)
      {
         if (listenerDo != null)
         {
            if (log.isTraceEnabled())
            {
               log.trace("listenerDo = " + listenerDo + "]");
            }

            return true;
         }

         if (listenerAlias == null)
         {
            listenerAlias = ManagedQueueListenerUtil.deriveListenerAlias(endpoint);
            if (listenerAlias == null)
            {
               return false;
            }
         }

         L listenerDo = managedQueueModel.getQueueListenerDao().findByAlias(listenerAlias);
         if (listenerDo == null)
         {
            return false;
         }

         if (log.isTraceEnabled())
         {
            log.trace("listenerDo = " + listenerDo + "]");
         }

         this.listenerDo = listenerDo;

         return true;
      }
   }

   @Override
   protected void doOpen() throws QueueException
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock";

      if (registerListener0(forceRegistration) == null)
      {
         throw new QueueException(OenQueueI18n.get("oen.queue.listener.err.unregistered_listener", endpoint.getName()), this);
      }

      updateListener();

      try
      {
         remotingManager.registerObject(new RemoteObjectKey(listenerAlias, RemoteManagedQueueListener.class),
               new RemoteManagedQueueListenerImpl(this), REMOTE_LISTENER_PRIORITY);
      }
      catch (RemoteException re)
      {
         throw new QueueException(re, this);
      }

      loadTriggerIds();
   }

   private void updateListener()
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock";

      L listenerDo = managedQueueModel.getQueueListenerDao().findByAlias(listenerAlias);
      listenerDo.setCompressionLevel(compressionLevel);
      listenerDo.setChunkSize(compressionChunkSize);

      managedQueueModel.getQueueListenerDao().update(listenerDo);
   }

   private void loadTriggerIds()
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock";

      List<Long> triggerIds = doLoadTriggerIds();

      recoveredTriggerIds.addAll(triggerIds);
   }

   protected abstract List<Long> doLoadTriggerIds();

   @Override
   protected int initSize()
   {
      return recoveredTriggerIds.size();
   }

   @Override
   protected void doClose() throws QueueException
   {
      try
      {
         remotingManager.unregisterObject(new RemoteObjectKey(listenerAlias, RemoteManagedQueueListener.class));
      }
      catch (RemoteException re)
      {
         throw new QueueException(re, this);
      }

      peekedQueueEntry = null;
      nukedQueueEntries.clear();
      pendingTriggerIds.clear();
      recoveredTriggerIds.clear();
      listenerDo = null;
      contributorContexts.clear();
      activeContributorContexts.clear();
      contributorContextsToClose.clear();
   }

   @Override
   public boolean dequeueCheck()
   {
      synchronized (queueLock)
      {
         return !isOpen() || pendingTriggerIds.iterator().hasNext() || recoveredTriggerIds.iterator().hasNext(); // this could just check the sizes instead of getting an iterator.
      }
   }

   @Override
   public QueueEntry dequeuePeek(long timeout) throws QueueException, InterruptedException
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.listener.dequeue_peek", endpoint.getName()));
      }

      QueueEntry queueEntry = null;

      synchronized (queueLock)
      {
         if (!isOpen())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenQueueI18n.get("oen.queue.listener.err.not_open", endpoint.getName()), this);
            }

            return null;
         }

         if(peekedQueueEntry != null)
         {
            return peekedQueueEntry; 
         }
         
         queueEntry = peekQueue(timeout);

         // The queue entry will be null if an active contributor context wasn't found when a
         // synthetic queue entry would have been created because of a synthetic trigger.
         if (queueEntry != null)
         {
            peekedQueueEntry = queueEntry;
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.dequeue_peek.complete", endpoint.getName(), queueEntry));
      }

      return queueEntry;
   }

   private QueueEntry peekQueue(long timeout) throws InterruptedException, QueueException
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock.";

      QueueEntry queueEntry = null;

      // Continue listening for queue entries, skipping null queue entries that signify a
      // synthetic queue entry without an associated active contributor context.
      while (queueEntry == null)
      {
         long nextTimeout = timeout;
         
         //recalculate the timeout every time just in case a new trigger was scheduled
         if(nextScheduledTriggerTime > 0)
         {
            nextTimeout = nextScheduledTriggerTime - System.currentTimeMillis();
            
            //in the off case that an actual timeout value was passed in, check for the min of the two
            if(timeout != -1)
            {
               nextTimeout = Math.min(timeout, nextTimeout);
            }
            
            //Because something is scheduled, an infinite timeout wait (<=0) should be dis-allowed - hence the imposed min of 1
            if(nextTimeout <= 0)
            {
               nextTimeout = 1;
            }
         }
         
         waitForTriggers(nextTimeout);

         if (!isOpen())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenQueueI18n.get("oen.queue.listener.err.not_open", endpoint.getName()), this);
            }

            return null;
         }

         final long currentTime = System.currentTimeMillis();

         final Collection<Long> triggerList;
         final long triggerId;
         final boolean scheduled;

         // Recovered triggers (triggered before open, or replayed) have highest priority.
         if (recoveredTriggerIds.size() > 0)
         {
            triggerList = recoveredTriggerIds;
            triggerId = recoveredTriggerIds.get(0);
            scheduled = false;
         }
         // Scheduled (deferred or triggered for a future time now past) have the next priority.
         else if (scheduledTriggerIds.size() > 0 && currentTime >= nextScheduledTriggerTime)
         {
            triggerList = scheduledTriggerIds.values();
            triggerId = scheduledTriggerIds.get(nextScheduledTriggerTime);
            scheduled = true;
         }
         // Pending (triggered while open) triggers have the final priority.
         else if (pendingTriggerIds.size() > 0)
         {
            triggerList = pendingTriggerIds;
            triggerId = pendingTriggerIds.get(0);
            scheduled = false;
         }
         else
         {
            // There are no triggers available.
            return null;
         }

         QueueException exception = null;
         try
         {
            queueEntry = getNextQueueEntry(triggerId, triggerList, scheduled);
         }
         catch (QueueException qe)
         {
            exception = qe;
         }
         catch (Exception e)
         {
            exception = new QueueException(e, this);
         }

         if (exception != null)
         {
            throw exception;
         }
      }

      return queueEntry;
   }

   @Override
   public QueueEntry dequeueNuke(long timeout) throws QueueException, InterruptedException
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.listener.dequeue_nuke", endpoint.getName()));
      }

      QueueEntry queueEntry = null;

      synchronized (queueLock)
      {
         if (!isOpen())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenQueueI18n.get("oen.queue.listener.err.not_open", endpoint.getName()), this);
            }

            return null;
         }

         if (peekedQueueEntry != null)
         {
            queueEntry = peekedQueueEntry;
         }
         else
         {
            queueEntry = peekQueue(timeout);
         }

         if (queueEntry != null)
         {
            if (recoveredTriggerIds.size() > 0 && recoveredTriggerIds.get(0).equals(queueEntry.getTriggerId()))
            {
               recoveredTriggerIds.remove(0);
            }
            else if (pendingTriggerIds.size() > 0 && pendingTriggerIds.get(0).equals(queueEntry.getTriggerId()))
            {
               pendingTriggerIds.remove(0);
            }
            else if (nextScheduledTriggerTime > 0 && scheduledTriggerIds.size() > 0
                  && scheduledTriggerIds.get(nextScheduledTriggerTime).equals(queueEntry.getTriggerId()))
            {
               scheduledTriggerIds.remove(nextScheduledTriggerTime);

               // Anticipate the next scheduled trigger time.
               if (scheduledTriggerIds.size() > 0)
               {
                  nextScheduledTriggerTime = scheduledTriggerIds.firstKey();
               }
               else
               {
                  nextScheduledTriggerTime = 0;
               }
            }
            else
            {
               log.warn(OenQueueI18n.get("oen.queue.listener.entry_missing", endpoint.getName(), queueEntry.getTriggerId()));
            }

            peekedQueueEntry = null;

            // Synthetic queue entries when nuked are intrinsically committed.
            if (!(queueEntry instanceof ContributorClosureQueueEntry))
            {
               nukedQueueEntries.add(queueEntry);
            }
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.dequeue_nuke.complete", endpoint.getName(), queueEntry));
      }

      return queueEntry;
   }

   @Override
   public List<QueueEntry> dequeueNuke(List<QueueEntry> queueEntries) throws QueueException
   {
      if (queueEntries.size() == 0)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenQueueI18n.get("oen.queue.listener.err.dequeue_nuke_multiple.none", endpoint.getName()));
         }

         return queueEntries;
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.listener.dequeue_nuke_multiple", endpoint.getName(), queueEntries));
      }

      synchronized (queueLock)
      {
         if (!isOpen())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenQueueI18n.get("oen.queue.listener.err.not_open", endpoint.getName()), this);
            }

            return null;
         }

         if (scheduledTriggerIds.isEmpty() && pendingTriggerIds.isEmpty() && recoveredTriggerIds.isEmpty())
         {
            throw new IllegalStateException(OenQueueI18n.get("oen.queue.listener.err.dequeue_nuke_multiple.no_loaded_entries",
                  endpoint.getName()));
         }

         for (QueueEntry queueEntry : queueEntries)
         {
            long triggerId = queueEntry.getTriggerId();

            boolean removed = removeTrigger(triggerId, false);

            if (removed)
            {
               nukedQueueEntries.add(queueEntry);
            }
            else
            {
               throw new IllegalStateException(OenQueueI18n.get("oen.queue.listener.err.dequeue_nuke_multiple.entry_not_found",
                     endpoint.getName(), queueEntry, pendingTriggerIds));
            }

            if (queueEntry == peekedQueueEntry)
            {
               peekedQueueEntry = null;
            }
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.dequeue_nuke_multiple.complete", endpoint.getName(), queueEntries));
      }

      return queueEntries;
   }

   @Override
   public void commitNuked(final long triggerId, final ManagedQueueStatus managedQueueStatus) throws QueueException
   {
      commitNuked(triggerId, managedQueueStatus, -1, -1);
   }
   
   private void commitNuked(final long triggerId, final ManagedQueueStatus managedQueueStatus, final long scheduledTime, final long updateStartDateTime) throws QueueException
   {
      if (!isOpen())
      {
         throw new QueueException(OenQueueI18n.get("oen.queue.listener.err.not_open", endpoint.getName()), this);
      }

      // Cannot commit synthetic trigger.
      if (triggerId == -1)
      {
         return;
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.listener.confirm_nuked", endpoint.getName(), triggerId));
      }

      synchronized (queueLock)
      {
         QueueEntry commitEntry = null;
         for (QueueEntry nukedQueueEntry : nukedQueueEntries)
         {
            if (triggerId == nukedQueueEntry.getTriggerId())
            {
               commitEntry = nukedQueueEntry;
               if(scheduledTime > 0)
               {
                  commitEntry.setScheduledTime(scheduledTime);
               }
               if(updateStartDateTime > 0)
               {
                  commitEntry.setUpdateStartTime(updateStartDateTime);
               }
               break;
            }
         }

         if (commitEntry == null)
         {
            throw new IllegalArgumentException(OenQueueI18n.get("oen.queue.listener.err.not_nuked", endpoint.getName(), triggerId));
         }

         doCommitNuked(commitEntry, managedQueueStatus);

         size--;

         nukedQueueEntries.remove(commitEntry);
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.confirm_nuked.complete", endpoint.getName(), triggerId, size));
      }
   }

   @Override
   public void deferNuked(long triggerId, long scheduledTime, long updateStartDateTime) throws QueueException
   {
      commitNuked(triggerId, ManagedQueueStatus.UNPROCESSED, scheduledTime, updateStartDateTime);
      trigger(new long[]{triggerId});
   }

   @Override
   public boolean trigger(long[] triggerIds)
   {
      if (!isOpen())
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenQueueI18n.get("oen.queue.listener.err.not_open", endpoint.getName()));
         }

         return false;
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.listener.trigger", endpoint.getName(), Arrays.toString(triggerIds)));
      }

      synchronized (queueLock)
      {
         if (triggerIds != null)
         {
            if (triggerIds.length > 0)
            {
               // Add to the end of the pending trigger list.
               for (long triggerId : triggerIds)
               {
                  if(triggerId != -1)
                  {
                     pendingTriggerIds.add(triggerId);
   
                     size++;
                  }
                  else
                  {
                     if (log.isTraceEnabled())
                     {
                        log.trace("[skipping to trigger passed id for [endpoint : " + endpoint.getName() + " passed id : " + triggerId + "]]");
                     }
                  }
               }
            }

            // Notify thread waiting for new queue entries.
            queueLock.notify();

            for (ManagedQueueListenerCallback callback : managedQueueListenerCallbacks)
            {
               callback.onTrigger(triggerIds, this);
            }
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.trigger.complete", endpoint.getName(), Arrays.toString(triggerIds), size));
      }

      return true;
   }

   @Override
   public boolean openContributorContext(String contributorName)
   {
      if (!isOpen())
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenQueueI18n.get("oen.queue.listener.err.not_open", endpoint.getName()));
         }

         return false;
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.listener.close_contributor_context", endpoint.getName(), contributorName));
      }

      synchronized (queueLock)
      {
         int removeContributorContextPos = -1;

         // Cancel a pending close operation if it's found.
         for (ListIterator<String> contributorContextToCloseIt = contributorContextsToClose.listIterator(); contributorContextToCloseIt.hasNext();)
         {
            if (contributorName.equals(contributorContextToCloseIt.next()))
            {
               removeContributorContextPos = contributorContextToCloseIt.previousIndex();

               // Remove the corresponding synthetic trigger id.
               int foundTriggerCount = 0;
               for (ListIterator<Long> pendingTriggerIdsIt = pendingTriggerIds.listIterator(); pendingTriggerIdsIt.hasNext();)
               {
                  long pendingTriggerId = pendingTriggerIdsIt.next();
                  if (pendingTriggerId == -1)
                  {
                     if (removeContributorContextPos == foundTriggerCount++)
                     {
                        pendingTriggerIdsIt.remove();
                        break;
                     }
                  }
               }
            }
         }

         if (removeContributorContextPos > -1)
         {
            contributorContextsToClose.remove(removeContributorContextPos);
         }
         contributorContexts.add(contributorName);
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.close_contributor_context.complete", endpoint.getName(), contributorName,
               size));
      }

      return true;
   }

   @Override
   public boolean isContributorContextOpen(String contributorName)
   {
      synchronized (queueLock)
      {
         return contributorContexts.contains(contributorName);
      }
   }

   @Override
   public boolean isContributorContextActive(String contributorName)
   {
      synchronized (queueLock)
      {
         return activeContributorContexts.contains(contributorName);
      }
   }

   @Override
   public boolean closeContributorContext(String contributorName)
   {
      if (!isOpen())
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenQueueI18n.get("oen.queue.listener.err.not_open", endpoint.getName()));
         }

         return false;
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.listener.close_contributor_context", endpoint.getName(), contributorName));
      }

      synchronized (queueLock)
      {
         // Cannot close a contributor context that wasn't opened.
         if (!contributorContexts.contains(contributorName))
         {
            return false;
         }

         // Cannot schedule a second close for the contributor context.
         if (contributorContextsToClose.contains(contributorName))
         {
            return false;
         }

         // Add a synthetic trigger id to denote a close contributor queue entry is to be
         // created.
         pendingTriggerIds.add(new Long(-1));

         // Add the contributor name to the list of contributors to close when the synthetic
         // trigger id is dequeued.
         contributorContextsToClose.add(contributorName);

         // Notify thread waiting for new queue entries.
         queueLock.notify();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.close_contributor_context.complete", endpoint.getName(), contributorName,
               size));
      }

      return true;
   }

   private QueueEntry getNextQueueEntry(long triggerId, Collection<Long> triggerList, boolean scheduled) throws QueueException
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock.";

      QueueEntry queueEntry;

      // Create a synthetic queue entry to signify a closed contributor context.
      if (triggerId == -1)
      {
         final String contributorName = contributorContextsToClose.size() > 0 ? contributorContextsToClose.remove(0) : null;

         // Only want to create a synthetic queue entry if it is an active contributor context
         // (there was previous non-synthetic queue entries dequeued).
         if (contributorName != null && activeContributorContexts.contains(contributorName))
         {
            queueEntry = new ContributorClosureQueueEntry();
            queueEntry.setContributorName(contributorName);
            queueEntry.setListenerEndpointName(listenerAlias);

            activeContributorContexts.remove(contributorName);
         }
         else
         {
            // Remove the synthetic trigger.
            removeTrigger(triggerId, triggerList, false);

            // Return a null queue entry to indicate to wait for another trigger.
            return null;
         }
      }
      else
      {
         QueueEntryDo queueEntryDo = managedQueueModel.getQueueEntryDao().findByTriggerId(triggerId);
         if (queueEntryDo == null)
         {
            throw new QueueException(OenQueueI18n.get("oen.queue.listener.err.invalid_trigger_id", endpoint.getName(), triggerId),
                  this);
         }

         try
         {
            queueEntry = managedQueueModel.createQueueEntry(queueEntryDo);
         }
         catch (ClassNotFoundException cnfe)
         {
            throw new QueueException(cnfe, this);
         }
         catch (IOException ioe)
         {
            throw new QueueException(ioe, this);
         }
         catch (DataFormatException dfe)
         {
            throw new QueueException(dfe, this);
         }

         // Check if the entry is to be processed still.  Should not happen normally, but it is possible.
         if (!ManagedQueueStatus.UNPROCESSED.equals(queueEntry.getStatus()))
         {
            boolean removed = removeTrigger(triggerId, true);
            if (!removed)
            {
               log.trace(OenQueueI18n.get("oen.queue.listener.entry_missing", endpoint.getName(), triggerId));
            }

            if (log.isTraceEnabled())
            {
               log.trace(OenQueueI18n.get("oen.queue.listener.entry_already_removed", endpoint.getName(), triggerId));
            }

            long[] triggerIds = new long[] { triggerId };
            for (ManagedQueueListenerCallback callback : managedQueueListenerCallbacks)
            {
               callback.onNuke(triggerIds, this);
            }

            // Return a null queue entry to indicate to wait for another trigger.
            return null;
         }

         final long currentTime = System.currentTimeMillis();

         // Move the queue entry to the scheduled trigger list if the scheduled time is in the future.
         if (queueEntry.getScheduledTime() > currentTime)
         {
            // Remove from existing list.
            boolean removed = removeTrigger(triggerId, triggerList, false);
            if (!removed)
            {
               log.trace(OenQueueI18n.get("oen.queue.listener.entry_missing", endpoint.getName(), triggerId));
            }
            
            //just in case it's already in the scheduled list, remove the old entry before adding the new one
            removeTrigger(triggerId, scheduledTriggerIds.values(), false);

            long scheduledTimeSlot = queueEntry.getScheduledTime();

            // Add to the scheduled list at the next available scheduled time.
            if (scheduledTriggerIds.containsKey(scheduledTimeSlot))
            {
               // Loop through already scheduled times, incrementing scheduled time by 1 ms to find the next open "slot".
               for (Iterator<Long> existingScheduledTimeSlotsIt = scheduledTriggerIds.tailMap(scheduledTimeSlot)
                     .keySet()
                     .iterator(); existingScheduledTimeSlotsIt.hasNext()
                     && existingScheduledTimeSlotsIt.next() == scheduledTimeSlot; scheduledTimeSlot++)
                  ;
            }

            // Move trigger to scheduled list at the open time slot.
            scheduledTriggerIds.put(scheduledTimeSlot, triggerId);

            // Next scheduled trigger time might have been updated.
            nextScheduledTriggerTime = scheduledTriggerIds.firstKey();

            // Return a null queue entry to indicate to wait for another trigger.
            return null;
         }

         String contributorName = queueEntry.getContributorName();

         // The contributor context has not been opened yet.
         if (!contributorContexts.contains(contributorName))
         {
            openContributorContext(contributorName);
         }

         // Because a queue entry for this contributor context was read, the contributor context is
         // now considered active until it is closed.
         if (!activeContributorContexts.contains(contributorName))
         {
            activeContributorContexts.add(contributorName);
         }
      }

      return queueEntry;
   }

   protected abstract void doCommitNuked(QueueEntry queueEntry, ManagedQueueStatus managedQueueStatus) throws QueueException;

   @Override
   public List<QueueEntry> getNuked()
   {
      synchronized (queueLock)
      {
         return new ArrayList<QueueEntry>(nukedQueueEntries);
      }
   }

   @Override
   public String getName()
   {
      return getListenerAlias();
   }

   @Override
   public void setCompressionLevel(int compressionLevel)
   {
      this.compressionLevel = compressionLevel;
   }

   @Override
   public void setCompressionChunkSize(int compressionChunkSize)
   {
      this.compressionChunkSize = compressionChunkSize;
   }

   @Override
   public void setListenerMetadata(String key, String value)
   {
      synchronized (queueLock)
      {
         if (listenerDo == null)
         {
            retrieveListener();
         }

         if (listenerDo != null)
         {
            listenerDo.setListenerProperty(key, value);
         }
         else
         {
            throw new IllegalStateException();
         }
      }
   }

   @Override
   public void addManagedQueueListenerCallback(ManagedQueueListenerCallback callback)
   {
      synchronized (queueLock)
      {
         managedQueueListenerCallbacks.add(callback);
      }
   }

   @Override
   public void removeManagedQueueListenerCallback(ManagedQueueListenerCallback callback)
   {
      synchronized (queueLock)
      {
         managedQueueListenerCallbacks.remove(callback);
      }
   }

   private void waitForTriggers(long timeout) throws InterruptedException
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock";

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.dequeue_peek.wait", endpoint.getName()));
      }

      new ObjectMonitorThreadPauser(queueLock)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return dequeueCheck();
         }
      }.pause(timeout);
   }

   @Override
   public long[] suspendTriggers(long[] triggerIds) throws QueueException
   {
      List<Long> suspendable = new ArrayList<Long>(triggerIds.length);
      long[] suspendableTriggers = null;

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.listener.suspend", endpoint.getName(), Arrays.toString(triggerIds)));
      }

      synchronized (queueLock)
      {
         for (long triggerId : triggerIds)
         {
            if (triggerId == 0)
            {
               continue;
            }
            if (!isNuked(triggerId))
            {
               suspendable.add(triggerId);
            }
            else
            {
               log.info(OenQueueI18n.get("oen.queue.listener.suspend.inflight", endpoint.getName(), triggerId));
            }
         }

         suspendableTriggers = ArrayUtils.toPrimitive(suspendable.toArray(new Long[suspendable.size()]));

         if (suspendableTriggers.length > 0)
         {
            doSuspendTriggers(suspendableTriggers);

            for (long triggerId : suspendableTriggers)
            {
               removeTrigger(triggerId, true);
            }

            for (ManagedQueueListenerCallback callback : managedQueueListenerCallbacks)
            {
               callback.onSuspend(suspendableTriggers, this);
            }
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.suspend.complete", endpoint.getName(),
               ArrayUtils.toString(suspendableTriggers), size));
      }

      return suspendableTriggers;
   }

   @Override
   public long[] skipTriggers(long[] triggerIds) throws QueueException
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.listener.skip", endpoint.getName(), Arrays.toString(triggerIds)));
      }

      if (triggerIds == null || triggerIds.length == 0)
      {
         return triggerIds;
      }

      List<Long> skipable = new ArrayList<Long>(triggerIds.length);
      long[] skipableTriggers = null;

      synchronized (queueLock)
      {
         for (long triggerId : triggerIds)
         {
            if (triggerId == 0)
            {
               continue;
            }

            if (!isNuked(triggerId))
            {
               skipable.add(triggerId);
            }
            else
            {
               log.info(OenQueueI18n.get("oen.queue.listener.skip.inflight", endpoint.getName(), triggerId));
            }
         }

         skipableTriggers = ArrayUtils.toPrimitive(skipable.toArray(new Long[skipable.size()]));
         if (skipableTriggers.length > 0)
         {
            doSkipTriggers(skipableTriggers);

            for (long triggerId : skipableTriggers)
            {
               removeTrigger(triggerId, true);
            }

            for (ManagedQueueListenerCallback callback : managedQueueListenerCallbacks)
            {
               callback.onManualSkip(skipableTriggers, this);
            }
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.skip.complete", endpoint.getName(), ArrayUtils.toString(skipableTriggers),
               size));
      }

      return skipableTriggers;
   }

   @Override
   public long[] nukeTriggers(long[] triggerIds) throws QueueException
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.listener.nuke", endpoint.getName(), Arrays.toString(triggerIds)));
      }

      if (triggerIds == null || triggerIds.length == 0)
      {
         return triggerIds;
      }

      List<Long> nukeable = new ArrayList<Long>(triggerIds.length);
      long[] nukeableTriggers = null;

      synchronized (queueLock)
      {
         for (long triggerId : triggerIds)
         {
            if (triggerId == 0)
            {
               continue;
            }

            if (!isNuked(triggerId))
            {
               nukeable.add(triggerId);
            }
            else
            {
               log.info(OenQueueI18n.get("oen.queue.listener.nuke.inflight", endpoint.getName(), triggerId));
            }
         }

         nukeableTriggers = ArrayUtils.toPrimitive(nukeable.toArray(new Long[nukeable.size()]));

         if (nukeableTriggers.length > 0)
         {
            doNukeTriggers(nukeableTriggers);

            for (long triggerId : nukeableTriggers)
            {
               removeTrigger(triggerId, true);
            }

            for (ManagedQueueListenerCallback callback : managedQueueListenerCallbacks)
            {
               callback.onNuke(nukeableTriggers, this);
            }
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.nuke.complete", endpoint.getName(), Arrays.toString(nukeableTriggers), size));
      }

      return nukeableTriggers;
   }

   @Override
   public long[] replayTriggers(long[] triggerIds) throws QueueException
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.listener.replay", endpoint.getName(), Arrays.toString(triggerIds)));
      }

      if (triggerIds == null || triggerIds.length < 1)
      {
         return triggerIds;
      }

      List<Long> successfulTriggers = new ArrayList<Long>(triggerIds.length);
      long[] replayableTriggers = null;

      synchronized (queueLock)
      {
         // Add to the end of the pending trigger list.
         for (long triggerId : triggerIds)
         {
            if (triggerId == 0)
            {
               continue;
            }

            boolean skipReplay = false;
            if (recoveredTriggerIds.contains(triggerId) || pendingTriggerIds.contains(triggerId))
            {
               skipReplay = true;
            }

            Iterator<QueueEntry> iterator = nukedQueueEntries.iterator();
            while (iterator.hasNext())
            {
               QueueEntry entry = iterator.next();
               if (entry.getTriggerId() == triggerId)
               {
                  skipReplay = true;
                  break;
               }
            }

            if (skipReplay)
            {
               if (log.isTraceEnabled())
               {
                  log.trace("Skipping replay of trigger id " + triggerId
                        + " since it is currently in the comchannel queue. Endpoint: " + endpoint.getName());
               }
            }
            else
            {
               successfulTriggers.add(triggerId);
            }
         }

         replayableTriggers = ArrayUtils.toPrimitive((Long[]) successfulTriggers.toArray(new Long[successfulTriggers.size()]));

         if (replayableTriggers.length > 0)
         {
            doReplayTriggers(replayableTriggers);

            // Only add to the memory queue if the queue is already open.  Note that since we have 
            // a lock on the queue, no other thread can open it while we are working.
            if (isOpen())
            {
               recoveredTriggerIds.addAll(successfulTriggers);
               size += successfulTriggers.size();

               // Notify thread waiting for new queue entries.
               queueLock.notify();
            }

            if (managedQueueListenerCallbacks.size() > 0)
            {
               for (ManagedQueueListenerCallback callback : managedQueueListenerCallbacks)
               {
                  callback.onReplay(replayableTriggers, this);
               }
            }
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.listener.replay.complete", endpoint.getName(), Arrays.toString(replayableTriggers),
               size));
      }

      return replayableTriggers;
   }

   private boolean isNuked(long triggerId)
   {
      if (peekedQueueEntry != null && triggerId == peekedQueueEntry.getTriggerId())
      {
         return true;
      }

      if (nukedQueueEntries.size() > 0)
      {
         for (QueueEntry entry : nukedQueueEntries)
         {
            if (entry.getTriggerId() == triggerId)
            {
               return true;
            }
         }
      }
      return false;

   }

   private boolean removeTrigger(long triggerId, boolean decrementSize)
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock.";

      // Only attempt to remove from the queue if the queue is open.
      if (!isOpen())
      {
         return false;
      }

      // Attempt removing from the lists, in order of most common usage.
      boolean removed;

      removed = removeTrigger(triggerId, pendingTriggerIds, decrementSize);

      if (!removed)
      {
         removed = removeTrigger(triggerId, recoveredTriggerIds, decrementSize);
      }

      if (!removed && nextScheduledTriggerTime > 0)
      {
         removed = removeTrigger(triggerId, scheduledTriggerIds.values(), decrementSize);
      }

      return removed;
   }

   private boolean removeTrigger(long triggerId, Collection<Long> triggerList, boolean decrementSize)
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock.";

      if (triggerList != null && triggerList.size() > 0)
      {
         Iterator<Long> iterator = triggerList.iterator();
         while (iterator.hasNext())
         {
            if (triggerId == iterator.next())
            {
               iterator.remove();

               if (decrementSize)
               {
                  size--;
               }

               return true;
            }
         }
      }
      return false;
   }

   protected abstract void doSuspendTriggers(long[] triggerIds) throws QueueException;

   protected abstract void doSkipTriggers(long[] triggerIds) throws QueueException;

   protected abstract void doNukeTriggers(long[] triggerIds) throws QueueException;

   protected abstract void doReplayTriggers(long[] triggerIds) throws QueueException;

   protected boolean verifyQueueEntryUnprocessed(QueueEntryDo entryDo)
   {
      return true;
   }
}
