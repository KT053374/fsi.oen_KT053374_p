package com.cerner.fsi.oen.model.event.framework.logger;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;

public interface OenEventLogger
{
   public static final String EVENT_LOGGER_NAME = "oenEventLogger";

   public enum LogLevel
   {
      AUDIT,
      WARN,
      ERROR
   }

   void logEvent(LogLevel level, OpenEngineEvent event);

   void logEvent(OpenEngineException exception);

   void logEvent(LogLevel level, OpenEngineException exception);

}
