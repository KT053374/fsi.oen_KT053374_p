package com.cerner.fsi.oen.plugin.step.core.log;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.framework.logger.OenEventLogger;
import com.cerner.fsi.oen.model.event.framework.logger.OenEventLogger.LogLevel;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes(OpenEngineEvent.class)
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.logstep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.logstep.description")
public class LogStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(LogStep.class);

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.logstep.level.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.logstep.level.description")
   @PropertyRequired(false)
   private String level = "audit";

   private volatile OenEventLogger oenEventLogger;

   public LogStep()
   {
   }

   protected void handleEvent(OpenEngineException exception)
   {
      OenEventLogger oenEventLogger = getOenEventLogger(exception);
      String level = getLevel();

      LogLevel logLevel = mapLogLevel(level);

      logException(logLevel, exception);

      oenEventLogger.logEvent(logLevel, exception);
   }

   private void logException(LogLevel logLevel, OpenEngineException exception)
   {
      String subscriptionKey = exception.getSubscriptionKey().toString();

      switch (logLevel)
      {
         case ERROR:
            if (log.isErrorEnabled())
               log.error(subscriptionKey, exception);
            else
               log.trace(subscriptionKey, exception);
            break;
         case WARN:
            if (log.isWarnEnabled())
               log.warn(subscriptionKey, exception);
            else
               log.trace(subscriptionKey, exception);
            break;
         case AUDIT:
            if (log.isInfoEnabled())
               log.info(subscriptionKey, exception);
            else
               log.trace(subscriptionKey, exception);
            break;
         default:
            log.trace(subscriptionKey, exception);
            break;
      }
   }

   protected void handleEvent(OpenEngineEvent event)
   {
      OenEventLogger oenEventLogger = getOenEventLogger(event);
      String level = getLevel();

      LogLevel logLevel = mapLogLevel(level);

      logEvent(logLevel, event);

      oenEventLogger.logEvent(logLevel, event);
   }

   private void logEvent(LogLevel logLevel, OpenEngineEvent event)
   {
      switch (logLevel)
      {
         case ERROR:
            if (log.isErrorEnabled())
               log.error("", event);
            else
               log.trace("", event);
            break;
         case WARN:
            if (log.isWarnEnabled())
               log.warn("", event);
            else
               log.trace("", event);
            break;
         case AUDIT:
            if (log.isInfoEnabled())
               log.info("", event);
            else
               log.trace("", event);
            break;
         default:
            log.trace("", event);
            break;
      }
   }

   public String getLevel()
   {
      return level;
   }

   public void setLevel(String level)
   {
      this.level = level;
   }

   private static LogLevel mapLogLevel(String level)
   {
      level = level != null ? level.toLowerCase() : null;

      if ("error".equals(level))
         return LogLevel.ERROR;
      else if ("warn".equals(level))
         return LogLevel.WARN;
      else if ("audit".equals(level))
         return LogLevel.AUDIT;
      else
         return null;
   }

   private synchronized OenEventLogger getOenEventLogger(OpenEngineEvent event)
   {
      if (oenEventLogger == null)
      {
         oenEventLogger = event.getOenContext().getObject(OenEventLogger.class, OenEventLogger.EVENT_LOGGER_NAME);
      }
      return oenEventLogger;
   }
}