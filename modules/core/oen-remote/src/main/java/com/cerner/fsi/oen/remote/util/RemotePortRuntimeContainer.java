package com.cerner.fsi.oen.remote.util;

import java.util.concurrent.locks.Condition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;

public class RemotePortRuntimeContainer
{
   private static final Logger log = LoggerFactory.getLogger(RemotePortRuntimeContainer.class);

   private volatile int remotePort = -1;

   private volatile String remoteHost;

   private final OenLock lock = new OenLock();

   private final Condition remoteInfoSetCondition = lock.newCondition();

   private volatile boolean destroyed;

   private static final RemotePortRuntimeContainer instance = new RemotePortRuntimeContainer();

   private RemotePortRuntimeContainer()
   {
   }

   public static RemotePortRuntimeContainer getInstance()
   {
      return instance;
   }

   public boolean setRemoteInfo(final String newRemoteHost, final int newRemotePort)
   {
      lock.lock();
      try
      {
         if (destroyed)
         {
            return false;
         }

         // Can only set once.
         if (remoteHost == null && remotePort < 0)
         {
            log.trace("Changing remote host to " + newRemoteHost + " and remote port to " + newRemotePort + ".");

            remoteHost = newRemoteHost;
            remotePort = newRemotePort;

            remoteInfoSetCondition.signalAll();

            return true;
         }
         else
         {
            return false;
         }
      }
      finally
      {
         lock.unlock();
      }
   }

   public RemoteInfo getRemoteInfo(long waitTimeout)
   {
      if (log.isTraceEnabled())
      {
         log.trace("Getting registry info; waiting up to " + waitTimeout + " milliseconds.");
      }

      lock.lock();
      try
      {
         if (!destroyed && (remoteHost == null || remotePort < 0))
         {
            try
            {
               new LockThreadPauser(lock, remoteInfoSetCondition)
               {
                  @Override
                  protected boolean wakeupCondition()
                  {
                     return destroyed || (remoteHost != null && remotePort >= 0);
                  }
               }.pause(waitTimeout);
            }
            catch (InterruptedException e)
            {
               Thread.currentThread().interrupt();
               throw new RuntimeException(e);
            }
         }

         return remoteHost != null && remotePort >= 0 ? new RemoteInfo(remoteHost, remotePort) : null;
      }
      finally
      {
         lock.unlock();
      }
   }

   public void destroy()
   {
      lock.lock();
      try
      {
         if (destroyed)
         {
            return;
         }

         remotePort = -1;
         remoteHost = null;

         destroyed = true;
         remoteInfoSetCondition.signalAll();
      }
      finally
      {
         lock.unlock();
      }
   }

   public static class RemoteInfo
   {
      public final String host;

      public final int port;

      public RemoteInfo(String host, int port)
      {
         this.host = host;
         this.port = port;
      }

      @Override
      public String toString()
      {
         return "RemoteInfo [host=" + host + ", port=" + port + "]";
      }
   }

}
