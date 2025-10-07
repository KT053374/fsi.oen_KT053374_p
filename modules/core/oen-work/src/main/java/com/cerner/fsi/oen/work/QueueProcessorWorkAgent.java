package com.cerner.fsi.oen.work;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.QueueProcessor;
import com.cerner.fsi.oen.work.i18n.OenWorkI18n;

public abstract class QueueProcessorWorkAgent<E>
{
   private static final Logger log = LoggerFactory.getLogger(QueueProcessorWorkAgent.class);

   protected final BlockingQueue<E> queue;

   protected final Lock queueLock;

   protected final QueueProcessor<E> queueProcessor;

   protected final WorkManagerExecutor executor;

   public QueueProcessorWorkAgent(BlockingQueue<E> queue, WorkManagerExecutor executor)
   {
      this(queue, new ReentrantLock(), executor);
   }

   public QueueProcessorWorkAgent(BlockingQueue<E> queue, Lock queueLock, WorkManagerExecutor executor)
   {
      this.queue = queue;
      this.queueLock = queueLock;
      this.executor = executor;

      this.queueProcessor = initQueueProcessor();
   }

   protected abstract QueueProcessor<E> initQueueProcessor();

   public void submit(E e) throws InterruptedException
   {
      queue.put(e);

      try
      {
         queueLock.lock();

         if (!doSubmit(e))
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenWorkI18n.get("oen.queue_agent.submit.err.not_submitted", getLoggingContext(), e));
            }

            return;
         }
         else
         {
            // A handler thread is already polling this queue.
            if (queueProcessor.isProcessing() && !queueProcessor.isPaused())
            {
               if (log.isTraceEnabled())
               {
                  log.trace(OenWorkI18n.get("oen.queue_agent.submit.is_working", getLoggingContext()));
               }
            }
            else
            {
               // May already be processing but is just paused.
               queueProcessor.setProcessing(true);

               if (log.isTraceEnabled())
               {
                  log.trace(OenWorkI18n.get("oen.queue_agent.submitting_work", getLoggingContext(), executor.getPoolName()));
               }

               // TODO move outside lock and recheck state in queue processor
               // (Executor interface technically does not guarantee async execution and we don't want to hold the queue lock for
               // the entire execution in that case)

               executor.execute(new Work()
               {
                  @Override
                  public void doRun()
                  {
                     try
                     {
                        QueueProcessorWorkAgent.this.queueProcessor.processQueue();
                     }
                     catch (InterruptedException ie)
                     {
                        Thread.currentThread().interrupt();
                        return;
                     }
                  }
               });
            }
         }
      }
      finally
      {
         queueLock.unlock();
      }
   }

   protected boolean doSubmit(E e)
   {
      return true;
   }

   protected abstract String getLoggingContext();
}
