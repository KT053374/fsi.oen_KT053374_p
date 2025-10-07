package com.cerner.fsi.oen.work;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.state.Nameable;

public abstract class Work implements Runnable, ExceptionHandler
{
   private static final Logger log = LoggerFactory.getLogger(Work.class);

   protected ExceptionHandler exceptionHandler;

   private final Nameable nameable;

   private static final ThreadLocal<Thread> callingThread = new ThreadLocal<Thread>();

   public Work()
   {
      this(null);
   }

   public Work(Nameable nameable)
   {
      this.nameable = nameable;
   }

   @Override
   public void run()
   {
      Thread thread = Thread.currentThread();

      Thread callingThread = Work.callingThread.get();
      Work.callingThread.set(thread);

      String oldThreadName = thread.getName();
      String newThreadName = oldThreadName;

      if (nameable != null && (thread != callingThread))
      {
         newThreadName = oldThreadName + "{" + nameable.getName() + "}";
         thread.setName(newThreadName);
      }

      try
      {
         doRun();
      }
      finally
      {
         thread.setName(oldThreadName);
      }
   }

   protected abstract void doRun();

   @Override
   public void handleException(Exception e)
   {
      try
      {
         if (exceptionHandler == null)
            throw e;

         exceptionHandler.handleException(e);
      }
      catch (Throwable t)
      {
         logException(t);
      }
   }

   public ExceptionHandler getExceptionHandler()
   {
      return exceptionHandler;
   }

   public void setExceptionHandler(ExceptionHandler exceptionHandler)
   {
      this.exceptionHandler = exceptionHandler;
   }

   private void logException(Throwable t)
   {
      log.error("", t);
      System.err.println("\nUNHANDLED EXCEPTION:\n");
      t.printStackTrace();
   }
}