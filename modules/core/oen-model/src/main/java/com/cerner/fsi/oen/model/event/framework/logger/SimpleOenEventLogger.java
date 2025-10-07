package com.cerner.fsi.oen.model.event.framework.logger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;

public class SimpleOenEventLogger extends BaseOenEventLogger
{
   private final Logger log;

   public SimpleOenEventLogger()
   {
      this(OenEventLogger.class);
   }

   public SimpleOenEventLogger(Class<?> loggerClass)
   {
      this(LoggerFactory.getLogger(loggerClass));
   }

   public SimpleOenEventLogger(String loggerName)
   {
      this(LoggerFactory.getLogger(loggerName));
   }

   public SimpleOenEventLogger(Logger log)
   {
      this.log = log;
   }

   @Override
   protected void doLogEvent(LogLevel level, String message, OpenEngineEvent event)
   {
      switch (level)
      {
         case AUDIT:
            if (log.isInfoEnabled())
            {
               log.info(message);
            }
            break;

         case WARN:
            if (log.isWarnEnabled())
            {
               log.warn(message);
            }
            break;

         case ERROR:
            if (log.isErrorEnabled())
            {
               log.error(message);
            }
            break;
      }
   }

   @Override
   protected void doLogError(LogLevel level, String message, OpenEngineException error)
   {
      switch (level)
      {
         case AUDIT:
            if (log.isInfoEnabled())
            {
               log.info(message, error);
            }
            break;

         case WARN:
            if (log.isWarnEnabled())
            {
               log.warn(message, error);
            }
            break;

         case ERROR:
            if (log.isErrorEnabled())
            {
               log.error(message, error);
            }
            break;
      }
   }

}
