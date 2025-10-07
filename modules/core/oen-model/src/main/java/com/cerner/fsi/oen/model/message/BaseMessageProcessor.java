package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.state.NameableUtils;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.work.OenWork;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.locks.Condition;

public abstract class BaseMessageProcessor implements MessageProcessor
{
   protected static final Logger log = LoggerFactory.getLogger(MessageProcessor.class);

   private final String name;

   protected final ComChannel channel;

   private final OenLock channelLock;

   private volatile int maxUnprocessedMessagesCount;

   private volatile BlockingQueue<FlowMessageContext> processQueue;

   private volatile int activeMessagesCount;

   private volatile int submittedMessagesCount;

   private volatile int processedMessagesCount;

   private volatile long lastSubmittedMessageTime;

   private volatile long lastProcessedMessageTime;

   private volatile boolean isStarted;

   private volatile int submitters;

   private final Condition canSubmitCondition;

   public BaseMessageProcessor(ComChannel channel)
   {
      this.channel = channel;
      channelLock = channel.getLock();
      canSubmitCondition = channelLock.newCondition();

      name = "{MsgProcessor:" + channel.getName() + "}";
   }

   @Override
   public void start()
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.message_processor.starting", name));
      }

      channelLock.lock();
      try
      {
         if (isStarted)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.message_processor.err.is_started", name));
            }

            return;
         }

         maxUnprocessedMessagesCount = channel.getMaxWaitingMessages() + channel.getMaxActiveMessages();

         processQueue = new ArrayBlockingQueue<FlowMessageContext>(maxUnprocessedMessagesCount, true);

         doStart();

         isStarted = true;
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.message_processor.started", name));
      }
   }

   protected abstract void doStart();

   @Override
   public List<FlowMessageContext> stop() throws InterruptedException
   {
      final List<FlowMessageContext> unprocessedMessages = new LinkedList<FlowMessageContext>();

      if (log.isTraceEnabled())
      {
         log.trace(OenModelI18n.get("oen.message_processor.stopping", name));
      }

      channelLock.lock();
      try
      {
         if (!isStarted)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenModelI18n.get("oen.message_processor.stop.err.not_started", name));
            }

            return unprocessedMessages;
         }

         if (log.isTraceEnabled())
         {
            log.trace("[activeMessagesCount = " + activeMessagesCount + "], [submitters = " + submitters + "]");
         }

         isStarted = false;

         unprocessedMessages.addAll(this.processQueue);
         canSubmitCondition.signalAll();

         // Skip unprocessed messages for cleaner transaction interrupts.
         skipMessages(unprocessedMessages);

         // Drain submitted messages that are both waiting and active. There is a chance some active
         // messages might actually complete successfully, even though they are also being returned
         // as unprocessed. Erring on the side of caution, some duplicate processing may result.
         processQueue.clear();
         this.processQueue = null;

         doStop();

         if (log.isTraceEnabled())
         {
            log.trace("[unprocessedMessages = " + NameableUtils.listNames(unprocessedMessages) + "]");
         }

         activeMessagesCount = 0;
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.message_processor.stopped", name, NameableUtils.listNames(unprocessedMessages)));
      }

      return unprocessedMessages;
   }

   private void skipMessages(List<FlowMessageContext> messages)
   {
      for (FlowMessageContext message : messages)
      {
         message.skip();
      }
   }

   protected abstract void doStop();

   @Override
   public void submit(final FlowMessageContext messageContext) throws InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.message_processor.submitting", name, messageContext.getName()));
      }

      final BlockingQueue<FlowMessageContext> processQueue;

      channelLock.lock();
      try
      {
         // TODO eventually allow messages to be submitted even if processor not yet started.

         if (!isStarted)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenModelI18n.get("oen.message_processor.err.submitted_not_started", name, messageContext.getName()));
            }

            return;
         }

         submitters++;
         submittedMessagesCount++;
         lastSubmittedMessageTime = System.currentTimeMillis();

         processQueue = this.processQueue;

         if (log.isTraceEnabled())
         {
            log.trace("[submitters = " + submitters + ", [activeMessagesCount = " + activeMessagesCount
                    + ", submittedMessagesCount = " + submittedMessagesCount + ", processedMessagesCount = " + processedMessagesCount
                    + "], [lastSubmittedMessageTime = " + lastSubmittedMessageTime + "], [lastProcessedMessageTime = "
                    + lastProcessedMessageTime + "], [unprocessedMessages = " + NameableUtils.listNames(processQueue) + "]");
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.message_processor.submitted_count", name, messageContext.getName(),
                    processQueue.size()));
         }
      }
      finally
      {
         channelLock.unlock();
      }

      if (processQueue != null)
      {
         doSubmit(messageContext);

         processQueue.put(messageContext);
      }

      channelLock.lock();
      try
      {
         if (log.isDebugEnabled())
         {
            log.debug("[Enable message throttle : " + channel.isEnableMessageThrottle());
         }
         
         //Added the enableMessageThrottle check to filter out ThreadPauser logic, 
         //which causes eRx transaction failures. Default value for enableMessageThrottle is true
         if (channel.isEnableMessageThrottle())
         {
            // Will block if the max waiting + active has been exceeded.
            new LockThreadPauser(channelLock, canSubmitCondition)
            {
               @Override
               protected boolean wakeupCondition() 
               {
                  return processQueue.size() < maxUnprocessedMessagesCount;
               }
           }.pause(-1);
         }

         startProcessingWork();

         submitters--;

         if (log.isTraceEnabled())
         {
            log.trace("[submitters = " + submitters + "]");
         }
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.message_processor.submitted", name, messageContext.getName()));
      }
   }

   protected abstract void doSubmit(FlowMessageContext messageContext) throws InterruptedException;

   private void startProcessingWork() throws InterruptedException
   {
      assert channelLock.isHeldByCurrentThread() : "Calling thread must hold the channel lock.";

      if (!isStarted())
      {
         return;
      }

      // The max number of active messages are already being processed, so do not start a new unit
      // of work to process the queue; an existing unit of work will poll the submitted message from
      // the process queue.
      if (activeMessagesCount >= channel.getMaxActiveMessages())
      {
         return;
      }

      ++activeMessagesCount;

      if (log.isTraceEnabled())
      {
         log.trace("[activeMessagesCount = " + activeMessagesCount + "]");
      }

      channel.getOenContext()
              .getWorkManager()
              .getWorkPool(OenWorkManager.PROCESSOR_POOL)
              .getExecutor()
              .execute(new OenWork(channel)
              {
                 @Override
                 public void doRun()
                 {
                    try
                    {
                       FlowMessageContext messageContext;

                       do
                       {
                          messageContext = null;

                          channelLock.lock();
                          try
                          {
                             if (isStarted())
                             {
                                messageContext = processQueue.poll();

                                if (messageContext == null)
                                {
                                   activeMessagesCount--;

                                   if (log.isTraceEnabled())
                                   {
                                      log.trace("[activeMessagesCount = " + activeMessagesCount + "]");
                                   }
                                }
                                else
                                {
                                   if (log.isDebugEnabled())
                                   {
                                      log.debug(OenModelI18n.get("oen.message_processor.processing", name, messageContext.getName(),
                                              activeMessagesCount));
                                   }
                                }
                             }
                          }
                          finally
                          {
                             channelLock.unlock();
                          }

                          if (messageContext != null)
                          {
                             processMessage(messageContext);
                          }

                       } while (messageContext != null);
                    }
                    catch (InterruptedException ie)
                    {
                       if (log.isDebugEnabled())
                       {
                          log.debug(OenModelI18n.get("oen.message_processor.err.interrupted", name));
                       }

                       Thread.currentThread().interrupt();
                       return;
                    }
                    finally
                    {
                       if (log.isDebugEnabled())
                       {
                          log.debug(OenModelI18n.get("oen.message_processor.work_done", name));
                       }
                    }
                 }
              });
   }

   private void processMessage(FlowMessageContext messageContext) throws InterruptedException
   {
      if (isStarted())
      {
         doProcessMessage(messageContext);
      }
   }

   protected void doProcessMessage(FlowMessageContext messageContext) throws InterruptedException
   {
      completeProcessing(messageContext);
   }

   private void completeProcessing(FlowMessageContext messageContext)
   {
      channelLock.lock();
      try
      {
         messageContext.markProcessed();

         if (isStarted())
         {
            ++processedMessagesCount;
            lastProcessedMessageTime = System.currentTimeMillis();

            if (maxUnprocessedMessagesCount > 0)
            {
               if (processQueue.size() < maxUnprocessedMessagesCount)
               {
                  canSubmitCondition.signalAll();
               }
            }

            if (log.isTraceEnabled())
            {
               log.trace("[activeMessagesCount = " + activeMessagesCount + ", submittedMessagesCount = " + submittedMessagesCount
                       + ", processedMessagesCount = " + processedMessagesCount + "], [lastSubmittedMessageTime = "
                       + lastSubmittedMessageTime + "], [lastProcessedMessageTime = " + lastProcessedMessageTime
                       + "], [unprocessedMessages = " + NameableUtils.listNames(processQueue) + "]");
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.message_processor.completed", name, messageContext.getName(), activeMessagesCount));
            }
         }
         else
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.message_processor.interrupted", name, messageContext.getName(), activeMessagesCount));
            }
         }
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public abstract void handleException(Exception e);

   @Override
   public String getName()
   {
      return name;
   }

   @Override
   public boolean isStarted()
   {
      return isStarted;
   }

   @Override
   public boolean isSubmitting()
   {
      return submitters > 0;
   }

   @Override
   public int getActiveMessagesCount()
   {
      return activeMessagesCount;
   }

   @Override
   public int getSubmittedMessagesCount()
   {
      return submittedMessagesCount;
   }

   @Override
   public int getProcessedMessagesCount()
   {
      return processedMessagesCount;
   }

   @Override
   public long getLastSubmittedMessageTime()
   {
      return lastSubmittedMessageTime;
   }

   @Override
   public long getLastProcessedMessageTime()
   {
      return lastProcessedMessageTime;
   }

   @Override
   public ComChannel getComChannel()
   {
      return channel;
   }
}