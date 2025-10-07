package com.cerner.fsi.oen.queue.model;

import java.util.List;

import com.cerner.fsi.oen.model.comchannel.MultipleChannelContexts;

public interface ManagedQueueContributor extends ManagedQueue, MultipleChannelContexts
{
   QueueEntry createQueueEntry(String contributorName);

   void enqueue(QueueEntry queueEntry) throws QueueException;

   void enqueue(List<QueueEntry> queueEntries) throws QueueException;

   void commitEnqueued() throws QueueException;

   void commitEnqueued(String contributorName) throws QueueException;;

   void cancelEnqueued();

   void cancelEnqueued(String contributorName);

   boolean broadcastNotification();

   boolean broadcastNotification(String contributorName);

   boolean isBroadcastEnabled();

   void setBroadcastEnabled(boolean broadcastEnabled);

   void pauseUntilUnderQuota(long timeout);

   List<QueueEntry> getEnqueued();
   
   List<QueueEntry> getCommitted();

   int getQuota();

   void setQuota(int quota);

   void setListenerAlias(String listenerAlias);

   void refreshListenerMetadata();
}
