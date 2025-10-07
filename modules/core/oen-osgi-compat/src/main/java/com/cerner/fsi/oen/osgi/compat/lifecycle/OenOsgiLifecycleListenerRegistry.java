package com.cerner.fsi.oen.osgi.compat.lifecycle;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import com.cerner.fsi.oen.osgi.compat.lifecycle.OenOsgiLifecycleListenerRegistry.OenOsgiLifecycleListener.ListenerHook;

public class OenOsgiLifecycleListenerRegistry
{
   public enum OenOsgiLifecycle
   {
      STARTUP,
      SHUTDOWN
   }

   private static final OenOsgiLifecycleListenerRegistry instance = new OenOsgiLifecycleListenerRegistry();

   private final List<OenOsgiLifecycleListener> listeners = new CopyOnWriteArrayList<OenOsgiLifecycleListener>();

   private final Map<OenOsgiLifecycle, Long> listenerRequiredTimeout = new ConcurrentHashMap<OenOsgiLifecycle, Long>();

   private final ReentrantLock listenerLock = new ReentrantLock();

   private final Condition listenerChangedCondition = listenerLock.newCondition();

   private OenOsgiLifecycleListenerRegistry()
   {
   }

   public static OenOsgiLifecycleListenerRegistry get()
   {
      return instance;
   }

   public void registerListener(OenOsgiLifecycleListener hook)
   {
      listenerLock.lock();
      try
      {
         listeners.add(hook);
         listenerChangedCondition.signalAll();
      }
      finally
      {
         listenerLock.unlock();
      }
   }

   public void setListenerRequired(OenOsgiLifecycle lifecyclePhase, long timeout)
   {
      listenerLock.lock();
      try
      {
         listenerRequiredTimeout.put(lifecyclePhase, timeout);
         listenerChangedCondition.signalAll();
      }
      finally
      {
         listenerLock.unlock();
      }
   }

   private boolean isListenerRequired(OenOsgiLifecycle lifecyclePhase)
   {
      Long timeout = listenerRequiredTimeout.get(lifecyclePhase);
      return timeout != null && timeout >= 0;
   }

   public void notifyBeforeStartup()
   {
      waitForRequiredListener(OenOsgiLifecycle.STARTUP);

      for (OenOsgiLifecycleListener listener : listeners)
      {
         for (ListenerHook hook : listener.getListenerHooks())
         {
            if (OenOsgiLifecycle.STARTUP.equals(hook.getLifecycle()))
            {
               hook.notify();
            }
         }
      }
   }

   public void notifyAfterStartup()
   {
      waitForRequiredListener(OenOsgiLifecycle.STARTUP);

      for (OenOsgiLifecycleListener listener : listeners)
      {
         for (ListenerHook hook : listener.getListenerHooks())
         {
            if (OenOsgiLifecycle.STARTUP.equals(hook.getLifecycle()))
            {
               hook.notifyPhase();
            }
         }
      }
   }

   public void notifyBeforeShutdown()
   {
      waitForRequiredListener(OenOsgiLifecycle.SHUTDOWN);

      for (OenOsgiLifecycleListener listener : listeners)
      {
         for (ListenerHook hook : listener.getListenerHooks())
         {
            if (OenOsgiLifecycle.SHUTDOWN.equals(hook.getLifecycle()))
            {
               hook.notifyPhase();
            }
         }
      }
   }

   private void waitForRequiredListener(final OenOsgiLifecycle lifecycle)
   {
      if (!isListenerRequired(lifecycle))
      {
         return;
      }

      listenerLock.lock();
      try
      {
         final Long timeout = listenerRequiredTimeout.get(lifecycle);
         if (timeout == null || timeout < 0)
         {
            return;
         }

         try
         {
            pause(timeout, lifecycle);
         }
         catch (InterruptedException e)
         {
            Thread.currentThread().interrupt();
            return;
         }
      }
      finally
      {
         listenerLock.unlock();
      }
   }

   public static abstract class OenOsgiLifecycleListener
   {
      public abstract ListenerHook[] getListenerHooks();

      public static abstract class ListenerHook
      {
         public abstract OenOsgiLifecycle getLifecycle();

         public void notifyPhase()
         {
         }
      }
   }

   private boolean pause(long timeout, OenOsgiLifecycle lifecycle) throws InterruptedException
   {
      long remainingTimeout = timeout;
      listenerLock.lock();
      try
      {
         while (!wakeupCondition(lifecycle))
         {
            final long elapsedTimeStart = timeout > -1 ? System.currentTimeMillis() : 0;

            try
            {
               if (timeout > -1)
               {
                  listenerChangedCondition.await(remainingTimeout, TimeUnit.MILLISECONDS);
               }
               else
               {
                  listenerChangedCondition.await();
               }
            }
            catch (InterruptedException e)
            {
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

         return wakeupCondition(lifecycle);
      }
      finally
      {
         listenerLock.unlock();
      }
   }

   private boolean wakeupCondition(OenOsgiLifecycle lifecycle)
   {
      for (OenOsgiLifecycleListener listener : listeners)
         for (ListenerHook hook : listener.getListenerHooks())
            if (lifecycle.equals(hook.getLifecycle()))
               return true;
      return !isListenerRequired(lifecycle);
   }

}
