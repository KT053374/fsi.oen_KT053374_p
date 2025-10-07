package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.test.NullMessageProcessor;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.work.WorkPoolDescriptor;
import com.cerner.fsi.oen.work.WorkPoolDescriptorImpl;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.concurrent.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-model-test.xml")
public class MessageProcessorTest
{
   private static final int TIMEOUT_MS = 1000;

   private static final int POOL_SIZE = 2;

   private static final int MESSAGES_COUNT = 10;

   private MessageProcessor messageProcessor;

   @Autowired
   private OenContext testContext;

   @Mock
   private ComChannel mockChannel;

   private final ExecutorService concurrentPool = Executors.newFixedThreadPool(MESSAGES_COUNT);

   /**
    * Call {@link #setWaitForProcessedCount(int)}) to overwrite countdown.
    */
   private CountDownLatch processedMessagesLatch = new CountDownLatch(1);

   /**
    * Call {@link #setWaitForSubmittedCount(int)}) to overwrite countdown.
    */
   private CountDownLatch submittedMessagesLatch = new CountDownLatch(1);

   @Before
   public void setUp() throws InterruptedException {
      MockitoAnnotations.initMocks(this);
      Mockito.when(mockChannel.getOenContext()).thenReturn(testContext);
      Mockito.when(mockChannel.getLock()).thenReturn(new OenLock());

      WorkPoolDescriptor processWorkPoolDescriptor = new WorkPoolDescriptorImpl();
      ((WorkPoolDescriptorImpl) processWorkPoolDescriptor).setCorePoolSize(POOL_SIZE);
      ((WorkPoolDescriptorImpl) processWorkPoolDescriptor).setMaxPoolSize(POOL_SIZE);
      ((WorkPoolDescriptorImpl) processWorkPoolDescriptor).setName(OenWorkManager.PROCESSOR_POOL);
      testContext.getWorkManager().createWorkPool(processWorkPoolDescriptor);
      testContext.getWorkManager().startup();

      messageProcessor = new MessageProcessorFactory() {
         @Override
         public MessageProcessor create(ComChannel channel) {
            return new NullMessageProcessor(channel) {

               @Override
               protected void doSubmit(FlowMessageContext messageContext) {
                  System.err.println("Message submitted! " + messageContext);

                  super.doSubmit(messageContext);

                  submittedMessagesLatch.countDown();
               }

               @Override
               protected void doProcessMessage(FlowMessageContext messageContext) throws InterruptedException {
                  System.err.println("Message processed! " + messageContext);

                  super.doProcessMessage(messageContext);

                  processedMessagesLatch.countDown();
               }
            };
         }
      }.create(mockChannel);
   }

   @After
   public void tearDown()
   {
      testContext.getWorkManager().shutdown();
      testContext.getWorkManager().clear();

      concurrentPool.shutdownNow();
   }

   private void setWaitForProcessedCount(int waitForProcessedCount) {
      this.processedMessagesLatch = new CountDownLatch(waitForProcessedCount);
   }

   private void setWaitForSubmittedCount(int waitForSubmittedCount) {
      this.submittedMessagesLatch = new CountDownLatch(waitForSubmittedCount);
   }

   private void waitForSubmitted() {
      try {
         submittedMessagesLatch.await(TIMEOUT_MS, TimeUnit.MILLISECONDS);
      } catch (InterruptedException e) {
         throw new RuntimeException(e);
      }
   }

   private void waitForProcessed() {
      try {
         processedMessagesLatch.await(TIMEOUT_MS, TimeUnit.MILLISECONDS);
      } catch (InterruptedException e) {
         throw new RuntimeException(e);
      }
   }

   @Test
   public void testStartWithNoSubmittedMessages()
   {
      Mockito.when(mockChannel.getMaxActiveMessages()).thenReturn(1);
      Mockito.when(mockChannel.getMaxWaitingMessages()).thenReturn(1);

      messageProcessor.start();

      Assert.assertTrue(messageProcessor.isStarted());
   }

   @Test
   public void testStopWithNoSubmittedMessages() throws InterruptedException
   {
      Mockito.when(mockChannel.getMaxActiveMessages()).thenReturn(1);
      Mockito.when(mockChannel.getMaxWaitingMessages()).thenReturn(1);

      messageProcessor.start();

      Assert.assertTrue(messageProcessor.isStarted());

      messageProcessor.stop();

      Assert.assertFalse(messageProcessor.isStarted());
   }

   @Test
   public void testSubmitWithoutStarting() throws InterruptedException
   {
      Mockito.when(mockChannel.getMaxActiveMessages()).thenReturn(1);
      Mockito.when(mockChannel.getMaxWaitingMessages()).thenReturn(1);

      FlowMessageContext messageContext = Mockito.mock(FlowMessageContext.class);

      messageProcessor.submit(messageContext);

      // The message was not submitted.
      Assert.assertEquals(0, messageProcessor.getSubmittedMessagesCount());
   }

   @Test
   public void testSubmit() throws InterruptedException
   {
      Mockito.when(mockChannel.getMaxActiveMessages()).thenReturn(1);
      Mockito.when(mockChannel.getMaxWaitingMessages()).thenReturn(1);

      FlowMessageContext messageContext = Mockito.mock(FlowMessageContext.class);

      messageProcessor.start();

      messageProcessor.submit(messageContext);

      // The message was submitted.
      Assert.assertEquals(1, messageProcessor.getSubmittedMessagesCount());

      waitForProcessed();

      Assert.assertEquals(1, messageProcessor.getSubmittedMessagesCount());
      Assert.assertEquals(1, messageProcessor.getProcessedMessagesCount());
   }

   @Test
   public void testSubmitMultiple() throws InterruptedException
   {
      setWaitForProcessedCount(MESSAGES_COUNT);
      Mockito.when(mockChannel.getMaxActiveMessages()).thenReturn(1);
      Mockito.when(mockChannel.getMaxWaitingMessages()).thenReturn(MESSAGES_COUNT);

      messageProcessor.start();

      for (int i = 0; i < MESSAGES_COUNT; i++)
      {
         FlowMessageContext messageContext = Mockito.mock(FlowMessageContext.class);
         messageProcessor.submit(messageContext);
      }

      // The message was submitted.
      Assert.assertEquals(MESSAGES_COUNT, messageProcessor.getSubmittedMessagesCount());

      waitForProcessed();

      Assert.assertEquals(MESSAGES_COUNT, messageProcessor.getSubmittedMessagesCount());
      Assert.assertEquals(MESSAGES_COUNT, messageProcessor.getProcessedMessagesCount());
   }

   @Test
   public void testSubmitMultipleConcurrent() throws InterruptedException
   {
      setWaitForProcessedCount(MESSAGES_COUNT);
      setWaitForSubmittedCount(MESSAGES_COUNT);
      Mockito.when(mockChannel.getMaxActiveMessages()).thenReturn(1);
      Mockito.when(mockChannel.getMaxWaitingMessages()).thenReturn(MESSAGES_COUNT);

      messageProcessor.start();

      for (int i = 0; i < MESSAGES_COUNT; i++)
      {
         concurrentPool.execute(new Runnable() {
            @Override
            public void run()
            {
               FlowMessageContext messageContext = Mockito.mock(FlowMessageContext.class);
               try {
                  messageProcessor.submit(messageContext);
               } catch (InterruptedException e) {
                  throw new RuntimeException(e);
               }
            }
         });
      }

      // Submits are concurrent so must wait first.
      waitForSubmitted();

      // The message was submitted.
      Assert.assertEquals(MESSAGES_COUNT, messageProcessor.getSubmittedMessagesCount());

      waitForProcessed();

      Assert.assertEquals(MESSAGES_COUNT, messageProcessor.getSubmittedMessagesCount());
      Assert.assertEquals(MESSAGES_COUNT, messageProcessor.getProcessedMessagesCount());
   }
}