package com.cerner.fsi.oen.subscription.test;

import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedProperties.Properties;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

@Properties(describeAll = false)
public class SubscribableEventTestMock implements SubscribableEvent
{
   public static final String NOT_SUBSCRIPTION_PROPERTIES = "notSubscriptionProperties";

   private SubscriptionKey subscriptionKey;

   @Property
   private String subscriptionProperties;

   private String notSubscriptionProperties = NOT_SUBSCRIPTION_PROPERTIES;

   public SubscribableEventTestMock(String subscriptionProperties)
   {
      this.subscriptionKey = new SubscriptionKey(this)
      {
         public Class<?> getEventClass()
         {
            return SubscribableEventTestMock.this.getClass();
         }
      };

      this.subscriptionProperties = subscriptionProperties;
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (event instanceof SubscribableEventTestMock)
      {
         SubscribableEventTestMock that = (SubscribableEventTestMock) event;
         return that.subscriptionProperties == null || that.subscriptionProperties.equals(this.subscriptionProperties);
      }

      return false;
   }

   public String getSubscriptionProperties()
   {
      return subscriptionProperties;
   }

   public void setSubscriptionProperties(String subscriptionProperties)
   {
      this.subscriptionProperties = subscriptionProperties;
   }

   public String getNotSubscriptionProperties()
   {
      return notSubscriptionProperties;
   }

   public void setNotSubscriptionProperties(String notSubscriptionProperties)
   {
      this.notSubscriptionProperties = notSubscriptionProperties;
   }

   public SubscriptionKey getSubscriptionKey()
   {
      return subscriptionKey;
   }

   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }
}
