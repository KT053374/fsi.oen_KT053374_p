package com.cerner.fsi.oen.common.performance;

import org.aspectj.lang.ProceedingJoinPoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseOenProfiler implements OenProfiler
{
   private static final Logger log = LoggerFactory.getLogger(OenProfiler.class);
   
   public Object profileByInterception(ProceedingJoinPoint call) throws Throwable
   {
      OenTimer timer = createTimer(call.toLongString());
      
      try
      {
         timer.start();
         
         return call.proceed();
      }
      finally
      {
         timer.stop();
         
         if (log.isTraceEnabled())
         {
            log.trace(timer.toString());
         }
      }
   }
   
   public OenTimer createTimer(String... nameParts)
   {
      StringBuilder name = new StringBuilder(30);
      
      for (int i = 0; i < nameParts.length; i++)
      {
         name.append(nameParts[i]);
         if (i < nameParts.length - 1)
            name.append("::");
      }
      
      return doCreateTimer(name.toString());
   }
   
   protected abstract OenTimer doCreateTimer(String name);
}
