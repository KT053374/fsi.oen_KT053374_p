/**
 * 
 */
package com.cerner.fsi.oen.queue.remote;

import java.rmi.RemoteException;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import com.cerner.fsi.oen.queue.model.ManagedQueueListener;
import com.cerner.fsi.oen.queue.model.ManagedQueueListenerCallback;
import com.cerner.fsi.oen.queue.model.ManagedQueueStatus;
import com.cerner.fsi.oen.queue.model.QueueEntry;
import com.cerner.fsi.oen.queue.model.QueueException;

/**
 * @author SS6485
 */
public class RemoteManagedQueueListenerImplTest
{
   boolean wasCloseContributorCalled = false;
   boolean wasGetSizeCalled = false;
   boolean wasNukeTriggersCalled = false;
   boolean wasOpenContributorCalled = false;
   boolean wasReplayTriggersCalled = false;
   boolean wasSkipTriggersCalled = false;
   boolean wasSuspendTriggersCalled = false;
   boolean wasTriggerCalled = false;

   private void assertAllMethodsCalled()
   {
      if (!(wasCloseContributorCalled && wasGetSizeCalled && wasNukeTriggersCalled && wasOpenContributorCalled
            && wasReplayTriggersCalled && wasSkipTriggersCalled && wasSuspendTriggersCalled && wasTriggerCalled))
      {
         Assert.fail("Not all expected methods were called.");
      }
   }

   /**
    * Since this class just passes through to the underlying implementation, I am just going to have
    * a simple test here.
    * 
    * @throws RemoteException
    */
   @Test
   public void testCalls() throws RemoteException
   {
      final long[] expectedTriggerIds = new long[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
      final long[] returnIds = new long[] { 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 };

      ManagedQueueListener managedQueueListener = new ManagedQueueListener()
      {

         @Override
         public String getName()
         {
            Assert.fail();
            return null;
         }

         @Override
         public void setForceRegistration(boolean forceRegistration)
         {
            Assert.fail();
         }

         @Override
         public void open() throws QueueException
         {
            Assert.fail();
         }

         @Override
         public boolean isOpen()
         {
            Assert.fail();
            return false;
         }

         @Override
         public boolean isForceRegistration()
         {
            Assert.fail();
            return false;
         }

         @Override
         public int getSize()
         {
            wasGetSizeCalled = true;
            return 4096;
         }

         @Override
         public String getListenerMetadata(String key)
         {
            Assert.fail();
            return null;
         }

         @Override
         public String getListenerAlias()
         {
            Assert.fail();
            return null;
         }

         @Override
         public int getCompressionLevel()
         {
            Assert.fail();
            return 0;
         }

         @Override
         public int getCompressionChunkSize()
         {
            Assert.fail();
            return 0;
         }

         @Override
         public void close() throws QueueException
         {
            Assert.fail();
         }

         @Override
         public boolean trigger(long[] triggerIds)
         {
            wasTriggerCalled = true;
            Assert.assertArrayEquals(expectedTriggerIds, triggerIds);
            return true;
         }

         @Override
         public long[] suspendTriggers(long[] triggerIds)
         {
            wasSuspendTriggersCalled = true;
            Assert.assertArrayEquals(expectedTriggerIds, triggerIds);
            return returnIds;
         }

         @Override
         public long[] skipTriggers(long[] triggerIds)
         {
            wasSkipTriggersCalled = true;
            Assert.assertArrayEquals(expectedTriggerIds, triggerIds);
            return returnIds;
         }

         @Override
         public void setListenerMetadata(String key, String value)
         {
            Assert.fail();
         }

         @Override
         public void setListenerAlias(String listenerAlias)
         {
            Assert.fail();
         }

         @Override
         public void setCompressionLevel(int compressionLevel)
         {
            Assert.fail();
         }

         @Override
         public void setCompressionChunkSize(int compressionChunkSize)
         {
            Assert.fail();
         }

         @Override
         public long[] replayTriggers(long[] triggerIds)
         {
            wasReplayTriggersCalled = true;
            Assert.assertArrayEquals(expectedTriggerIds, triggerIds);
            return returnIds;
         }

         @Override
         public void removeManagedQueueListenerCallback(ManagedQueueListenerCallback callback)
         {
            Assert.fail();
         }

         @Override
         public String registerListener()
         {
            Assert.fail();
            return null;
         }

         @Override
         public boolean openContributorContext(String contributorName)
         {
            wasOpenContributorCalled = true;
            Assert.assertEquals("Test", contributorName);
            return false;
         }

         @Override
         public long[] nukeTriggers(long[] triggerIds)
         {
            wasNukeTriggersCalled = true;
            Assert.assertArrayEquals(expectedTriggerIds, triggerIds);
            return returnIds;
         }

         @Override
         public boolean isContributorContextOpen(String contributorName)
         {
            Assert.fail();
            return false;
         }

         @Override
         public boolean isContributorContextActive(String contributorName)
         {
            Assert.fail();
            return false;
         }

         @Override
         public List<QueueEntry> getNuked()
         {
            Assert.fail();
            return null;
         }

         @Override
         public QueueEntry dequeuePeek(long timeout) throws QueueException, InterruptedException
         {
            Assert.fail();
            return null;
         }

         @Override
         public QueueEntry dequeueNuke(long timeout) throws QueueException, InterruptedException
         {
            Assert.fail();
            return null;
         }

         @Override
         public boolean dequeueCheck()
         {
            Assert.fail();
            return false;
         }

         @Override
         public void commitNuked(long triggerId, ManagedQueueStatus managedQueueStatus) throws QueueException
         {
            Assert.fail();
         }

         @Override
         public boolean closeContributorContext(String contributorName)
         {
            wasCloseContributorCalled = true;
            Assert.assertEquals("Test", contributorName);
            return false;
         }

         @Override
         public void addManagedQueueListenerCallback(ManagedQueueListenerCallback callback)
         {
            Assert.fail();
         }

         @Override
         public List<QueueEntry> dequeueNuke(List<QueueEntry> queueEntries) throws QueueException
         {
            Assert.fail();
            return null;
         }

         @Override
         public void deferNuked(long triggerId, long scheduledTime, long updateStartDateTime) throws QueueException
         {
            Assert.fail();
         } 
      };

      RemoteManagedQueueListenerImpl listener = new RemoteManagedQueueListenerImpl(managedQueueListener);
      Assert.assertFalse(listener.closeContributorContext("Test"));

      Assert.assertEquals(4096, listener.getSize());
      Assert.assertArrayEquals(returnIds, listener.nukeTriggers(expectedTriggerIds));
      Assert.assertFalse(listener.openContributorContext("Test"));
      Assert.assertArrayEquals(returnIds, listener.replayTriggers(expectedTriggerIds));
      Assert.assertArrayEquals(returnIds, listener.skipTriggers(expectedTriggerIds));
      Assert.assertArrayEquals(returnIds, listener.suspendTriggers(expectedTriggerIds));
      Assert.assertTrue(listener.trigger(expectedTriggerIds));
      assertAllMethodsCalled();

   }
}
