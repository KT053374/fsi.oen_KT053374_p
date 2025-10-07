package com.cerner.fsi.oen.subscription;

public interface EventSubscriptionRegistryListener<S extends EventSubscriber, E extends SubscribableEvent>
{
   void onSubscribe(SubscriptionObject<S, E> subscription);
   
   void onUnsubscribe(SubscriptionObject<S, E> subscription);
}
