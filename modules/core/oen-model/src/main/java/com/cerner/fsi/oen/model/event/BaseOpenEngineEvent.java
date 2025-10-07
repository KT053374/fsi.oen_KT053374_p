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
import com.cerner.fsi.oen.subscription.SubscribableEvent;

@Properties(describeAll = false)
public abstract class BaseOpenEngineEvent implements OpenEngineEvent
{
   private final SubscriptionKey subscriptionKey = new SubscriptionKey(this);

   private final OenContext oenContext;

   private final List<EventCompletionListener> eventCompletionListeners = new LinkedList<EventCompletionListener>();

   private boolean completed;

   public BaseOpenEngineEvent(OenContext oenContext)
   {
      this.oenContext = oenContext;
   }

   @Override
   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      return true;
   }

   @Override
   public SubscriptionKey getSubscriptionKey()
   {
      return subscriptionKey;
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
      return getClass().getName() + " " + EventContextBuilder.buildContext(this);
   }
}
