package com.cerner.fsi.oen.model.event;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.property.DescribedProperties.Properties;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.util.EventContextBuilder;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.stats.OenSeverityLevel;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

@Properties(describeAll = false)
public class OpenEngineException extends Exception implements OpenEngineEvent
{
   private static final long serialVersionUID = 340485708782000983L;

   private final SubscriptionKey subscriptionKey = new ExceptionSubscriptionKey(this);

   private final OenContext oenContext;

   private final List<EventCompletionListener> eventCompletionListeners = new LinkedList<EventCompletionListener>();

   private boolean completed;

   @Property
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.exception.try_count.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.exception.try_count.description")
   @PropertyRequired(true)
   private int tryCount = 1;

   @Property
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.exception.severity_level.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.exception.severity_level.description")
   @PropertyRequired(true)
   private int severityLevel = OenSeverityLevel.SEVERITY_LEVEL_NORMAL;

   public OpenEngineException(OenContext oenContext)
   {
      this.oenContext = oenContext;
   }

   public OpenEngineException(Exception parentException, OenContext oenContext)
   {
      super(parentException);
      this.oenContext = oenContext;

      if (parentException instanceof RuntimeException)
      {
         this.severityLevel = OenSeverityLevel.SEVERITY_LEVEL_FATAL;
      }
      else if (parentException instanceof OpenEngineException)
      {
         this.severityLevel = ((OpenEngineException) parentException).severityLevel;
      }
   }

   public OpenEngineException(String message, OenContext oenContext)
   {
      super(message);
      this.oenContext = oenContext;
   }

   @Override
   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (event instanceof OpenEngineException)
      {
         OpenEngineException that = (OpenEngineException) event;

         return that.severityLevel == OenSeverityLevel.SEVERITY_LEVEL_IGNORE || that.severityLevel == this.severityLevel;
      }

      return false;
   }

   @Override
   public SubscriptionKey getSubscriptionKey()
   {
      return subscriptionKey;
   }

   public int getTryCount()
   {
      return tryCount;
   }

   public void setTryCount(int tryCount)
   {
      this.tryCount = tryCount;
   }

   public int getSeverityLevel()
   {
      return severityLevel;
   }

   public void setSeverityLevel(int severityLevel)
   {
      this.severityLevel = severityLevel;
   }

   @Override
   public void complete()
   {
      // Copy the list to allow concurrent modification of list by completion listener.
      for (EventCompletionListener eventCompletionListener : new ArrayList<EventCompletionListener>(eventCompletionListeners))
      {
         eventCompletionListener.notifyEventCompletion(this);
      }

      completed = true;
   }

   @Override
   public boolean isCompleted()
   {
      return completed;
   }

   @Override
   public void addEventCompletionListener(EventCompletionListener eventCompletionListener)
   {
      eventCompletionListeners.add(eventCompletionListener);
   }

   @Override
   public void removeEventCompletionListener(EventCompletionListener eventCompletionListener)
   {
      eventCompletionListeners.remove(eventCompletionListener);
   }

   @Override
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public Set<String> getDirtyProperties(MappingRule... mappingRules)
   {
      return DirtyPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public OenContext getOenContext()
   {
      return oenContext;
   }

   @Override
   public Nameable getLevelObject()
   {
      return getOenContext();
   }

   @Override
   public String getName()
   {
      return getClass().getSimpleName();
   }

   @Override
   public String toString()
   {
      String s = getClass().getName();
      String message = getLocalizedMessage();
      return (message != null) ? (s + ": " + message) : s;
   }

   private static class ExceptionSubscriptionKey extends SubscriptionKey
   {
      ExceptionSubscriptionKey(OpenEngineException exception)
      {
         super(exception);
      }

      @Override
      protected void doUpcastEventClass(boolean upcasted)
      {
         if (upcasted)
         {
            OpenEngineException exception = (OpenEngineException) event;
            exception.setSeverityLevel(OenSeverityLevel.SEVERITY_LEVEL_NORMAL);
            exception.setTryCount(1);
         }
      }
   }
}