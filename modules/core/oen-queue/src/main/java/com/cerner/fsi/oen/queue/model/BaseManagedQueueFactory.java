package com.cerner.fsi.oen.queue.model;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.model.endpoint.EndpointReference;
import com.cerner.fsi.oen.queue.dao.QueueContributorDao;
import com.cerner.fsi.oen.queue.dao.QueueEntryDao;
import com.cerner.fsi.oen.queue.dao.QueueListenerDao;
import com.cerner.fsi.oen.queue.dao.data.ContributorDo;
import com.cerner.fsi.oen.queue.dao.data.ListenerDo;
import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;
import com.cerner.fsi.oen.remote.RemotingManager;

public abstract class BaseManagedQueueFactory<Q extends QueueEntry, E extends QueueEntryDo, L extends ListenerDo, C extends ContributorDo>
      implements ManagedQueueFactory<Q, E, L, C>
{
   private RemotingManager remotingManager;

   private QueueEntryDao<E> queueEntryDao;

   private QueueContributorDao<C> queueContributorDao;

   private QueueListenerDao<L> queueListenerDao;

   private TimeZoneRetriever timeZoneRetriever;

   public BaseManagedQueueFactory()
   {
   }

   public ManagedQueueContributor createContributor(EndpointReference endpoint)
   {
      BaseManagedQueueContributor<Q, E, L, C> baseContributor = doCreateContributor(endpoint, remotingManager);
      initManagedQueue(baseContributor);

      return baseContributor;
   }

   protected abstract BaseManagedQueueContributor<Q, E, L, C> doCreateContributor(EndpointReference endpoint,
         RemotingManager remotingManager);

   public ManagedQueueListener createListener(EndpointReference endpoint)
   {
      BaseManagedQueueListener<Q, E, L, C> baseListener = doCreateListener(endpoint, remotingManager);
      initManagedQueue(baseListener);

      return baseListener;
   }

   protected abstract BaseManagedQueueListener<Q, E, L, C> doCreateListener(EndpointReference endpoint,
         RemotingManager remotingManager);

   private void initManagedQueue(BaseManagedQueue<Q, E, L, C> baseManagedQueue)
   {
      baseManagedQueue.getManagedQueueModel().setQueueEntryDao(queueEntryDao);
      baseManagedQueue.getManagedQueueModel().setQueueContributorDao(queueContributorDao);
      baseManagedQueue.getManagedQueueModel().setQueueListenerDao(queueListenerDao);
      baseManagedQueue.getManagedQueueModel().setTimeZoneRetriever(timeZoneRetriever);
   }

   public void setQueueEntryDao(QueueEntryDao<E> queueEntryDao)
   {
      this.queueEntryDao = queueEntryDao;
   }

   public void setQueueContributorDao(QueueContributorDao<C> queueContributorDao)
   {
      this.queueContributorDao = queueContributorDao;
   }

   public void setQueueListenerDao(QueueListenerDao<L> queueListenerDao)
   {
      this.queueListenerDao = queueListenerDao;
   }

   public void setRemotingManager(RemotingManager remotingManager)
   {
      this.remotingManager = remotingManager;
   }

   public void setTimeZoneRetriever(TimeZoneRetriever timeZoneRetriever)
   {
      this.timeZoneRetriever = timeZoneRetriever;
   }
}
