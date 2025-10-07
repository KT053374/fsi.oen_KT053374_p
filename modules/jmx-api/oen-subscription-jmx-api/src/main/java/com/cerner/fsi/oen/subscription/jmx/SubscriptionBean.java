package com.cerner.fsi.oen.subscription.jmx;

import java.io.Serializable;
import java.util.Map;

public class SubscriptionBean implements Serializable
{
   private static final long serialVersionUID = 3274509625187521689L;

   private String eventType;
   
   private Map<String, String> eventProperties;
   
   private SubscriptionBeanFacet[] subscriptionFacets;
   
   private boolean broadcastEnabled;
   
   public SubscriptionBean()
   {
   }
   
   public SubscriptionBean(String eventType, Map<String, String> eventProperties, SubscriptionBeanFacet[] subscriptionFacets, boolean broadcastEnabled)
   {
      this.eventType = eventType;
      this.eventProperties = eventProperties;
      this.subscriptionFacets = subscriptionFacets;
      this.broadcastEnabled = broadcastEnabled;
   }

   public String getEventType()
   {
      return eventType;
   }
   
   public void setEventType(String eventType)
   {
      this.eventType = eventType;
   }
   
   public Map<String, String> getEventProperties()
   {
      return eventProperties;
   }
   
   public void setEventProperties(Map<String, String> eventProperties)
   {
      this.eventProperties = eventProperties;
   }
   
   public SubscriptionBeanFacet[] getSubscriptionFacets()
   {
      return subscriptionFacets;
   }
   
   public void setSubscriptionFacets(SubscriptionBeanFacet[] subscriptionFacets)
   {
      this.subscriptionFacets = subscriptionFacets;
   }
   
   public boolean isBroadcastEnabled()
   {
      return broadcastEnabled;
   }
   
   public void setBroadcastEnabled(boolean broadcastEnabled)
   {
      this.broadcastEnabled = broadcastEnabled;
   }
}
