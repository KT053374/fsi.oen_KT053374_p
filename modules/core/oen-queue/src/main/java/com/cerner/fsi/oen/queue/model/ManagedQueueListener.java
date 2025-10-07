package com.cerner.fsi.oen.queue.model;

import java.util.List;

import com.cerner.fsi.oen.common.state.Nameable;

public interface ManagedQueueListener extends ManagedQueue, Nameable
{
   String registerListener();

   boolean dequeueCheck();

   QueueEntry dequeuePeek(long timeout) throws QueueException, InterruptedException;

   QueueEntry dequeueNuke(long timeout) throws QueueException, InterruptedException;

   List<QueueEntry> dequeueNuke(List<QueueEntry> queueEntries) throws QueueException;

   void commitNuked(long triggerId, ManagedQueueStatus managedQueueStatus) throws QueueException;

   void deferNuked(long triggerId, long scheduledTime, long updateStartDateTime) throws QueueException;

   boolean trigger(long[] triggerIds);

   boolean openContributorContext(String contributorName);

   boolean isContributorContextOpen(String contributorName);

   boolean isContributorContextActive(String contributorName);

   boolean closeContributorContext(String contributorName);

   List<QueueEntry> getNuked();

   void setListenerAlias(String listenerAlias);

   void setCompressionLevel(int compressionLevel);

   void setCompressionChunkSize(int compressionChunkSize);

   void addManagedQueueListenerCallback(ManagedQueueListenerCallback callback);

   void removeManagedQueueListenerCallback(ManagedQueueListenerCallback callback);

   void setListenerMetadata(String key, String value);

   long[] suspendTriggers(long[] triggerIds) throws QueueException;

   long[] skipTriggers(long[] triggerIds) throws QueueException;

   long[] nukeTriggers(long[] triggerIds) throws QueueException;

   long[] replayTriggers(long[] triggerIds) throws QueueException;
}
