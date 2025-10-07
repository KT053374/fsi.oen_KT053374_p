package com.cerner.fsi.oen.work;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;

public class WorkManager<W extends Work>
{
   private static final Logger log = LoggerFactory.getLogger(WorkManager.class);

   private final Map<String, WorkPool> workPools = new ConcurrentHashMap<String, WorkPool>();

   private volatile boolean isStarted;

   private final Map<String, Thread> shutdownThreads = new HashMap<String, Thread>();

   public WorkManager()
   {
   }

   public WorkPool getWorkPool(String poolName)
   {
      if (poolName == null)
      {
         return null;
      }

      WorkPool pool = workPools.get(poolName);
      if (pool == null)
      {
         throw new IllegalArgumentException(OenCommonI18n.get("oen.work.err.pool_not_found", poolName));
      }

      return pool;
   }

   public boolean workPoolExists(String poolName)
   {
      if (poolName == null)
      {
         return false;
      }

      return workPools.containsKey(poolName);
   }

   public synchronized WorkPool createWorkPool(WorkPoolDescriptor poolDescriptor)
   {
      if (log.isTraceEnabled())
      {
         log.trace("[poolDescriptor = " + poolDescriptor + "]");
      }

      final String poolName = poolDescriptor.getName();

      WorkPool pool = workPools.get(poolName);
      if (pool != null)
      {
         throw new IllegalArgumentException(OenCommonI18n.get("oen.work.err.duplicate_pool", poolName));
      }

      final WorkManagerExecutor executor = new WorkManagerExecutor(poolDescriptor);
      pool = new WorkPool(poolDescriptor, executor);
      workPools.put(poolName, pool);

      if (log.isTraceEnabled())
      {
         log.trace("[workPools = " + workPools + "]");
      }

      if (isStarted)
      {
         try
         {
            waitForPoolShutdown(poolName);

            if (log.isTraceEnabled())
            {
               log.trace("[executor = " + executor + "]");
            }

            executor.startup();
         }
         catch (InterruptedException e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }

            Thread.currentThread().interrupt();
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get("oen.work.pool_created", poolName));
      }

      return pool;
   }

   private void waitForPoolShutdown(String poolName) throws InterruptedException
   {
      assert Thread.holdsLock(this) : "Calling thread must hold the WorkManager monitor lock.";

      synchronized (shutdownThreads)
      {
         Thread shutdownThread;
         while ((shutdownThread = shutdownThreads.get(poolName)) != null)
         {
            if (log.isTraceEnabled())
            {
               log.trace("[shutdownThread = " + shutdownThread + "]");
            }

            // Wait until shutdown is complete; other shutdown threads may wake up this thread, in which case the loop will repeat.
            shutdownThreads.wait();
         }
      }
   }

   public synchronized WorkPool removeWorkPool(final String poolName)
   {
      final WorkPool pool = workPools.remove(poolName);

      if (log.isTraceEnabled())
      {
         log.trace("[workPools = " + workPools + "]");
      }

      if (pool == null)
      {
         return null;
      }

      final Map<String, Thread> shutdownThreads = this.shutdownThreads;

      // Shutdown in a separate thread so that a thread from the same pool can issue the shutdown.
      Runnable shutdownRunnable = new Runnable()
      {
         @Override
         public void run()
         {
            pool.executor.shutdown();

            synchronized (shutdownThreads)
            {
               Thread shutdownThread = shutdownThreads.remove(poolName);
               assert shutdownThread != null : "Shutdown thread concurrency error.";

               if (log.isTraceEnabled())
               {
                  log.trace("[shutdownThreads = " + shutdownThreads + "]");
               }

               // Notify any thread waiting to recreate the pool and start the new executor under the same pool name.
               shutdownThreads.notifyAll();
            }
         }
      };
      Thread shutdownThread = new Thread(shutdownRunnable, "shutdown-pool-" + poolName);
      shutdownThreads.put(poolName, shutdownThread);

      if (log.isTraceEnabled())
      {
         log.trace("[shutdownThreads = " + shutdownThreads + "]");
      }

      shutdownThread.start();

      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get("oen.work.pool_removed", poolName));
      }

      return pool;
   }

   public synchronized void startup()
   {
      isStarted = true;

      for (WorkPool pool : workPools.values())
      {
         if (!pool.executor.isRunning())
         {
            pool.executor.startup();

            if (log.isDebugEnabled())
            {
               log.debug(OenCommonI18n.get("oen.work.pool_startup", pool.getName()));
            }
         }
      }
   }

   public synchronized void shutdown()
   {
      if (log.isTraceEnabled())
      {
         log.trace("[workPools = " + workPools + "]");
      }

      for (WorkPool pool : workPools.values())
      {
         if (pool.executor.isRunning())
         {
            pool.executor.shutdown();

            if (log.isDebugEnabled())
            {
               log.debug(OenCommonI18n.get("oen.work.pool_shutdown", pool.getName()));
            }
         }
      }

      isStarted = false;
   }

   public synchronized void clear()
   {
      if (isStarted)
      {
         throw new IllegalStateException(OenCommonI18n.get("oen.work.err.clear.is_started"));
      }

      workPools.clear();

      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get("oen.work.cleared"));
      }
   }

   public Collection<WorkPool> getAllWorkPools()
   {
      return new ArrayList<WorkPool>(workPools.values());
   }

   public boolean isStarted()
   {
      return isStarted;
   }
}
