package com.cerner.fsi.oen.subscription.test;

import com.cerner.fsi.oen.subscription.EventSubscriber;
import com.cerner.fsi.oen.subscription.SubscribableEvent.SubscriptionKey;

public class EventSubscriberTestMock implements EventSubscriber
{
   private int subscriptionCount;
   
   private String name;
   
   public EventSubscriberTestMock(String name)
   {
      this.name = name;
   }
   
   public Class<?>[] getHandledEventTypes()
   {
      return new Class<?>[] { SubscribableEventTestMock.class };
   }
   
   public void registerSubscription(SubscriptionKey subscriptionKey)
   {
      subscriptionCount++;
   }

   public int subscriptionCount()
   {
      return subscriptionCount;
   }

   public void unregisterSubscription(SubscriptionKey subscriptionKey)
   {
      subscriptionCount--;      
   }

   public String getName()
   {
      return name;
   }
   
   @Override
   public String toString()
   {
      return "TestSubscriber [" + getName() + "]";
   }  
}
