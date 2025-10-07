package com.cerner.fsi.oen.queue.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.endpoint.EndpointReference;
import com.cerner.fsi.oen.queue.dao.data.ContributorDo;
import com.cerner.fsi.oen.queue.dao.data.ListenerDo;
import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;
import com.cerner.fsi.oen.queue.i18n.OenQueueI18n;
import com.cerner.fsi.oen.remote.RemotingManager;

public abstract class BaseManagedQueue<Q extends QueueEntry, E extends QueueEntryDo, L extends ListenerDo, C extends ContributorDo>
      implements ManagedQueue
{
   protected static final Logger log = LoggerFactory.getLogger(ManagedQueue.class);

   protected static final int INT_VALUE_NOT_SET = ConnectionProperties.INT_VALUE_UNDEFINED;

   protected final EndpointReference endpoint;

   protected final Object queueLock = new Object();

   protected final ManagedQueueModel<Q, E, L, C> managedQueueModel;

   protected final RemotingManager remotingManager;

   private volatile boolean isOpen;

   protected volatile int size = INT_VALUE_NOT_SET;

   protected volatile L listenerDo;

   protected volatile String listenerAlias;

   protected volatile int compressionLevel = INT_VALUE_NOT_SET;

   protected volatile int compressionChunkSize = INT_VALUE_NOT_SET;

   protected volatile boolean forceRegistration;

   public BaseManagedQueue(EndpointReference endpoint, RemotingManager remotingManager)
   {
      this.endpoint = endpoint;
      this.remotingManager = remotingManager;
      this.managedQueueModel = initManagedQueueModel();
   }

   @Override
   public void open() throws QueueException
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.open.opening", endpoint.getName()));
      }

      synchronized (queueLock)
      {
         if (isOpen())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenQueueI18n.get("oen.queue.err.open.is_open", endpoint.getName()));
            }

            return;
         }

         doOpen();
         size = initSize();
         isOpen = true;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.open.opened", endpoint.getName(), size));
      }
   }

   @Override
   public void close() throws QueueException
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.queue.close.closing", endpoint.getName()));
      }

      synchronized (queueLock)
      {
         if (!isOpen())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenQueueI18n.get("oen.queue.err.close.is_closed", endpoint.getName()));
            }

            return;
         }

         doClose();

         size = INT_VALUE_NOT_SET;
         compressionLevel = INT_VALUE_NOT_SET;
         compressionChunkSize = INT_VALUE_NOT_SET;
         isOpen = false;

         // Notify all threads waiting on the queue lock, such as a trigger on the managed queue
         // listener.
         queueLock.notifyAll();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenQueueI18n.get("oen.queue.close.closed", endpoint.getName()));
      }
   }

   protected abstract void doOpen() throws QueueException;

   protected abstract void doClose() throws QueueException;

   protected abstract ManagedQueueModel<Q, E, L, C> initManagedQueueModel();

   protected abstract int initSize();

   protected abstract boolean retrieveListener();

   @Override
   public boolean isOpen()
   {
      return isOpen;
   }

   @Override
   public int getSize()
   {
      synchronized (queueLock)
      {
         if (!isOpen())
         {
            return queryForSize();
         }

         return size;
      }
   }

   protected abstract int queryForSize();

   public ManagedQueueModel<Q, E, L, C> getManagedQueueModel()
   {
      return managedQueueModel;
   }

   @Override
   public String getListenerAlias()
   {
      return listenerAlias;
   }

   public void setListenerAlias(String listenerAlias)
   {
      this.listenerAlias = listenerAlias;
   }

   @Override
   public int getCompressionLevel()
   {
      return compressionLevel;
   }

   @Override
   public int getCompressionChunkSize()
   {
      return compressionChunkSize;
   }

   @Override
   public boolean isForceRegistration()
   {
      return forceRegistration;
   }

   @Override
   public void setForceRegistration(boolean forceRegistration)
   {
      this.forceRegistration = forceRegistration;
   }

   @Override
   public String getListenerMetadata(String key)
   {
      synchronized (queueLock)
      {
         if (listenerDo == null)
         {
            retrieveListener();
         }

         if (listenerDo != null)
         {
            if (log.isTraceEnabled())
            {
               log.trace("listenerDo = " + listenerDo + "]");
            }

            return listenerDo.getListenerProperty(key);
         }
         else
         {
            return null;
         }
      }
   }
}
