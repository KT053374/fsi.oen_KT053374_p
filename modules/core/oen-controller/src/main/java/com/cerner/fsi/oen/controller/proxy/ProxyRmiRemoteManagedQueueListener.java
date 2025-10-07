package com.cerner.fsi.oen.controller.proxy;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.queue.cqm.dao.CqmConstants;
import com.cerner.fsi.oen.queue.cqm.dao.CqmQueueEntryDao;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmQueueEntryDo;
import com.cerner.fsi.oen.queue.dao.QueueEntryDao;
import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;
import com.cerner.fsi.oen.queue.i18n.OenQueueI18n;
import com.cerner.fsi.oen.queue.remote.RemoteManagedQueueListener;
import com.cerner.fsi.oen.stats.EndpointStats;

public class ProxyRmiRemoteManagedQueueListener implements RemoteManagedQueueListener
{
   private static final Logger log = LoggerFactory.getLogger(ProxyRmiRemoteManagedQueueListener.class);

   private volatile EndpointStats statObject;

   private final CqmQueueEntryDao queueEntryDao;

   public ProxyRmiRemoteManagedQueueListener(EndpointStats statObject, QueueEntryDao<? extends QueueEntryDo> queueEntryDao)
   {
      this.statObject = statObject;
      if (queueEntryDao instanceof CqmQueueEntryDao)
      {
         this.queueEntryDao = (CqmQueueEntryDao) queueEntryDao;
      }
      else
      {
         this.queueEntryDao = null;
      }
   }

   public int getSize() throws RemoteException
   {
      synchronized (statObject)
      {
         return statObject.getPendingMessagesCount();
      }
   }

   public boolean trigger(long[] triggerIds) throws RemoteException
   {
      synchronized (statObject)
      {
         statObject.incrementPendingMessagesCount(triggerIds.length);
      }

      return true;
   }

   public boolean openContributorContext(String contributorName) throws RemoteException
   {
      return false;
   }

   public boolean closeContributorContext(String contributorName) throws RemoteException
   {
      return false;
   }

   /**
    * {@inheritDoc}
    */
   @Override
   public long[] suspendTriggers(long[] triggerIds) throws RemoteException
   {
      if (queueEntryDao == null)
      {
         return triggerIds;
      }

      List<Long> successful = new ArrayList<Long>();
      long[] suspendableTriggers = null;

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.controller.suspend", statObject.getName(), Arrays.toString(triggerIds)));
      }

      synchronized (statObject)
      {
         int numberOfUnprocessed = 0;
         long currentTime = System.currentTimeMillis();
         try
         {
            for (long triggerId : triggerIds)
            {
               if (triggerId == 0)
               {
                  continue;
               }
               
               CqmQueueEntryDo entryDo = queueEntryDao.findByTriggerId(triggerId);
               if (entryDo != null && entryDo.getProcessStatusFlag() != CqmConstants.PROCESS_STATUS_ERROR)
               {
                  successful.add(triggerId);
                  if (entryDo.getProcessStatusFlag() == CqmConstants.PROCESS_STATUS_UNPROCESSED)
                  {
                     numberOfUnprocessed++;
                  }
               }
            }

            if (successful.size() > 0)
            {
               suspendableTriggers = ArrayUtils.toPrimitive(successful.toArray(new Long[successful.size()]));
               queueEntryDao.flagEntriesByTriggerIds(suspendableTriggers, CqmConstants.PROCESS_STATUS_ERROR, currentTime);
               int count = statObject.getPendingMessagesCount() - numberOfUnprocessed;
               statObject.setPendingMessagesCount(count < 0 ? 0 : count);
            }
         }
         catch (RuntimeException e)
         {
            log.error(OenQueueI18n.get("oen.controller.err.skip.failure", statObject.getName()), e);
            return ArrayUtils.EMPTY_LONG_ARRAY;
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenQueueI18n.get("oen.controller.suspend.complete", statObject.getName(), suspendableTriggers,
                  statObject.getPendingMessagesCount()));
         }
      }

      return ArrayUtils.toPrimitive((Long[]) successful.toArray(new Long[successful.size()]));
   }

   /**
    * {@inheritDoc}
    */
   @Override
   public long[] skipTriggers(long[] triggerIds) throws RemoteException
   {
      if (queueEntryDao == null)
      {
         return triggerIds;
      }

      List<Long> successful = new ArrayList<Long>();
      long[] skipableTriggers = null;

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.controller.skip", statObject.getName(), Arrays.toString(triggerIds)));
      }

      synchronized (statObject)
      {
         int numberOfUnprocessed = 0;
         long currentTime = System.currentTimeMillis();
         try
         {
            for (long triggerId : triggerIds)
            {
               if (triggerId == 0)
               {
                  continue;
               }

               CqmQueueEntryDo entryDo = queueEntryDao.findByTriggerId(triggerId);
               if (entryDo != null && entryDo.getProcessStatusFlag() != CqmConstants.PROCESS_STATUS_MANUAL_SKIP)
               {
                  successful.add(triggerId);
                  if (entryDo.getProcessStatusFlag() == CqmConstants.PROCESS_STATUS_UNPROCESSED)
                  {
                     numberOfUnprocessed++;
                  }
               }
            }

            if (successful.size() > 0)
            {
               skipableTriggers = ArrayUtils.toPrimitive(successful.toArray(new Long[successful.size()]));
               queueEntryDao.flagEntriesByTriggerIds(skipableTriggers, CqmConstants.PROCESS_STATUS_MANUAL_SKIP, currentTime);
               int count = statObject.getPendingMessagesCount() - numberOfUnprocessed;
               statObject.setPendingMessagesCount(count < 0 ? 0 : count);
            }
         }
         catch (RuntimeException e)
         {
            log.error(OenQueueI18n.get("oen.controller.err.skip.failure", statObject.getName()), e);
            return ArrayUtils.EMPTY_LONG_ARRAY;
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenQueueI18n.get("oen.controller.skip.complete", statObject.getName(), skipableTriggers,
                  statObject.getPendingMessagesCount()));
         }
      }

      return triggerIds;
   }

   /**
    * {@inheritDoc}
    */
   @Override
   public long[] nukeTriggers(long[] triggerIds) throws RemoteException
   {
      if (queueEntryDao == null)
      {
         return triggerIds;
      }

      List<Long> successful = new ArrayList<Long>();
      long[] nukeableTriggers = null;

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.controller.nuke", statObject.getName(), Arrays.toString(triggerIds)));
      }

      synchronized (statObject)
      {
         int numberOfUnprocessed = 0;
         long currentTime = System.currentTimeMillis();

         try
         {
            for (long triggerId : triggerIds)
            {
               if (triggerId == 0)
               {
                  continue;
               }

               CqmQueueEntryDo entryDo = queueEntryDao.findByTriggerId(triggerId);
               if (entryDo != null && entryDo.getProcessStatusFlag() != CqmConstants.PROCESS_STATUS_PROCESSED)
               {
                  successful.add(triggerId);
                  if (entryDo.getProcessStatusFlag() == CqmConstants.PROCESS_STATUS_UNPROCESSED)
                  {
                     numberOfUnprocessed++;
                  }
               }
            }

            if (successful.size() > 0)
            {
               nukeableTriggers = ArrayUtils.toPrimitive((Long[]) successful.toArray(new Long[successful.size()]));
               queueEntryDao.flagEntriesByTriggerIds(nukeableTriggers, CqmConstants.PROCESS_STATUS_PROCESSED, currentTime);
               int count = statObject.getPendingMessagesCount() - numberOfUnprocessed;
               statObject.setPendingMessagesCount(count < 0 ? 0 : count);
            }
         }
         catch (RuntimeException e)
         {
            log.error(OenQueueI18n.get("oen.controller.err.nuke.failure", statObject.getName()), e);
            return ArrayUtils.EMPTY_LONG_ARRAY;
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenQueueI18n.get("oen.controller.nuke.complete", statObject.getName(), nukeableTriggers,
                  statObject.getPendingMessagesCount()));
         }
      }

      return triggerIds; // If I get here all triggers that can ever be updated have been updated.
   }

   /**
    * {@inheritDoc}
    */
   @Override
   public long[] replayTriggers(long[] triggerIds) throws RemoteException
   {
      if (queueEntryDao == null)
      {
         return triggerIds;
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenQueueI18n.get("oen.controller.replay", statObject.getName(), Arrays.toString(triggerIds)));
      }

      List<Long> successfulTriggers = new ArrayList<Long>();
      long[] replayableTriggers = null;

      synchronized (statObject)
      {
         int numberEnqueued = 0;
         long currentTime = System.currentTimeMillis();
         try
         {

            for (long triggerId : triggerIds)
            {
               if (triggerId == 0)
               {
                  continue;
               }

               CqmQueueEntryDo entryDo = queueEntryDao.findByTriggerId(triggerId);
               if (entryDo != null && entryDo.getProcessStatusFlag() != CqmConstants.PROCESS_STATUS_UNPROCESSED)
               {
                  successfulTriggers.add(triggerId);
                  numberEnqueued++;
               }
               else if (log.isTraceEnabled())
               {
                  log.trace("Skipping replay of trigger id " + triggerId + " since it has not been processed yet.");
               }
            }

            if (successfulTriggers.size() > 0)
            {
               replayableTriggers = ArrayUtils.toPrimitive((Long[]) successfulTriggers.toArray(new Long[successfulTriggers.size()]));
               queueEntryDao.flagEntriesByTriggerIds(replayableTriggers, CqmConstants.PROCESS_STATUS_UNPROCESSED, currentTime);
               statObject.incrementPendingMessagesCount(numberEnqueued);
            }
         }
         catch (RuntimeException e)
         {
            log.error(OenControllerI18n.get("oen.controller.err.replay.failure", statObject.getName()), e);
            return ArrayUtils.EMPTY_LONG_ARRAY;
         }
         if (log.isDebugEnabled())
         {
            log.debug(OenControllerI18n.get("oen.controller.replay.complete", statObject.getName(),
                  Arrays.toString(replayableTriggers), statObject.getPendingMessagesCount()));
         }
      }

      return triggerIds; // returning all since the triggers not in the replayableTriggers list are already unprocessed.
   }
}
