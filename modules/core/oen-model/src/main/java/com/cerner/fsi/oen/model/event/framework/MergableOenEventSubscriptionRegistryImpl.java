package com.cerner.fsi.oen.model.event.framework;

import java.util.Collection;
import java.util.LinkedList;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.subscription.EventSubscription;

public class MergableOenEventSubscriptionRegistryImpl extends OenEventSubscriptionRegistryImpl implements
      MergableOenEventSubscriptionRegistry
{
   public MergableOenEventSubscriptionRegistryImpl(Class<? extends OpenEngineEvent> eventClass, String subscriptionContextName)
   {
      super(eventClass, subscriptionContextName);
   }

   public Collection<EventSubscription<Step, OpenEngineEvent>> mergeSubscriptions(OenEventSubscriptionRegistry registry)
   {
      Collection<EventSubscription<Step, OpenEngineEvent>> subscriptions = getAllSubscriptions(true);
      Collection<EventSubscription<Step, OpenEngineEvent>> merged = new LinkedList<EventSubscription<Step, OpenEngineEvent>>(
            registry.getAllSubscriptions(false));

      for (EventSubscription<Step, OpenEngineEvent> subscription : subscriptions)
      {
         if (registry.isSubscribable(subscription))
         {
            merged.add(subscription);
         }
      }

      return merged;
   }
}
