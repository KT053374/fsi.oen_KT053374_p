package com.cerner.fsi.oen.model.connection.transaction;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-model-test.xml")
public class TransactionTest
{
   private static final long TEST_TIMEOUT = 2000;

   private OenContext testContext;

   private ComChannel comChannel;

   private Transaction transaction;

   private TransactionListener testListener1;

   private TransactionListener testListener2;

   private TransactionListener testListener3;

   @Before
   public void setUp() throws Exception
   {
      comChannel = Mockito.mock(ComChannel.class);
      Mockito.when(comChannel.getOenContext()).thenReturn(testContext);
      Mockito.when(comChannel.getLock()).thenReturn(new OenLock());
      Mockito.when(comChannel.getTransactionTimeout()).thenReturn(TEST_TIMEOUT);

      testListener1 = Mockito.mock(TransactionListener.class);
      testListener2 = Mockito.mock(TransactionListener.class);
      testListener3 = Mockito.mock(TransactionListener.class);

      FlowMessageContext messageContext = createMessageContext();
      transaction = new Transaction(messageContext);
   }

   @SuppressWarnings("unchecked")
   private FlowMessageContext createMessageContext()
   {
      FlowMessageContext messageContext = Mockito.mock(FlowMessageContext.class);
      Mockito.when(messageContext.getName()).thenReturn("testMessage");
      Mockito.when(messageContext.getComChannel()).thenReturn(comChannel);

      MessageHeaders messageHeaders = Mockito.mock(MessageHeaders.class);

      @SuppressWarnings("rawtypes")
      Conversation conversation = Mockito.mock(Conversation.class);

      SourceEndpoint endpoint = Mockito.mock(SourceEndpoint.class);

      Mockito.when(messageContext.getConversation()).thenReturn(conversation);
      Mockito.when(messageContext.getMessageHeaders()).thenReturn(messageHeaders);
      Mockito.when(conversation.getEndpoint()).thenReturn(endpoint);

      return messageContext;
   }

   @Test
   public void testPhases() throws TransactionException, Exception
   {
      transaction.addListener(testListener1);
      transaction.addListener(testListener2);
      transaction.addListener(testListener3);

      transaction.begin();
      Assert.assertTrue(transaction.isBegin());
      Assert.assertTrue(transaction.isCurrentPhaseComplete());
      Mockito.verify(testListener1).notifyBegin();
      Mockito.verify(testListener2).notifyBegin();
      Mockito.verify(testListener3).notifyBegin();

      transaction.commit();
      Assert.assertTrue(transaction.isCommit());
      Assert.assertTrue(transaction.isCurrentPhaseComplete());
      Mockito.verify(testListener1).notifyCommit(false);
      Mockito.verify(testListener1).notifyCommit(true);
      Mockito.verify(testListener2).notifyCommit(false);
      Mockito.verify(testListener2).notifyCommit(true);
      Mockito.verify(testListener3).notifyCommit(false);
      Mockito.verify(testListener3).notifyCommit(true);
   }

   @Test
   public void testAddListenersOnFly() throws TransactionException, Exception
   {
      transaction.addListener(testListener1);

      transaction.begin();
      Assert.assertTrue(transaction.isBegin());
      Assert.assertTrue(transaction.isCurrentPhaseComplete());
      Mockito.verify(testListener1).notifyBegin();
      Mockito.verify(testListener2, Mockito.never()).notifyBegin();
      Mockito.verify(testListener3, Mockito.never()).notifyBegin();

      transaction.addListener(testListener2);
      transaction.addListener(testListener3);
      Mockito.verify(testListener1).notifyBegin();
      Mockito.verify(testListener2).notifyBegin();
      Mockito.verify(testListener3).notifyBegin();

      transaction.commit();
      Assert.assertTrue(transaction.isCommit());
      Assert.assertTrue(transaction.isCurrentPhaseComplete());
      Mockito.verify(testListener1).notifyCommit(false);
      Mockito.verify(testListener1).notifyCommit(true);
      Mockito.verify(testListener2).notifyCommit(false);
      Mockito.verify(testListener2).notifyCommit(true);
      Mockito.verify(testListener3).notifyCommit(false);
      Mockito.verify(testListener3).notifyCommit(true);
   }

   @Test
   public void testExceptionInCommit() throws TransactionException, Exception
   {
      transaction.addListener(testListener1);
      transaction.addListener(testListener2);
      transaction.addListener(testListener3);

      transaction.begin();
      Assert.assertTrue(transaction.isBegin());
      Assert.assertTrue(transaction.isCurrentPhaseComplete());
      Mockito.verify(testListener1).notifyBegin();
      Mockito.verify(testListener2).notifyBegin();
      Mockito.verify(testListener3).notifyBegin();

      // Throw an exception on the second commit phase of the second listener.
      Mockito.doThrow(new TransactionException(Mockito.mock(OenContext.class))).when(testListener2).notifyCommit(true);
      TransactionException exception = null;
      try
      {
         transaction.commit();
      }
      catch (TransactionException e)
      {
         exception = e;
      }
      Assert.assertNotNull(exception);

      // Verify no phases were executed for the listeners beyond the second commit phase of the second listener.
      Mockito.verify(testListener1).notifyBegin();
      Mockito.verify(testListener1).notifyCommit(false);
      Mockito.verify(testListener1).notifyCommit(true);

      Mockito.verify(testListener2).notifyBegin();
      Mockito.verify(testListener2).notifyCommit(false);
      Mockito.verify(testListener2).notifyCommit(true);

      Mockito.verify(testListener3).notifyBegin();
      Mockito.verify(testListener3).notifyCommit(false);
      Mockito.verify(testListener3, Mockito.never()).notifyCommit(true);

      // Assert that the transaction was automatically rolled back.
      Mockito.verify(testListener1).notifyRollback();
      Mockito.verify(testListener2).notifyRollback();
      Mockito.verify(testListener3).notifyRollback();

      // Remove the exception to simulate no error on retrying commit.
      Mockito.doNothing().when(testListener2).notifyCommit(true);

      // Retry.
      transaction.begin();
      transaction.commit();

      // Verify phases were executed for the listeners twice, except for the third listener's second phase, which should have
      // been executed once since the exception was thrown before it was reached.
      Mockito.verify(testListener1, Mockito.times(2)).notifyBegin();
      Mockito.verify(testListener1, Mockito.times(2)).notifyCommit(false);
      Mockito.verify(testListener1, Mockito.times(2)).notifyCommit(true);

      Mockito.verify(testListener2, Mockito.times(2)).notifyBegin();
      Mockito.verify(testListener2, Mockito.times(2)).notifyCommit(false);
      Mockito.verify(testListener2, Mockito.times(2)).notifyCommit(true);

      Mockito.verify(testListener3, Mockito.times(2)).notifyBegin();
      Mockito.verify(testListener3, Mockito.times(2)).notifyCommit(false);
      Mockito.verify(testListener3, Mockito.times(1)).notifyCommit(true);
   }

   @Test(expected = InterruptedTransactionException.class)
   public void testInterruptedBegin() throws Exception
   {
      transaction.begin();
      Assert.assertTrue(transaction.isBegin());
      Assert.assertTrue(transaction.isCurrentPhaseComplete());

      transaction.commit();

      // Trying to begin a second time results in interrupted exception.
      transaction.begin();
   }

   @Test(expected = InterruptedTransactionException.class)
   public void testInterruptedCommit() throws Exception
   {
      transaction.begin();
      Assert.assertTrue(transaction.isBegin());
      Assert.assertTrue(transaction.isCurrentPhaseComplete());

      transaction.rollback();

      // Trying to commit after rolling back results in interrupted exception.
      transaction.commit();
   }

   @Test(expected = InterruptedTransactionException.class)
   public void testConcurrentlyInterruptedCommit() throws Exception
   {
      transaction.begin();
      Assert.assertTrue(transaction.isBegin());
      Assert.assertTrue(transaction.isCurrentPhaseComplete());

      final CountDownLatch commitDelayLatch = new CountDownLatch(1);
      transaction.addListener(testListener1);
      Mockito.doAnswer(new Answer<Object>()
      {
         @Override
         public Object answer(InvocationOnMock invocation) throws Throwable
         {
            commitDelayLatch.await(TEST_TIMEOUT, TimeUnit.MILLISECONDS);
            return null;
         }
      }).when(testListener1).notifyCommit(false);

      new Thread()
      {
         @Override
         public void run()
         {
            try
            {
               transaction.rollback();
               commitDelayLatch.countDown();
            }
            catch (Exception e)
            {
               e.printStackTrace();
               Assert.fail("Error in rollback thread.");
            }
         }
      }.start();

      // Rollback will interrupt the commit.
      transaction.commit();
   }

   @Test(expected = TransactionTimeoutException.class)
   public void testCommitTimeoutWaitingForChildren() throws Exception
   {
      transaction.begin();
      Assert.assertTrue(transaction.isBegin());
      Assert.assertTrue(transaction.isCurrentPhaseComplete());

      final Transaction childTransaction1 = transaction.createNestedTransaction(createMessageContext());
      final Transaction childTransaction2 = transaction.createNestedTransaction(createMessageContext());

      // No need to begin children.

      childTransaction1.commit();
      childTransaction2.rollback();

      transaction.commit();
   }

   @Test
   public void testCommitCancelChildren() throws Exception
   {
      transaction.begin();
      Assert.assertTrue(transaction.isBegin());
      Assert.assertTrue(transaction.isCurrentPhaseComplete());

      final Transaction childTransaction1 = transaction.createNestedTransaction(transaction.getMessageContext());
      final Transaction childTransaction2 = transaction.createNestedTransaction(transaction.getMessageContext());

      new Thread()
      {
         @Override
         public void run()
         {
            Assert.assertEquals(childTransaction1.getParentTransaction(), transaction);
            Assert.assertEquals(childTransaction2.getParentTransaction(), transaction);

            try
            {
               childTransaction1.begin();
               childTransaction1.rollback();
               childTransaction1.cancel();

               childTransaction2.begin();
               childTransaction2.rollback();
               childTransaction2.cancel();
            }
            catch (Exception e)
            {
               e.printStackTrace();
               Assert.fail();
            }
         }
      }.start();

      transaction.commit();
   }

   @Test
   public void testCommitCommitChildren() throws Exception
   {
      transaction.begin();
      Assert.assertTrue(transaction.isBegin());
      Assert.assertTrue(transaction.isCurrentPhaseComplete());

      final Transaction childTransaction1 = transaction.createNestedTransaction(createMessageContext(), "t1");
      final Transaction childTransaction2 = transaction.createNestedTransaction(createMessageContext(), "t2");

      new Thread()
      {
         @Override
         public void run()
         {
            try
            {
               childTransaction1.begin();
               childTransaction1.commit();

               childTransaction2.begin();
               childTransaction2.rollback();
               childTransaction2.begin();
               childTransaction2.commit();
            }
            catch (Exception e)
            {
               e.printStackTrace();
               Assert.fail();
            }
         }
      }.start();

      transaction.commit();
   }

   /**
    * Test having a transaction pause until children are committed, but the transaction is interrupted, then children are rolled
    * back, the interrupt is cleared (commit interrupted exception thrown) and
    **/

   /**
    * @param testContext
    */
   @Autowired
   public void setTestContext(OenContext testContext)
   {
      this.testContext = testContext;
   }
}
