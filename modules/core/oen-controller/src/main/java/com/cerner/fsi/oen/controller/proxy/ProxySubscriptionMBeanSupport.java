package com.cerner.fsi.oen.controller.proxy;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import com.cerner.fsi.oen.model.jmx.impl.SubscriptionMBeanSupport;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionBean;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionMBean;

public class ProxySubscriptionMBeanSupport implements SubscriptionMBean
{
   private SubscriptionMBeanSupport subscriptionMBeanSupport;

   private ProxyMBeanSupport proxyMBeanSupport;

   public ProxySubscriptionMBeanSupport(SubscriptionMBeanSupport subscriptionMBeanSupport, ProxyMBeanSupport proxyMBeanSupport)
   {
      this.subscriptionMBeanSupport = subscriptionMBeanSupport;
      this.proxyMBeanSupport = proxyMBeanSupport;
   }

   public synchronized void createSubscription(final String eventType, final boolean isBroadcastEnabled) throws IOException
   {
      proxyMBeanSupport.doRemoteMethodCall("createSubscription", new String[] { "java.lang.String", "java.util.Map", "boolean",
            "SubscriptionBeanFacet[]" }, new Object[] { eventType, isBroadcastEnabled }, new Callable<Object>()
      {
         public Object call() throws Exception
         {
            subscriptionMBeanSupport.createSubscription(eventType, isBroadcastEnabled);
            return null;
         }
      });
   }

   public synchronized void createSubscription(final String eventType, final Map<String, String> eventProperties,
         final boolean isBroadcastEnabled) throws IOException
   {
      proxyMBeanSupport.doRemoteMethodCall("createSubscription", new String[] { "java.lang.String", "java.util.Map", "boolean" },
            new Object[] { eventType, eventProperties, isBroadcastEnabled }, new Callable<Object>()
            {
               public Object call() throws Exception
               {
                  subscriptionMBeanSupport.createSubscription(eventType, eventProperties, isBroadcastEnabled);
                  return null;
               }
            });
   }

   public synchronized void addSubscriptionFacet(final Integer sequence, final String stepType,
         final Map<String, String> stepProperties, final String workPool) throws IOException
   {
      proxyMBeanSupport.doRemoteMethodCall("addSubscriptionFacet", new String[] { "java.lang.Integer", "java.lang.String",
            "java.util.Map", "java.lang.String" }, new Object[] { sequence, stepType, stepProperties, workPool },
            new Callable<Object>()
            {
               public Object call() throws Exception
               {
                  subscriptionMBeanSupport.addSubscriptionFacet(sequence, stepType, stepProperties, workPool);
                  return null;
               }
            });
   }

   public synchronized void addSubscriptionFacet(final Integer sequence, final String stepName, final String workPool)
         throws IOException
   {
      proxyMBeanSupport.doRemoteMethodCall("addSubscriptionFacet", new String[] { "java.lang.Integer", "java.lang.String",
            "java.lang.String" }, new Object[] { sequence, stepName, workPool }, new Callable<Object>()
      {
         public Object call() throws Exception
         {
            subscriptionMBeanSupport.addSubscriptionFacet(sequence, stepName, workPool);
            return null;
         }
      });
   }

   public synchronized void removeSubscriptionFacet() throws IOException
   {
      proxyMBeanSupport.doRemoteMethodCall("removeSubscriptionFacet", null, null, new Callable<Object>()
      {
         public Object call() throws Exception
         {
            subscriptionMBeanSupport.removeSubscriptionFacet();
            return null;
         }
      });
   }

   public synchronized void removeSubscriptionFacet(final int sequence) throws IOException
   {
      proxyMBeanSupport.doRemoteMethodCall("removeSubscriptionFacet", new String[] { "int" }, new Object[] { sequence },
            new Callable<Object>()
            {
               public Object call() throws Exception
               {
                  subscriptionMBeanSupport.removeSubscriptionFacet(sequence);
                  return null;
               }
            });
   }

   public synchronized SubscriptionBean getContextSubscription() throws IOException
   {
      return (SubscriptionBean) proxyMBeanSupport.doRemoteGetAttributeCall("ContextSubscription", new Callable<Object>()
      {
         public Object call() throws Exception
         {
            return subscriptionMBeanSupport.getContextSubscription();
         }
      });
   }

   public synchronized void subscribeWithContextSubscription() throws IOException
   {
      proxyMBeanSupport.doRemoteMethodCall("subscribeWithContextSubscription", null, null, new Callable<Object>()
      {
         public Object call() throws Exception
         {
            subscriptionMBeanSupport.subscribeWithContextSubscription();
            return null;
         }
      });
   }

   public synchronized void unsubscribeWithContextSubscription() throws IOException
   {
      proxyMBeanSupport.doRemoteMethodCall("unsubscribeWithContextSubscription", null, null, new Callable<Object>()
      {
         public Object call() throws Exception
         {
            subscriptionMBeanSupport.unsubscribeWithContextSubscription();
            return null;
         }
      });
   }

   public synchronized void removeContextSubscription() throws IOException
   {
      proxyMBeanSupport.doRemoteMethodCall("removeContextSubscription", null, null, new Callable<Object>()
      {
         public Object call() throws Exception
         {
            subscriptionMBeanSupport.removeContextSubscription();
            return null;
         }
      });
   }

   public synchronized void setContextSubscriptionEventProperty(final String name, final String value) throws IOException
   {
      proxyMBeanSupport.doRemoteMethodCall("setContextSubscriptionEventProperty", new String[] { "java.lang.String",
            "java.lang.String" }, new Object[] { name, value }, new Callable<Object>()
      {
         public Object call() throws Exception
         {
            subscriptionMBeanSupport.setContextSubscriptionEventProperty(name, value);
            return null;
         }
      });
   }

   @SuppressWarnings("unchecked")
   public synchronized List<SubscriptionBean> getSubscriptions() throws IOException
   {
      return (List<SubscriptionBean>) proxyMBeanSupport.doRemoteGetAttributeCall("Subscriptions", new Callable<Object>()
      {
         public Object call() throws Exception
         {
            return subscriptionMBeanSupport.getSubscriptions();
         }
      });
   }
}
