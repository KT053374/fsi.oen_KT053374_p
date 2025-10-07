package com.cerner.fsi.oen.queue.model;

import com.cerner.fsi.oen.model.endpoint.EndpointReference;
import com.cerner.fsi.oen.queue.dao.data.ContributorDo;
import com.cerner.fsi.oen.queue.dao.data.ListenerDo;
import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;

public interface ManagedQueueFactory<Q extends QueueEntry, E extends QueueEntryDo, L extends ListenerDo, C extends ContributorDo>
{
   public static final String MANAGED_QUEUE_FACTORY_NAME = "oenManagedQueueFactory";

   ManagedQueueListener createListener(EndpointReference endpoint);

   ManagedQueueContributor createContributor(EndpointReference endpoint);
}