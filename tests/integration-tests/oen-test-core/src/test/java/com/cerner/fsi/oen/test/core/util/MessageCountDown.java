package com.cerner.fsi.oen.test.core.util;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.Assert;

import com.cerner.fsi.oen.model.comchannel.ComChannelClosedEvent;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageProcessedEvent;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;

public class MessageCountDown
{
   private OenContext oenContext;

   private List<CountDown> countDowns = new LinkedList<CountDown>();

   public MessageCountDown(OenContext oenContext)
   {
      this.oenContext = oenContext;
   }

   public MessageCountDown countDownMessagesForChannel(String channelName, int messageCount)
   {
      countDowns.add(new CountDown(channelName, messageCount));
      return this;
   }

   public void await(long timeout, Callable<?> callback) throws Exception
   {
      EventSubscriptionFacet<Step, OpenEngineEvent> facetProcessed = new EventSubscriptionFacet<Step, OpenEngineEvent>(
            new MessageCountDownStep(), new MessageProcessedEvent(oenContext), 99);
      oenContext.getDefaultSubscriptionRegistry().subscribe(facetProcessed);

      EventSubscriptionFacet<Step, OpenEngineEvent> facetClosed = new EventSubscriptionFacet<Step, OpenEngineEvent>(
            new MessageCountDownStep(), new ComChannelClosedEvent(oenContext), 99);
      oenContext.getDefaultSubscriptionRegistry().subscribe(facetClosed);

      long remainingTimeout = timeout;
      final long elapsedTimeStart = timeout > -1 ? System.currentTimeMillis() : 0;

      callback.call();

      for (CountDown countDown : countDowns)
      {
         if (timeout > -1)
         {
            countDown.latch.await(remainingTimeout, TimeUnit.MILLISECONDS);

            final long elapsedTimeEnd = System.currentTimeMillis();
            remainingTimeout -= (elapsedTimeEnd - elapsedTimeStart);

            if (remainingTimeout <= 0)
            {
               break;
            }
         }
         else
         {
            countDown.latch.await();
         }
      }

      oenContext.getDefaultSubscriptionRegistry().unsubscribe(facetProcessed);
      oenContext.getDefaultSubscriptionRegistry().unsubscribe(facetClosed);
   }

   public void assertCountDownSuccess()
   {
      for (CountDown countDown : countDowns)
      {
         if (countDown.fail)
         {
            Assert.fail("Messages failed to process through Comchannel [" + countDown.channelName + "] due to an error.");
         }

         Assert.assertEquals("Messages failed to process through Comchannel [" + countDown.channelName + "]. Expected "
               + countDown.messageCount + " was " + (countDown.messageCount - countDown.latch.getCount()), 0,
               countDown.latch.getCount());
      }
   }

   public class MessageCountDownStep extends BaseStep
   {
      public MessageCountDownStep()
      {
         super("MessageCountDownStep{" + countDowns + "}");
      }

      @Override
      public Class<?>[] getHandledEventTypes()
      {
         return new Class<?>[] { ProcessLevelEvent.class, ChannelLevelEvent.class };
      }

      @Override
      protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
      {
         String channelName = event.getComChannel().getName();
         countdown(channelName, false);
      }

      @Override
      protected void handleEvent(ChannelLevelEvent event) throws OpenEngineException, InterruptedException
      {
         String channelName = event.getComChannel().getName();
         countdown(channelName, true);
      }

      private void countdown(String channelName, boolean fail)
      {
         for (CountDown countDown : countDowns)
         {
            if (countDown.channelName.endsWith(channelName))
            {
               System.err.println("countdown for ComChannel [" + channelName + "]" + ": "
                     + (countDown.messageCount - countDown.latch.getCount()) + " of " + countDown.messageCount);

               if (fail)
                  countDown.fail();
               else
                  countDown.latch.countDown();
               System.err.println("###################################################################");

               return;
            }
         }

         throw new IllegalStateException("No countdown latch found for ComChannel with name " + channelName + ".");
      }
   }

   private static class CountDown
   {
      final String channelName;

      final int messageCount;

      final CountDownLatch latch;

      boolean fail;

      CountDown(String channelName, int messageCount)
      {
         this.channelName = channelName;
         this.messageCount = messageCount;
         this.latch = new CountDownLatch(messageCount);
      }

      void fail()
      {
         fail = true;
      }
   }
}