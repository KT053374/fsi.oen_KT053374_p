package com.cerner.fsi.oen.common.jmx;

import java.io.IOException;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

import javax.management.InstanceNotFoundException;
import javax.management.ListenerNotFoundException;
import javax.management.MBeanServerConnection;
import javax.management.Notification;
import javax.management.NotificationListener;
import javax.management.ObjectName;

import com.cerner.fsi.oen.common.util.ThreadPauser;

public abstract class JmxNotificationThreadPauser extends ThreadPauser
{
   private final MBeanServerConnection mbeanServerConnection;

   private final ObjectName objectName;

   private final Lock lock;

   private final Condition condition;

   private final LockThreadPauser lockThreadPauser;

   private final NotificationListener notificationListener;

   public JmxNotificationThreadPauser(MBeanServerConnection mBeanServerConnection, ObjectName objectName, Lock lock)
   {
      this.mbeanServerConnection = mBeanServerConnection;
      this.objectName = objectName;
      notificationListener = new JmxThreadPauserNotificationListener();

      this.lock = lock;
      this.condition = lock.newCondition();

      lockThreadPauser = new LockThreadPauser(lock, condition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return JmxNotificationThreadPauser.this.wakeupCondition();
         }
      };
   }

   @Override
   public boolean pause(long timeout) throws InterruptedException
   {
      if (wakeupCondition())
      {
         return true;
      }

      // Add a specific JMX notification listener for this thread-pauser. The pauser will serve as
      // the hand-back associated to the listener.
      try
      {
         mbeanServerConnection.addNotificationListener(objectName, notificationListener, null, this);
      }
      catch (InstanceNotFoundException e)
      {
         throw new RuntimeException(e);
      }
      catch (IOException e)
      {
         throw new RuntimeException(e);
      }

      // Delegate to the inner lock thread-pauser.
      boolean result;
      try
      {
         result = lockThreadPauser.pause(timeout);
      }
      finally
      {
         // Cleanup the JMX notification listener that was added for this specific pause.
         try
         {
            mbeanServerConnection.removeNotificationListener(objectName, notificationListener, null, this);
         }
         catch (InstanceNotFoundException e)
         {
            if (log.isWarnEnabled())
            {
               log.warn("", e);
            }
         }
         catch (ListenerNotFoundException e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }
         }
         catch (IOException e)
         {
            throw new RuntimeException(e);
         }
      }

      return result;
   }

   public boolean checkForWakeup(Notification notification)
   {
      return true;
   }

   public static class JmxThreadPauserNotificationListener implements NotificationListener
   {
      @Override
      public void handleNotification(Notification notification, Object handback)
      {
         JmxNotificationThreadPauser pauser = (JmxNotificationThreadPauser) handback;

         pauser.lock.lock();
         try
         {
            // Assume any jmx notification could potentially be a wake-up condition, but check.
            if (pauser.checkForWakeup(notification))
            {
               if (pauser.wakeupCondition())
               {
                  pauser.condition.signalAll();
               }
            }
         }
         finally
         {
            pauser.lock.unlock();
         }
      }
   }
}
