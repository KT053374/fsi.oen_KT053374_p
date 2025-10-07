package com.cerner.fsi.oen.model.event.framework.logger;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.stats.OenSeverityLevel;

public abstract class BaseOenEventLogger implements OenEventLogger
{
   @Override
   public void logEvent(LogLevel level, OpenEngineEvent event)
   {
      if (event instanceof OpenEngineException)
      {
         logEvent(level, (OpenEngineException) event);
      }
      else
      {
         performLogEvent(level, "", event);
      }
   }

   @Override
   public void logEvent(OpenEngineException exception)
   {
      logEvent(null, exception);
   }

   @Override
   public void logEvent(LogLevel level, OpenEngineException exception)
   {
      if (level == null)
      {
         level = mapSeverityToLogLevel(exception.getSeverityLevel());
      }

      doLogError(level, exception.getLocalizedMessage(), exception);
   }

   protected void performLogEvent(LogLevel level, String message, OpenEngineEvent event)
   {
      if (level == null)
      {
         return;
      }

      doLogEvent(level, message, event);
   }

   protected abstract void doLogEvent(LogLevel level, String message, OpenEngineEvent event);

   protected void doLogError(LogLevel level, String message, OpenEngineException error)
   {
      doLogEvent(level, message, error);
   }

   private static LogLevel mapSeverityToLogLevel(int severity)
   {
      switch (severity)
      {
         case OenSeverityLevel.SEVERITY_LEVEL_NORMAL:
            return LogLevel.AUDIT;
         case OenSeverityLevel.SEVERITY_LEVEL_HIGH:
            return LogLevel.WARN;
         case OenSeverityLevel.SEVERITY_LEVEL_CRITICAL:
         case OenSeverityLevel.SEVERITY_LEVEL_FATAL:
            return LogLevel.ERROR;
         default:
            return null;
      }
   }
}
