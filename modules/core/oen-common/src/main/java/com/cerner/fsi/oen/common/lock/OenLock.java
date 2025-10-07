package com.cerner.fsi.oen.common.lock;

import java.util.concurrent.locks.ReentrantLock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.common.state.Nameable;

public class OenLock extends ReentrantLock implements Nameable
{
   private static final long serialVersionUID = 2638614463528934889L;

   // Use a special logger name for OenLock so that it isn't automatically enabled when package-level logging for
   // "com.cerner.fsi.oen" is enabled. Lock logging is too verbose and should usually be unnecessary.
   private static final Logger log = LoggerFactory.getLogger("oen.lock");

   private final Nameable nameable;

   public OenLock()
   {
      this(null);
   }

   public OenLock(Nameable nameable)
   {
      this.nameable = nameable;
   }

   @Override
   public void lock()
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenCommonI18n.get("oen.lock.entering", toString()));
      }

      super.lock();
   }

   @Override
   public void unlock()
   {
      super.unlock();

      if (log.isTraceEnabled())
      {
         log.trace(OenCommonI18n.get("oen.lock.exiting", toString()));
      }
   }

   @Override
   public String getName()
   {
      return nameable != null ? nameable.getName() : null;
   }

   @Override
   public String toString()
   {
      return "OenLock[name=" + getName() + ", ownerThread=" + getOwner() + ", holdCount=" + getHoldCount() + ", queuedThreads="
            + getQueuedThreads() + ", caller=" + getCaller() + "]";
   }

   private static StackTraceElement getCaller()
   {
      return Thread.currentThread().getStackTrace()[4];
   }
}
