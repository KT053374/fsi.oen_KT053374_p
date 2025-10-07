package com.cerner.fsi.oen.subscription.jmx;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface SubscriptionMBean
{
   void createSubscription(String eventType, boolean isBroadcastEnabled) throws IOException;

   void createSubscription(String eventType, Map<String, String> eventProperties, boolean isBroadcastEnabled) throws IOException;

   void addSubscriptionFacet(Integer sequence, String stepType, Map<String, String> stepProperties, String workPool) throws IOException;

   void addSubscriptionFacet(Integer sequence, String stepName, String workPool) throws IOException;

   void removeSubscriptionFacet() throws IOException;

   void removeSubscriptionFacet(int sequence) throws IOException;

   SubscriptionBean getContextSubscription() throws IOException;

   void subscribeWithContextSubscription() throws IOException;

   void unsubscribeWithContextSubscription() throws IOException;

   void removeContextSubscription() throws IOException;

   void setContextSubscriptionEventProperty(String name, String value) throws IOException;

   List<SubscriptionBean> getSubscriptions() throws IOException;
}
