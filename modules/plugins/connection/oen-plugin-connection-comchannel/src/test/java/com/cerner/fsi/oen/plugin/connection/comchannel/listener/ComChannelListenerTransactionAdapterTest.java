package com.cerner.fsi.oen.plugin.connection.comchannel.listener;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.internal.matchers.CapturingMatcher;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.transaction.Transaction;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.plugin.connection.comchannel.listener.ComChannelListenerTransactionAdapter.ComChannelListenerTransactionAdapterContext;
import com.cerner.fsi.oen.queue.model.BaseManagedQueueListener;

public class ComChannelListenerTransactionAdapterTest
{
   private final long triggerId = 123456;
   private final long deferTime = 10000;

   @Test
   public void test() throws Exception
   {
      // argument captures used to capture trigger id and scheduledTime used when deferNuked is
      // called
      CapturingMatcher<Long> triggerIdCapturer = new CapturingMatcher<Long>();
      CapturingMatcher<Long> scheduledTimeCapturer = new CapturingMatcher<Long>();
      CapturingMatcher<Long> startTimeCapturer = new CapturingMatcher<Long>();

      // condition setting
      ComChannelListenerConnectionAdapter connectionAdapter = Mockito.mock(ComChannelListenerConnectionAdapter.class);
      @SuppressWarnings("rawtypes")
      BaseManagedQueueListener managedQueueListener = Mockito.mock(BaseManagedQueueListener.class);
      SourceMessageContext context = new MessageContextTestHelper.SourceMessageContextBuilder().build();
      SourceMessageContext spyContext = Mockito.spy(context);
      // flowMessagecontext with sourceMessagecontext. default to not skip
      final FlowMessageContext mockedFlowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(
            spyContext).build();
      // defet time
      spyContext.defer(deferTime);
      Transaction mockedTransaction = new Transaction(mockedFlowMessageContext);
      Mockito.when(connectionAdapter.getManagedQueueListener()).thenReturn(managedQueueListener);
      OenLock connectionAdapterLock = new OenLock();
      ComChannelListenerTransactionAdapter testAdapter = new ComChannelListenerTransactionAdapter(connectionAdapter,
            connectionAdapterLock);
      ComChannelListenerTransactionAdapterContext mockedTransactionContext = new ComChannelListenerTransactionAdapterContext(
            testAdapter, mockedTransaction, null);
      // set trigger id
      mockedTransactionContext.setTriggerId(triggerId);

      long beforeDoPerformTransaction = System.currentTimeMillis();

      testAdapter.init();
      testAdapter.doPerformTransaction(mockedTransactionContext);

      long afterDoPerformTransaction = System.currentTimeMillis() + deferTime;

      // verify deferNuke was called
      Mockito.verify(managedQueueListener).deferNuked(Mockito.longThat(triggerIdCapturer), Mockito.longThat(scheduledTimeCapturer), Mockito.longThat(startTimeCapturer));

      long passedScheduledTime = scheduledTimeCapturer.getLastValue().longValue();

      // validate trigger id and scheduled time
      Assert.assertTrue(passedScheduledTime >= beforeDoPerformTransaction && passedScheduledTime <= afterDoPerformTransaction);
      Assert.assertEquals(triggerId, triggerIdCapturer.getLastValue().longValue());
   }

}
