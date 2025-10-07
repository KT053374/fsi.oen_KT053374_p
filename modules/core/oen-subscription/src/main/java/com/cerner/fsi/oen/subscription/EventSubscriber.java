package com.cerner.fsi.oen.subscription;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.subscription.SubscribableEvent.SubscriptionKey;

public interface EventSubscriber extends Nameable
{
   Class<?>[] getHandledEventTypes();
   
   void registerSubscription(SubscriptionKey subscriptionKey);
   
   void unregisterSubscription(SubscriptionKey subscriptionKey);
   
   int subscriptionCount();
}
