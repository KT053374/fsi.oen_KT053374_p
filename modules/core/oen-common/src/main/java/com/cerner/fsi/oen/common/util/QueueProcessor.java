package com.cerner.fsi.oen.common.util;

import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;

public abstract class QueueProcessor<E>
{
   private static final Logger log = LoggerFactory.getLogger(QueueProcessor.class);

   private final Queue<E> queue;

   private final Lock queueLock;

   private volatile boolean isProcessing;

   private volatile boolean isComplete;

   private volatile boolean isPaused;

   public QueueProcessor(BlockingQueue<E> queue)
   {
      this(queue, new ReentrantLock());
   }

   public QueueProcessor(BlockingQueue<E> queue, Lock queueLock)
   {
      this.queue = queue;
      this.queueLock = queueLock;
   }

   public void processQueue() throws InterruptedException
   {
      E e;

      queueLock.lock();
      try
      {
         if (!isProcessing)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.queue_processor.not_processing", getLoggingContext()));
            }

            return;
         }

         isPaused = false;
         isComplete = false;

         beforeProcessing();

         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.queue_processor.polling", getLoggingContext(), queue.size()));
         }

         e = queue.peek();
      }
      finally
      {
         queueLock.unlock();
      }

      do
      {
         if (e != null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenCommonI18n.get("oen.queue_processor.polled", getLoggingContext(), e, queue.size()));
            }

            if (!processQueueElement(e))
            {
               queueLock.lock();
               try
               {
                  isPaused = true;
                  pausedProcessing();
                  break;
               }
               finally
               {
                  queueLock.unlock();
               }
            }

            queueLock.lock();
            try
            {
               // Fully processed queue item.
               queue.remove(e);

               if (log.isTraceEnabled())
               {
                  log.trace(OenCommonI18n.get("oen.queue_processor.polling", getLoggingContext(), queue.size()));
               }

               e = queue.peek();
            }
            finally
            {
               queueLock.unlock();
            }
         }
         else
         {
            queueLock.lock();
            try
            {
               if (log.isTraceEnabled())
               {
                  log.trace(OenCommonI18n.get("oen.queue_processor.polling", getLoggingContext(), queue.size()));
               }

               e = queue.peek();

               if (e == null)
               {
                  isProcessing = false;
                  isComplete = true;
                  afterProcessing();
                  break;
               }
            }
            finally
            {
               queueLock.unlock();
            }
         }
      } while (true);
   }

   protected void beforeProcessing()
   {
   }

   protected abstract boolean processQueueElement(E e) throws InterruptedException;

   protected void pausedProcessing()
   {
   }

   protected void afterProcessing()
   {
   }

   protected abstract String getLoggingContext();

   public boolean isProcessing()
   {
      return isProcessing;
   }

   public void setProcessing(boolean isProcessing)
   {

      this.isProcessing = isProcessing;
   }

   public boolean isPaused()
   {
      return isPaused;
   }

   public boolean isComplete()
   {
      return isComplete;
   }

   public Lock getQueueLock()
   {
      return queueLock;
   }

   public Queue<E> getQueue()
   {
      return queue;
   }
}
