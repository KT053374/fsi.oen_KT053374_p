package com.cerner.fsi.oen.queue.model;

import com.cerner.fsi.oen.model.endpoint.EndpointReference;
import com.cerner.fsi.oen.remote.RemotingManager;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;

public class BaseManagedQueueListenerTest
{
   private static BaseManagedQueueListener baseManagedQueueListener;

   @BeforeClass
   public static void setUp()
   {
      EndpointReference endpoint = mock(EndpointReference.class);
      RemotingManager remotingManager = mock(RemotingManager.class);
      baseManagedQueueListener = new BaseManagedQueueListenerImpl(endpoint, remotingManager);
   }

   @Test
   public void testSkipTriggersNullTriggerIds() throws QueueException
   {
      long[] response = baseManagedQueueListener.skipTriggers(null);
      assertNull(response);
   }

   @Test
   public void testNukeTriggersNullTriggerIds() throws QueueException
   {
      long[] response = baseManagedQueueListener.nukeTriggers(null);
      assertNull(response);
   }

   @Test
   public void testReplayTriggersNullTriggerIds() throws QueueException
   {
      long[] response = baseManagedQueueListener.replayTriggers(null);
      assertNull(response);
   }
}

class BaseManagedQueueListenerImpl extends BaseManagedQueueListener
{
   public BaseManagedQueueListenerImpl(EndpointReference endpoint, RemotingManager remotingManager)
   {
      super(endpoint, remotingManager);
   }

   @Override
   protected List<Long> doLoadTriggerIds()
   {
      fail();
      return null;
   }

   @Override
   protected void doCommitNuked(QueueEntry queueEntry, ManagedQueueStatus managedQueueStatus) throws QueueException
   {
      fail();
   }

   @Override
   protected void doSuspendTriggers(long[] triggerIds) throws QueueException
   {
      fail();
   }

   @Override
   protected void doSkipTriggers(long[] triggerIds) throws QueueException
   {
      fail();
   }

   @Override
   protected void doNukeTriggers(long[] triggerIds) throws QueueException
   {
      fail();
   }

   @Override
   protected void doReplayTriggers(long[] triggerIds) throws QueueException
   {
      fail();
   }

   @Override
   protected ManagedQueueModel initManagedQueueModel()
   {
      return null;
   }

   @Override
   protected int queryForSize()
   {
      fail();
      return 0;
   }
}
