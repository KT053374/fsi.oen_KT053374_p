package com.cerner.fsi.oen.subscription.test;

import com.cerner.fsi.oen.subscription.SubscribableEvent;

public class SubscribableEventMultiPropTestMock extends SubscribableEventTestMock
{
   @Property
   private String subscriptionProperty2;

   public SubscribableEventMultiPropTestMock(String subscriptionProperty1, String subscriptionProperty2)
   {
      super(subscriptionProperty1);
      this.subscriptionProperty2 = subscriptionProperty2;
   }

   public String getSubscriptionProperty2()
   {
      return subscriptionProperty2;
   }

   public void setSubscriptionProperty2(String subscriptionProperty2)
   {
      this.subscriptionProperty2 = subscriptionProperty2;
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof SubscribableEventMultiPropTestMock)
         {
            SubscribableEventMultiPropTestMock that = (SubscribableEventMultiPropTestMock) event;
            return that.subscriptionProperty2 == null || that.subscriptionProperty2.equals(this.subscriptionProperty2);
         }
      }

      return false;
   }
}
