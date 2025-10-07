package com.cerner.fsi.oen.queue.model;

import java.io.IOException;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.cerner.fsi.oen.model.endpoint.EndpointReference;
import com.cerner.fsi.oen.queue.connection.ManagedQueueMessageHeaderConstants;
import com.cerner.fsi.oen.queue.dao.data.ContributorDo;
import com.cerner.fsi.oen.queue.dao.data.ListenerDo;
import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;
import com.cerner.fsi.oen.queue.i18n.OenQueueI18n;
import com.cerner.fsi.oen.queue.remote.RemoteManagedQueueListener;
import com.cerner.fsi.oen.remote.RemoteObjectKey;
import com.cerner.fsi.oen.remote.RemoteRegistration;
import com.cerner.fsi.oen.remote.RemotingManager;

public abstract class BaseManagedQueueContributor<Q extends QueueEntry, E extends QueueEntryDo, L extends ListenerDo, C extends ContributorDo>
      extends BaseManagedQueue<Q, E, L, C> implements ManagedQueueContributor
{
   private int quota = INT_VALUE_NOT_SET;

   private long enqueueWaitTime = INT_VALUE_NOT_SET;

   private int sizeDelta;

   protected long targetListenerId;

   private RemoteRegistration remoteManagedQueueListenerRegistration;

   private final MultipleChannelContextsSupport<ContributorContext> channelContextsSupport;

   private boolean broadcastEnabled = true;

   public BaseManagedQueueContributor(EndpointReference endpoint, RemotingManager remotingManager)
   {
      super(endpoint, remotingManager);
      channelContextsSupport = new MultipleChannelContextsSupport<ContributorContext>(endpoint)
      {
         @Override
         protected ContributorContext createChannelContext()
         {
            return new ContributorContext();
         }
      };
   }

   @Override
   protected void doOpen() throws QueueException
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock";

      for (String contributorName : channelContextsSupport.getChannelContextNames())
      {
         if (!retrieveContributor(contributorName))
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenQueueI18n.get("oen.queue.contributor.do_open.no_retrieve_contributor", endpoint.getName(),
                     contributorName));
            }

            if (forceRegistration)
            {
               if (log.isTraceEnabled())
               {
                  log.trace(OenQueueI18n.get("oen.queue.contributor.do_open.force_registration", endpoint.getName(),
                        contributorName));
               }

               registerContributor(contributorName);
            }
            else
            {
               throw new QueueException(OenQueueI18n.get("oen.queue.contributor.err.unregistered_contributor", endpoint.getName(),
                     contributorName), this);
            }
         }
      }

      if (!retrieveListener())
      {
         throw new QueueException(OenQueueI18n.get("oen.queue.contributor.err.listener_not_found", endpoint.getName(),
               listenerAlias), this);
      }

      getRemoteManagedQueueListener();

      for (String contributorName : channelContextsSupport.getChannelContextNames())
      {
         openRemoteContributorContext(contributorName);
      }
   }

   private void registerContributor(String contributorName)
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock";

      C contributorDo = managedQueueModel.createContributorDo(contributorName);
      managedQueueModel.getQueueContributorDao().add(contributorDo);

      if (log.isTraceEnabled())
      {
         log.trace("contributorDo = " + contributorDo + "]");
      }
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
         targetListenerId = listenerDo.getListenerId();
         compressionLevel = listenerDo.getCompressionLevel();
         compressionChunkSize = listenerDo.getChunkSize();

         return true;
      }
   }

   protected boolean retrieveContributor(String contributorName)
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock";

      C contributorDo = managedQueueModel.getQueueContributorDao().findByAlias(contributorName);

      if (contributorDo == null)
      {
         return false;
      }

      if (log.isTraceEnabled())
      {
         log.trace("contributorDo = " + contributorDo + "]");
      }

      return true;
   }

   @Override
   protected void doClose() throws QueueException
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock";

      for (String channelContext : channelContextsSupport.getChannelContextNames())
      {
         closeRemoteContributorContext(channelContext);
      }

      targetListenerId = 0;
      remoteManagedQueueListenerRegistration = null;
   }

   @Override
   public QueueEntry createQueueEntry(String contributorName)
   {
      if (!isOpen())
      {
         throw new IllegalStateException(OenQueueI18n.get("oen.queue.contributor.err.not_open", endpoint.getName()));
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.contributor.create_next_available_queue_entry", endpoint.getName()));
      }

      if (!channelContextsSupport.isChannelContextOpen(contributorName))
      {
         throw new IllegalArgumentException(OenQueueI18n.get("oen.queue.contributor.err.contributor_context_not_open",
               endpoint.getName(), contributorName));
      }

      synchronized (queueLock)
      {
         final QueueEntry queueEntry = managedQueueModel.createQueueEntry();
         queueEntry.setListenerEndpointName(listenerAlias);
         queueEntry.setContributorName(contributorName);

         if (log.isDebugEnabled())
         {
            log.debug(OenQueueI18n.get("oen.queue.contributor.create_next_available_queue_entry.created", endpoint.getName(),
                  queueEntry));
         }

         return queueEntry;
      }
   }

   @Override
   public void enqueue(QueueEntry queueEntry) throws QueueException
   {
      final List<QueueEntry> queueEntries = new ArrayList<QueueEntry>(1);
      queueEntries.add(queueEntry);
      enqueue(queueEntries);
   }

   @Override
   public void enqueue(List<QueueEntry> queueEntries) throws QueueException
   {
      if (!isOpen())
      {
         throw new IllegalStateException(OenQueueI18n.get("oen.queue.contributor.err.not_open", endpoint.getName()));
      }

      if (queueEntries.size() == 0)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenQueueI18n.get("oen.queue.contributor.err.enqueue.none", endpoint.getName()));
         }

         return;
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.contributor.enqueue", endpoint.getName(), queueEntries));
      }

      synchronized (queueLock)
      {
         // TODO don't need to refresh size when quota not set.
         refreshSize();

         if (quota != INT_VALUE_NOT_SET)
         {
            try
            {
               sizeDelta += queueEntries.size();

               if (getSize() >= quota)
               {
                  if (log.isWarnEnabled())
                  {
                     log.warn(OenQueueI18n.get("oen.queue.contributor.err.size_quota", endpoint.getName(), size, quota));
                  }

                  pauseUntilUnderQuota(enqueueWaitTime);

                  if (getSize() >= quota)
                  {
                     throw new QueueException(OenQueueI18n.get("oen.queue.contributor.err.wait_for_quota_timeout",
                           endpoint.getName(), getSize(), quota), this);
                  }
               }
            }
            catch (QueueException qe)
            {
               sizeDelta -= queueEntries.size();
               throw qe;
            }

            if (log.isDebugEnabled())
            {
               log.debug("BaseManagedQueueContributor::enqueue [endpoint = " + endpoint + "], [size = " + size + "], [quota = "
                     + quota + "]");
            }
         }

         for (QueueEntry queueEntry : queueEntries)
         {
            ContributorContext contributorContext = channelContextsSupport.getContext(queueEntry.getContributorName());

            if (log.isTraceEnabled())
            {
               log.trace("[contributorContext = " + contributorContext + "]");
            }

            contributorContext.enqueuedEntries.add(queueEntry);
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.contributor.enqueue.complete", endpoint.getName(), queueEntries));
      }
   }

   @Override
   public void commitEnqueued() throws QueueException
   {
      for (String contributorName : channelContextsSupport.getChannelContextNames())
      {
         commitEnqueued(contributorName);
      }
   }

   @Override
   public void commitEnqueued(String contributorName) throws QueueException
   {
      if (!isOpen())
      {
         throw new IllegalStateException(OenQueueI18n.get("oen.queue.contributor.err.not_open", endpoint.getName()));
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.contributor.persist_enqueued", endpoint.getName(), contributorName));
      }

      final int persisted;

      synchronized (queueLock)
      {
         final ContributorContext contributorContext = channelContextsSupport.getContext(contributorName);

         if (log.isTraceEnabled())
         {
            log.trace("[contributorContext = " + contributorContext + "]");
         }

         final List<QueueEntry> queueEntries = contributorContext.enqueuedEntries;

         persisted = queueEntries.size();

         if (persisted > 0)
         {
            final long[] triggerIds = new long[queueEntries.size()];
            final long[] queueIds = new long[queueEntries.size()];

            for (int i = 0; i < triggerIds.length; i++)
            {
               final QueueEntry queueEntry = queueEntries.get(i);

               E queueEntryDo;
               try
               {
                  queueEntryDo = managedQueueModel.createQueueEntryDo(queueEntry);
               }
               catch (IOException ioe)
               {
                  throw new QueueException(ioe, this);
               }

               managedQueueModel.getQueueEntryDao().add(queueEntryDo);

               triggerIds[i] = queueEntryDo.getTriggerId();
               queueIds[i] = queueEntryDo.getMessagePayload().getQueueId();
            }

            for (int i = 0; i < triggerIds.length; i++)
            {
               queueEntries.get(i).setTriggerId(triggerIds[i]);
               queueEntries.get(i).setQueueId(queueIds[i]);

               Map<String, Serializable> headers = queueEntries.get(i).getHeaders();

               headers.put(ManagedQueueMessageHeaderConstants.MESSAGE_HEADER_QUEUE_TRIGGER_ID, triggerIds[i]);
               headers.put(ManagedQueueMessageHeaderConstants.MESSAGE_HEADER_QUEUE_QUEUE_ID, queueIds[i]);
            }

            if (isBroadcastEnabled())
            {
               contributorContext.broadcastReadyEntries.addAll(queueEntries);
            }

            queueEntries.clear();
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.contributor.persist_enqueued.complete", endpoint.getName(), contributorName,
               persisted));
      }
   }

   @Override
   public void cancelEnqueued()
   {
      for (String contributorName : channelContextsSupport.getChannelContextNames())
      {
         cancelEnqueued(contributorName);
      }
   }

   @Override
   public void cancelEnqueued(String contributorName)
   {
      if (!isOpen())
      {
         throw new IllegalStateException(OenQueueI18n.get("oen.queue.contributor.err.not_open", endpoint.getName()));
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.contributor.cancel_enqueued", endpoint.getName(), contributorName));
      }

      final int canceled;

      synchronized (queueLock)
      {
         final ContributorContext contributorContext = channelContextsSupport.getContext(contributorName);

         if (log.isTraceEnabled())
         {
            log.trace("[contributorContext = " + contributorContext + "]");
         }

         canceled = Math.max(contributorContext.enqueuedEntries.size(), contributorContext.broadcastReadyEntries.size());
         if (canceled > 0)
         {
            contributorContext.enqueuedEntries.clear();
            contributorContext.broadcastReadyEntries.clear();
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.contributor.cancel_enqueued.complete", endpoint.getName(), contributorName, canceled));
      }
   }

   @Override
   protected int initSize()
   {
      return queryForSize();
   }

   @Override
   public boolean broadcastNotification()
   {
      boolean success = true;
      for (String contributorName : channelContextsSupport.getChannelContextNames())
      {
         if (!broadcastNotification(contributorName))
         {
            success = false;
         }
      }
      return success;
   }

   @Override
   public boolean broadcastNotification(String contributorName)
   {
      if (!isOpen())
      {
         throw new IllegalStateException(OenQueueI18n.get("oen.queue.contributor.err.not_open", endpoint.getName()));
      }

      if (!isBroadcastEnabled())
      {
         return false;
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.contributor.broadcast_notification", endpoint.getName(), contributorName,
               listenerAlias));
      }

      boolean success = false;

      synchronized (queueLock)
      {
         final ContributorContext contributorContext = channelContextsSupport.getContext(contributorName);

         if (log.isTraceEnabled())
         {
            log.trace("[contributorContext = " + contributorContext + "]");
         }

         final List<QueueEntry> queueEntries = contributorContext.broadcastReadyEntries;

         RemoteManagedQueueListener remoteManagedQueueListener = getRemoteManagedQueueListener();

         if (remoteManagedQueueListener != null)
         {
            long[] triggerIds = new long[queueEntries.size()];
            for (int i = 0; i < triggerIds.length; i++)
            {
               triggerIds[i] = queueEntries.get(i).getTriggerId();
            }

            if (triggerIds.length == 0)
            {
               return false;
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenQueueI18n.get("oen.queue.contributor.broadcast_notification.sending_triggers", endpoint.getName(),
                     Arrays.toString(triggerIds), listenerAlias));
            }

            try
            {
               success = remoteManagedQueueListener.trigger(triggerIds);
            }
            catch (RemoteException re)
            {
               if (log.isWarnEnabled())
               {
                  log.warn("", re);
               }
            }

            if (success)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenQueueI18n.get("oen.queue.contributor.broadcast_notification.triggers_sent", endpoint.getName(),
                        Arrays.toString(triggerIds), listenerAlias));
               }
            }
         }

         queueEntries.clear();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.contributor.broadcast_notification.complete", endpoint.getName(), contributorName,
               listenerAlias));
      }

      return success;
   }

   @Override
   public void setBroadcastEnabled(boolean broadcastEnabled)
   {
      this.broadcastEnabled = broadcastEnabled;
   }

   @Override
   public boolean isBroadcastEnabled()
   {
      return broadcastEnabled;
   }

   @Override
   public void pauseUntilUnderQuota(final long timeout)
   {
      if (quota == INT_VALUE_NOT_SET)
      {
         return;
      }

      synchronized (queueLock)
      {
         long remainingTimeout = timeout;

         while (getSize() >= quota)
         {
            final long elapsedTimeStart = timeout > 0 ? System.currentTimeMillis() : 0;

            try
            {
               if (timeout > 0)
               {
                  queueLock.wait(remainingTimeout);
               }
               else
               {
                  queueLock.wait();
               }
            }
            catch (InterruptedException ie)
            {
               Thread.interrupted();
               return;
            }

            refreshSize();

            if (timeout > 0)
            {
               final long elapsedTimeEnd = System.currentTimeMillis();
               remainingTimeout -= (elapsedTimeEnd - elapsedTimeStart);

               if (remainingTimeout <= 0)
               {
                  break;
               }
            }
         }
      }
   }

   @Override
   public List<QueueEntry> getEnqueued()
   {
      synchronized (queueLock)
      {
         final List<QueueEntry> enqueued = new ArrayList<QueueEntry>();

         for (String contributorName : channelContextsSupport.getChannelContextNames())
         {
            enqueued.addAll(channelContextsSupport.getContext(contributorName).enqueuedEntries);
         }

         return enqueued;
      }
   }

   @Override
   public List<QueueEntry> getCommitted()
   {
      synchronized (queueLock)
      {
         final List<QueueEntry> committed = new ArrayList<QueueEntry>();

         for (String contributorName : channelContextsSupport.getChannelContextNames())
         {
            committed.addAll(channelContextsSupport.getContext(contributorName).broadcastReadyEntries);
         }

         return committed;
      }
   }

   @Override
   public int getQuota()
   {
      return quota;
   }

   @Override
   public void setQuota(int quota)
   {
      this.quota = quota;
   }

   public long getTimeout()
   {
      return enqueueWaitTime;
   }

   public void setTimeout(long timeout)
   {
      this.enqueueWaitTime = timeout;
   }

   @Override
   public int getSize()
   {
      if (!isOpen())
      {
         return queryForSize();
      }

      return size + sizeDelta;
   }

   @Override
   public void openChannelContexts()
   {
      channelContextsSupport.openChannelContexts();
   }

   @Override
   public void closeChannelContexts()
   {
      channelContextsSupport.closeChannelContexts();
   }

   @Override
   public ContributorContext getContext(String channelName)
   {
      return channelContextsSupport.getContext(channelName);
   }

   @Override
   public boolean isChannelContextOpen(String channelName)
   {
      return channelContextsSupport.isChannelContextOpen(channelName);
   }

   @Override
   public Collection<String> getChannelContextNames()
   {
      return channelContextsSupport.getChannelContextNames();
   }

   @Override
   public Collection<? extends ChannelContext> getChannelContexts()
   {
      return channelContextsSupport.getChannelContexts();
   }

   private boolean openRemoteContributorContext(String contributorName)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.contributor.open_remote_contributor_context", endpoint.getName(), contributorName,
               listenerAlias));
      }

      boolean success = false;

      synchronized (queueLock)
      {
         channelContextsSupport.getContext(contributorName);

         RemoteManagedQueueListener remoteManagedQueueListener = getRemoteManagedQueueListener();

         if (remoteManagedQueueListener != null)
         {
            try
            {
               success = remoteManagedQueueListener.openContributorContext(contributorName);
            }
            catch (RemoteException re)
            {
               if (log.isWarnEnabled())
               {
                  log.warn("", re);
               }
            }

            if (success)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenQueueI18n.get("oen.queue.contributor.open_remote_contributor_context.success", endpoint.getName(),
                        contributorName, listenerAlias));
               }
            }
         }
      }

      return success;
   }

   private boolean closeRemoteContributorContext(String contributorName)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.contributor.close_remote_contributor_context", endpoint.getName(), contributorName,
               listenerAlias));
      }

      boolean success = false;

      synchronized (queueLock)
      {
         channelContextsSupport.getContext(contributorName);

         RemoteManagedQueueListener remoteManagedQueueListener = getRemoteManagedQueueListener();

         if (remoteManagedQueueListener != null)
         {
            try
            {
               success = remoteManagedQueueListener.closeContributorContext(contributorName);
            }
            catch (RemoteException re)
            {
               if (log.isWarnEnabled())
               {
                  log.warn("", re);
               }
            }

            if (success)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenQueueI18n.get("oen.queue.contributor.close_remote_contributor_context.success", endpoint.getName(),
                        contributorName, listenerAlias));
               }
            }
         }
      }

      return success;
   }

   @Override
   public void refreshListenerMetadata()
   {
      synchronized (queueLock)
      {
         listenerDo = null;
         retrieveListener();
      }
   }

   private void refreshSize()
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock.";

      RemoteManagedQueueListener remoteManagedQueueListener = getRemoteManagedQueueListener();
      int size = INT_VALUE_NOT_SET;

      if (remoteManagedQueueListener != null)
      {
         try
         {
            size = remoteManagedQueueListener.getSize();
         }
         catch (RemoteException re)
         {
            if (log.isWarnEnabled())
            {
               log.warn("", re);
            }
         }
      }

      // If no attempts at getting the value through remoting worked, then try querying the
      // database.
      if (size == INT_VALUE_NOT_SET)
      {
         size = queryForSize();
      }

      this.size = size;
   }

   private RemoteManagedQueueListener getRemoteManagedQueueListener()
   {
      if (!isBroadcastEnabled())
      {
         return null;
      }

      RemoteManagedQueueListener remoteManagedQueueListener = null;

      try
      {
         if (remoteManagedQueueListenerRegistration == null)
         {
            remoteManagedQueueListenerRegistration = remotingManager.retrieveObject(new RemoteObjectKey(listenerAlias,
                  RemoteManagedQueueListener.class));
         }

         if (remoteManagedQueueListenerRegistration != null)
         {
            remoteManagedQueueListener = (RemoteManagedQueueListener) remoteManagedQueueListenerRegistration.getRegisteredObject();
         }
      }
      catch (RemoteException re)
      {
         if (log.isWarnEnabled())
         {
            log.warn("", re);
         }
      }

      if (remoteManagedQueueListener == null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenQueueI18n.get("oen.queue.contributor.err.no_remote_listener", endpoint.getName(), listenerAlias));
         }
      }
      else
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenQueueI18n.get("oen.queue.contributor.remote_listener_retrieved", endpoint.getName(), listenerAlias));
         }
      }

      return remoteManagedQueueListener;
   }

   private static final class ContributorContext extends ChannelContext
   {
      final List<QueueEntry> enqueuedEntries = new ArrayList<QueueEntry>();

      final List<QueueEntry> broadcastReadyEntries = new ArrayList<QueueEntry>();

      void close()
      {
         enqueuedEntries.clear();
         broadcastReadyEntries.clear();
      }

      @Override
      public String toString()
      {
         return "ContributorContext [enqueuedEntries=" + enqueuedEntries + ", broadcastReadyEntries=" + broadcastReadyEntries + "]";
      }

   }
}
