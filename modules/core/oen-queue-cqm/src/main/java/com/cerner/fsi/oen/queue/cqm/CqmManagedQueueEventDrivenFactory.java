/**
 * 
 */
package com.cerner.fsi.oen.queue.cqm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointReference;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmQueueEntryDo;
import com.cerner.fsi.oen.queue.model.BaseManagedQueueContributor;
import com.cerner.fsi.oen.queue.model.BaseManagedQueueFactory;
import com.cerner.fsi.oen.queue.model.BaseManagedQueueListener;
import com.cerner.fsi.oen.queue.model.ManagedQueueDeletedEvent;
import com.cerner.fsi.oen.queue.model.ManagedQueueListener;
import com.cerner.fsi.oen.queue.model.ManagedQueueListenerCallback;
import com.cerner.fsi.oen.queue.model.ManagedQueueManualSkippedEvent;
import com.cerner.fsi.oen.queue.model.ManagedQueueReplayedEvent;
import com.cerner.fsi.oen.queue.model.ManagedQueueSuspendedEvent;
import com.cerner.fsi.oen.queue.model.ManagedQueueTriggeredEvent;
import com.cerner.fsi.oen.remote.RemotingManager;

/**
 * @author SS6485
 */
public class CqmManagedQueueEventDrivenFactory extends
      BaseManagedQueueFactory<CqmQueueEntry, CqmQueueEntryDo, CqmListenerDo, CqmContributorDo>
{
   @Override
   protected BaseManagedQueueContributor<CqmQueueEntry, CqmQueueEntryDo, CqmListenerDo, CqmContributorDo> doCreateContributor(
         EndpointReference endpoint, RemotingManager remotingManager)
   {
      CqmManagedQueueContributor contributor = new CqmManagedQueueContributor(endpoint, remotingManager);
      return contributor;

   }

   @Override
   protected BaseManagedQueueListener<CqmQueueEntry, CqmQueueEntryDo, CqmListenerDo, CqmContributorDo> doCreateListener(
         EndpointReference endpoint, RemotingManager remotingManager)
   {
      if (!(endpoint instanceof Endpoint))
      {
         throw new IllegalArgumentException("The endpoint passed in was not an instance of the Endpoint interface.  Endpoint="
               + endpoint.getName());
      }

      CqmManagedQueueListener listener = new CqmManagedQueueListener(endpoint, remotingManager);

      listener.addManagedQueueListenerCallback(new CqmManagedListenerCallback((Endpoint) endpoint));

      return listener;
   }

   private static class CqmManagedListenerCallback extends ManagedQueueListenerCallback
   {
      protected static final Logger log = LoggerFactory.getLogger(CqmManagedListenerCallback.class);
      final private Endpoint endpoint;

      public CqmManagedListenerCallback(Endpoint endpoint)
      {
         this.endpoint = endpoint;
      }

      @Override
      public void onManualSkip(long[] triggerIds, ManagedQueueListener managedQueueListener)
      {
         try
         {
            endpoint.getOenContext().getStepManager().submitEventAsync(new ManagedQueueManualSkippedEvent(endpoint));
         }
         catch (InterruptedException e)
         {
            if (log.isTraceEnabled())
            {
               log.trace("Listener " + managedQueueListener.getListenerAlias()
                     + " : Interrupted while submitting a manual skip event", e);
            }
            Thread.currentThread().interrupt();
         }
      }

      @Override
      public void onNuke(long[] triggerIds, ManagedQueueListener managedQueueListener)
      {
         try
         {
            endpoint.getOenContext().getStepManager().submitEventAsync(new ManagedQueueDeletedEvent(endpoint));
         }
         catch (InterruptedException e)
         {
            if (log.isTraceEnabled())
            {
               log.trace("Listener " + managedQueueListener.getListenerAlias() + " : Interrupted while submitting a delete event",
                     e);
            }
            Thread.currentThread().interrupt();
         }
      }

      @Override
      public void onReplay(long[] triggerIds, ManagedQueueListener managedQueueListener)
      {
         try
         {
            endpoint.getOenContext().getStepManager().submitEventAsync(new ManagedQueueReplayedEvent(endpoint));
         }
         catch (InterruptedException e)
         {
            if (log.isTraceEnabled())
            {
               log.trace("Listener " + managedQueueListener.getListenerAlias() + " : Interrupted while submitting a replay event",
                     e);
            }
            Thread.currentThread().interrupt();
         }
      }

      @Override
      public void onSuspend(long[] triggerIds, ManagedQueueListener managedQueueListener)
      {
         try
         {
            endpoint.getOenContext().getStepManager().submitEventAsync(new ManagedQueueSuspendedEvent(endpoint));
         }
         catch (InterruptedException e)
         {
            if (log.isTraceEnabled())
            {
               log.trace("Listener " + managedQueueListener.getListenerAlias() + " : Interrupted while submitting a suspend event",
                     e);
            }
            Thread.currentThread().interrupt();
         }
      }

      @Override
      public void onTrigger(long[] triggerIds, ManagedQueueListener managedQueueListener)
      {
         try
         {
            endpoint.getOenContext().getStepManager().submitEventAsync(new ManagedQueueTriggeredEvent(endpoint));
         }
         catch (InterruptedException e)
         {
            if (log.isTraceEnabled())
            {
               log.trace("Listener " + managedQueueListener.getListenerAlias() + " : Interrupted while submitting a trigger event",
                     e);
            }
            Thread.currentThread().interrupt();
         }
      }
   }

}
