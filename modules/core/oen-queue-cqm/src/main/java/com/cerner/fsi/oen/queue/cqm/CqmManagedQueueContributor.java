package com.cerner.fsi.oen.queue.cqm;

import java.util.List;

import com.cerner.fsi.oen.model.endpoint.EndpointReference;
import com.cerner.fsi.oen.queue.cqm.dao.CqmConstants;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmQueueEntryDo;
import com.cerner.fsi.oen.queue.model.BaseManagedQueueContributor;
import com.cerner.fsi.oen.queue.model.QueueEntry;
import com.cerner.fsi.oen.remote.RemotingManager;

public class CqmManagedQueueContributor extends
      BaseManagedQueueContributor<CqmQueueEntry, CqmQueueEntryDo, CqmListenerDo, CqmContributorDo>
{
   private final CqmManagedQueueModel managedQueueModel;

   public CqmManagedQueueContributor(EndpointReference endpoint, RemotingManager remotingManager)
   {
      super(endpoint, remotingManager);
      this.managedQueueModel = (CqmManagedQueueModel) super.managedQueueModel;
   }

   protected CqmManagedQueueModel initManagedQueueModel()
   {
      return new CqmManagedQueueModel();
   }

   protected int queryForSize()
   {
      if (retrieveListener())
      {

         return managedQueueModel.getQueueEntryDao().countByListenerId(targetListenerId);
      }

      return 0;
   }
}
