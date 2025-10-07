package com.cerner.fsi.oen.common.util;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class ThreadPauser
{
   protected static final Logger log = LoggerFactory.getLogger(ThreadPauser.class);

   public static abstract class ObjectMonitorThreadPauser extends ThreadPauser
   {
      private final Object lockObject;

      public ObjectMonitorThreadPauser()
      {
         this(new Object());
      }

      public ObjectMonitorThreadPauser(Object lockObject)
      {
         this.lockObject = lockObject;
      }

      public final boolean pause(long timeout) throws InterruptedException
      {
         long remainingTimeout = timeout;

         try
         {
            synchronized (lockObject)
            {
               if (log.isTraceEnabled())
               {
                  String message = getInLockMessage();
                  if (message != null)
                     log.trace(message);
               }

               while (!wakeupCondition())
               {
                  final long elapsedTimeStart = timeout > -1 ? System.currentTimeMillis() : 0;

                  try
                  {
                     if (timeout > -1)
                     {
                        lockObject.wait(remainingTimeout);
                     }
                     else
                     {
                        lockObject.wait();
                     }
                  }
                  catch (InterruptedException e)
                  {
                     if (log.isDebugEnabled())
                     {
                        log.debug("", e);
                     }

                     throw e;
                  }

                  if (timeout > -1)
                  {
                     final long elapsedTimeEnd = System.currentTimeMillis();
                     remainingTimeout -= (elapsedTimeEnd - elapsedTimeStart);

                     if (remainingTimeout <= 0)
                     {
                        break;
                     }
                  }
               }

               return wakeupCondition();
            }
         }
         finally
         {
            if (log.isTraceEnabled())
            {
               String message = getOutLockMessage();
               if (message != null)
                  log.trace(message);
            }
         }
      }
   }

   public static abstract class LockThreadPauser extends ThreadPauser
   {
      private final Lock lock;

      private final Condition waitCondition;

      public LockThreadPauser(Lock lock, Condition waitCondition)
      {
         this.lock = lock;
         this.waitCondition = waitCondition;
      }

      public final boolean pause(long timeout) throws InterruptedException
      {
         long remainingTimeout = timeout;
         lock.lock();
         try
         {
            if (log.isTraceEnabled())
            {
               String message = getInLockMessage();
               if (message != null)
                  log.trace(message);
            }

            while (!wakeupCondition())
            {
               final long elapsedTimeStart = timeout > -1 ? System.currentTimeMillis() : 0;

               try
               {
                  if (timeout > -1)
                  {
                     waitCondition.await(remainingTimeout, TimeUnit.MILLISECONDS);
                  }
                  else
                  {
                     waitCondition.await();
                  }
               }
               catch (InterruptedException e)
               {
                  if (log.isDebugEnabled())
                  {
                     log.debug("", e);
                  }

                  throw e;
               }

               if (timeout > -1)
               {
                  final long elapsedTimeEnd = System.currentTimeMillis();
                  remainingTimeout -= (elapsedTimeEnd - elapsedTimeStart);

                  if (remainingTimeout <= 0)
                  {
                     break;
                  }
               }
            }

            return wakeupCondition();
         }
         finally
         {
            lock.unlock();

            if (log.isTraceEnabled())
            {
               String message = getOutLockMessage();
               if (message != null)
                  log.trace(message);
            }
         }
      }
   }

   protected abstract boolean pause(long timeout) throws InterruptedException;

   protected abstract boolean wakeupCondition();

   protected String getInLockMessage()
   {
      return null;
   }

   protected String getOutLockMessage()
   {
      return null;
   }
}
