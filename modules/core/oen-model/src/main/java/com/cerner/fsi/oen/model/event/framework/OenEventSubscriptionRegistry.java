package com.cerner.fsi.oen.model.event.framework;

import java.util.Collection;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.subscription.EventSubscription;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;
import com.cerner.fsi.oen.subscription.SubscriptionObject;

public interface OenEventSubscriptionRegistry
{
   boolean isSubscribable(SubscriptionObject<Step, OpenEngineEvent> subscription);

   boolean subscribe(SubscriptionObject<Step, OpenEngineEvent> subscription);

   boolean subscribe(EventSubscriptionFacet<Step, OpenEngineEvent> facet, boolean insert);

   boolean unsubscribe(SubscriptionObject<Step, OpenEngineEvent> subscription);

   Collection<EventSubscription<Step, OpenEngineEvent>> getAllSubscriptions(boolean includeParents);

   EventSubscription<Step, OpenEngineEvent> getSubscription(OpenEngineEvent event);

   Class<? extends OpenEngineEvent> getEventClass();

   void clear();

   void clearSubscriptions();
}
