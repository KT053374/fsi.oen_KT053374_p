package com.cerner.fsi.oen.queue.cqm;

import com.cerner.fsi.oen.model.endpoint.EndpointReference;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmQueueEntryDo;
import com.cerner.fsi.oen.queue.model.BaseManagedQueueFactory;
import com.cerner.fsi.oen.remote.RemotingManager;

public class CqmManagedQueueFactory extends
      BaseManagedQueueFactory<CqmQueueEntry, CqmQueueEntryDo, CqmListenerDo, CqmContributorDo>
{
   public static final String CQM_MANAGED_QUEUE_FACTORY_NAME = "oenCqmManagedQueueFactory";

   public CqmManagedQueueFactory()
   {
   }

   protected CqmManagedQueueContributor doCreateContributor(EndpointReference endpoint, RemotingManager remotingManager)
   {
      return new CqmManagedQueueContributor(endpoint, remotingManager);
   }

   protected CqmManagedQueueListener doCreateListener(EndpointReference endpoint, RemotingManager remotingManager)
   {
      return new CqmManagedQueueListener(endpoint, remotingManager);
   }
}
