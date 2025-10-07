package com.cerner.fsi.oen.queue.cqm;

import java.util.List;

import com.cerner.fsi.oen.model.endpoint.EndpointReference;
import com.cerner.fsi.oen.queue.cqm.dao.CqmConstants;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmQueueEntryDo;
import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;
import com.cerner.fsi.oen.queue.model.BaseManagedQueueListener;
import com.cerner.fsi.oen.queue.model.ManagedQueueStatus;
import com.cerner.fsi.oen.queue.model.QueueEntry;
import com.cerner.fsi.oen.queue.model.QueueException;
import com.cerner.fsi.oen.remote.RemotingManager;

public class CqmManagedQueueListener extends
      BaseManagedQueueListener<CqmQueueEntry, CqmQueueEntryDo, CqmListenerDo, CqmContributorDo>
{
   private final CqmManagedQueueModel managedQueueModel;

   public CqmManagedQueueListener(EndpointReference endpoint, RemotingManager remotingManager)
   {
      super(endpoint, remotingManager);
      managedQueueModel = (CqmManagedQueueModel) super.managedQueueModel;
   }

   protected List<Long> doLoadTriggerIds()
   {
      return managedQueueModel.getQueueEntryDao().findEntryIdsByListenerId(listenerDo.getListenerId(),
            CqmConstants.PROCESS_STATUS_UNPROCESSED);
   }

   protected void doCommitNuked(QueueEntry queueEntry, ManagedQueueStatus managedQueueStatus)
   {
      int status;

      switch (managedQueueStatus)
      {
         case SKIPPED:
            status = CqmConstants.PROCESS_STATUS_ERROR;
            break;
         case PROCESSED:
            status = CqmConstants.PROCESS_STATUS_PROCESSED;
            break;
         case UNPROCESSED:
            status = CqmConstants.PROCESS_STATUS_UNPROCESSED;  
            break;
         default:
            throw new IllegalArgumentException(managedQueueStatus.toString());
      }

      long processStopTime = System.currentTimeMillis();
      if(managedQueueStatus == ManagedQueueStatus.PROCESSED)
      {
    	  managedQueueModel.getQueueEntryDao().flagEntryByTriggerId(queueEntry.getTriggerId(), status, processStopTime, queueEntry.getScheduledTime(), ((CqmQueueEntry) queueEntry).getDequeueTime());
      }
      else
      {
    	  managedQueueModel.getQueueEntryDao().flagEntryByTriggerId(queueEntry.getTriggerId(), status, processStopTime, queueEntry.getScheduledTime(), ((CqmQueueEntry) queueEntry).getDequeueTime(), queueEntry.getUpdateStartTime());    	  
      }
   }

   protected CqmManagedQueueModel initManagedQueueModel()
   {
      return new CqmManagedQueueModel();
   }

   protected int queryForSize()
   {
      assert Thread.holdsLock(queueLock) : "Calling thread must hold the queue lock";

      int size;

      if (retrieveListener())
      {
         size = managedQueueModel.getQueueEntryDao().countByListenerId(listenerDo.getListenerId());
      }
      else
      {
         size = 0;
      }

      if (log.isTraceEnabled())
      {
         log.trace("[size = " + size + "]");
      }

      return size;
   }

   @Override
   protected void doSuspendTriggers(long[] triggerIds) throws QueueException
   {
      try
      {
         managedQueueModel.getQueueEntryDao().flagEntriesByTriggerIds(triggerIds, CqmConstants.PROCESS_STATUS_ERROR,
               System.currentTimeMillis());
      }
      catch (RuntimeException e)
      {
         throw new QueueException(e, this);
      }
   }

   @Override
   protected void doSkipTriggers(long[] triggerIds) throws QueueException
   {
      try
      {
         managedQueueModel.getQueueEntryDao().flagEntriesByTriggerIds(triggerIds, CqmConstants.PROCESS_STATUS_MANUAL_SKIP,
               System.currentTimeMillis());
      }
      catch (RuntimeException e)
      {
         throw new QueueException(e, this);
      }

   }

   @Override
   protected void doNukeTriggers(long[] triggerIds) throws QueueException
   {
      try
      {
         managedQueueModel.getQueueEntryDao().flagEntriesByTriggerIds(triggerIds, CqmConstants.PROCESS_STATUS_PROCESSED,
               System.currentTimeMillis());
      }
      catch (RuntimeException e)
      {
         throw new QueueException(e, this);
      }

   }

   @Override
   protected void doReplayTriggers(long[] triggerIds) throws QueueException
   {
      try
      {
         managedQueueModel.getQueueEntryDao().flagEntriesByTriggerIds(triggerIds, CqmConstants.PROCESS_STATUS_UNPROCESSED,
               System.currentTimeMillis());
      }
      catch (RuntimeException e)
      {
         throw new QueueException(e, this);
      }

   }

   @Override
   protected boolean verifyQueueEntryUnprocessed(QueueEntryDo entryDo)
   {
      if (entryDo instanceof CqmQueueEntryDo)
      {
         return ((CqmQueueEntryDo) entryDo).getProcessStatusFlag() == CqmConstants.PROCESS_STATUS_UNPROCESSED;
      }
      else
      {
         throw new IllegalStateException("The QueueEntryDo was not a CqmQueueEntryDo");
      }
   }
}
