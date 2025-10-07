package com.cerner.fsi.oen.subscription;

import java.util.Map;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class SubscribableEventTest
{
   private static final String TEST_SUBSCRIPTION_PROPERTIES = "testProperties";

   private static final String MORE_SUBSCRIPTION_PROPERTIES = "moreSubscriptionProperties";

   private static final String MORE_NOT_SUBSCRIPTION_PROPERTIES = "moreNotSubscriptionProperties";

   private SubscribableEvent subscribableEvent;

   @Before
   public void setUp()
   {
      subscribableEvent = new SubscribableEventTestMock(TEST_SUBSCRIPTION_PROPERTIES);
   }

   @Test
   public void testGetSubscriptionProperties()
   {
      Map<String, String> props = subscribableEvent.getSubscriptionKey().getSubscriptionProperties();

      Assert.assertTrue(props.values().contains(TEST_SUBSCRIPTION_PROPERTIES));
      Assert.assertTrue(props.values().contains(MORE_SUBSCRIPTION_PROPERTIES));

      Assert.assertFalse(props.values().contains(SubscribableEventTestMock.NOT_SUBSCRIPTION_PROPERTIES));
      Assert.assertFalse(props.values().contains(MORE_NOT_SUBSCRIPTION_PROPERTIES));
   }

   public static class SubscribableEventTestMock extends com.cerner.fsi.oen.subscription.test.SubscribableEventTestMock
   {
      public SubscribableEventTestMock(String subscriptionProperties)
      {
         super(subscriptionProperties);
      }

      @Property
      private String moreSubscriptionProperties = MORE_SUBSCRIPTION_PROPERTIES;

      private String moreNotSubscriptionProperties = MORE_NOT_SUBSCRIPTION_PROPERTIES;

      public String getMoreSubscriptionProperties()
      {
         return moreSubscriptionProperties;
      }

      public void setMoreSubscriptionProperties(String moreSubscriptionProperties)
      {
         this.moreSubscriptionProperties = moreSubscriptionProperties;
      }

      public String getMoreNotSubscriptionProperties()
      {
         return moreNotSubscriptionProperties;
      }

      public void setMoreNotSubscriptionProperties(String moreNotSubscriptionProperties)
      {
         this.moreNotSubscriptionProperties = moreNotSubscriptionProperties;
      }
   };
}
