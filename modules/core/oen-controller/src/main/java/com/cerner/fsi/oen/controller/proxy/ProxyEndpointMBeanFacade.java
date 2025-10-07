/**
 * Created: Jun 1, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Jun 1, 2009	   JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.controller.proxy;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import javax.management.NotCompliantMBeanException;
import javax.management.ObjectInstance;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.controller.jmx.impl.OenControllerDataStorage;
import com.cerner.fsi.oen.controller.util.JmxResource;
import com.cerner.fsi.oen.controller.util.MBeanConnectionResource;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.jmx.impl.BaseEndpointMBeanFacade;
import com.cerner.fsi.oen.model.jmx.impl.OenMBeanRegistrar;
import com.cerner.fsi.oen.stats.EndpointStats;
import com.cerner.fsi.oen.stats.EndpointStats.ConnectionState;
import com.cerner.fsi.oen.stats.descriptor.TypeDescriptor;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionBean;

public class ProxyEndpointMBeanFacade extends BaseEndpointMBeanFacade implements ProxyMbean
{
   private ProxyMBeanSupport proxyMBeanSupport;

   private ProxySubscriptionMBeanSupport proxySubscriptionMBeanSupport;

   private final Endpoint endpoint;

   private volatile EndpointStats stats;

   private final OenControllerDataStorage dataStorage;

   /**
    * @param resource
    * @param stats
    * @param endpoint
    * @param stepConfig
    * @param classMappings
    * @throws NotCompliantMBeanException
    */
   public ProxyEndpointMBeanFacade(MBeanConnectionResource resource, EndpointStats stats, Endpoint endpoint,
         EndpointConfig endpointConfig, StepConfig stepConfig, ClassMappings classMappings, OenMBeanRegistrar registrar,
         OenControllerDataStorage dataStorage) throws NotCompliantMBeanException
   {
      super(endpoint, endpointConfig, stepConfig, classMappings, registrar);

      // If the comserver, this endpoint belongs to is off-line resource might be null.
      if (resource != null)
      {
         JmxResource jmxResource = resource.getJmxResource();
         proxyMBeanSupport = new ProxyMBeanSupport(Endpoint.class, endpoint.getName(), this);
         proxySubscriptionMBeanSupport = new ProxySubscriptionMBeanSupport(subscriptionMBeanSupport, proxyMBeanSupport);
         proxyMBeanSupport.setJmxResource(jmxResource);
         proxyMBeanSupport.setObjInstance(resource.getInstance());
         proxyMBeanSupport.setConnectionResource(resource);
      }
      else
      {
         throw new IllegalStateException("Cannot have null MBeanConnectionResource for endpoint " + endpoint.getName());
      }

      this.stats = stats;
      this.endpoint = endpoint;
      this.dataStorage = dataStorage;
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.core.jmx.EndpointMBean#activate()
    */
   @Override
   public synchronized void activate() throws IOException
   {
      trace("activate()");
      proxyMBeanSupport.doRemoteMethodCall("activate", null, null);
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.core.jmx.EndpointMBean#deactivate()
    */
   @Override
   public synchronized void deactivate() throws IOException
   {
      trace("deactivate()");
      proxyMBeanSupport.doRemoteMethodCall("deactivate", null, null, ProxyMBeanSupport.NULL_CALLABLE);
   }

   @Override
   public synchronized void delete() throws IOException
   {
      trace("delete()");

      proxyMBeanSupport.doRemoteMethodCall("delete", null, null, new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            ProxyEndpointMBeanFacade.super.delete();
            return null;
         }
      });

      dataStorage.removeEndpoint(endpoint.getName());

      if (isOnline())
      {
         super.delete();
      }
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.core.jmx.EndpointMBean#getConnectionState()
    */
   @Override
   public synchronized int getConnectionState() throws IOException
   {
      trace("getConnectionState()");
      return (Integer) proxyMBeanSupport.doRemoteGetAttributeCall("ConnectionState", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return ConnectionState.DISCONNECTED.ordinal();
         }
      });
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.core.jmx.EndpointMBean#isActive()
    */
   @Override
   public synchronized boolean isActive() throws IOException
   {
      trace("isActive()");
      return (Boolean) proxyMBeanSupport.doRemoteGetAttributeCall("Active", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return false;
         }
      });
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.core.jmx.EndpointMBean#isError()
    */
   @Override
   public synchronized boolean isError() throws IOException
   {
      trace("isError()");
      return (Boolean) proxyMBeanSupport.doRemoteGetAttributeCall("Error", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return false;
         }
      });
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.core.jmx.EndpointMBean#setConnectionProperty(java.lang.String,
    * java.lang.String)
    */
   @Override
   public synchronized void setConnectionProperty(final String name, final String value) throws IOException
   {
      trace("setConnectionProperty(final String name, final String value)");
      proxyMBeanSupport.doRemoteMethodCall("setConnectionProperty", new String[] { "java.lang.String", "java.lang.String" },
            new Object[] { name, value }, new Callable<Object>()
            {
               @Override
               public Object call() throws Exception
               {
                  ProxyEndpointMBeanFacade.super.setConnectionProperty(name, value);
                  return null;
               }
            });
      if (isOnline())
      {
         super.setConnectionProperty(name, value);
      }
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.core.jmx.EndpointMBean#setProtocolProperty(java.lang.String,
    * java.lang.String)
    */
   @Override
   public synchronized void setProtocolProperty(final String name, final String value) throws IOException
   {
      trace("setProtocolProperty(final String name, final String value)");
      proxyMBeanSupport.doRemoteMethodCall("setProtocolProperty", new String[] { "java.lang.String", "java.lang.String" },
            new Object[] { name, value }, new Callable<Object>()
            {
               @Override
               public Object call() throws Exception
               {
                  ProxyEndpointMBeanFacade.super.setProtocolProperty(name, value);
                  return null;
               }
            });
      if (isOnline())
      {
         super.setProtocolProperty(name, value);
      }
   }

   @Override
   public synchronized long getLastReceivedTimestamp() throws IOException
   {
      trace("getLastReceivedTimestamp()");
      return (Long) proxyMBeanSupport.doRemoteGetAttributeCall("LastReceivedTimestamp", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return Long.valueOf(Endpoint.INT_VALUE_NOT_SET);
         }
      });
   }

   @Override
   public synchronized long getLastSentTimestamp() throws IOException
   {
      trace("getLastSentTimestamp()");
      return (Long) proxyMBeanSupport.doRemoteGetAttributeCall("LastSentTimestamp", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return Long.valueOf(Endpoint.INT_VALUE_NOT_SET);
         }
      });
   }

   @Override
   public synchronized int getPendingMessagesCount() throws IOException
   {
      trace("getPendingMessagesCount()");
      return (Integer) proxyMBeanSupport.doRemoteGetAttributeCall("PendingMessagesCount", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            try
            {
               synchronized (stats)
               {
                  if (log.isTraceEnabled())
                  {
                     log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.proxy.endpointMBeanProxy.lock_in",
                           stats.getName()));
                  }
                  return stats.getPendingMessagesCount();
               }
            }
            finally
            {
               if (log.isTraceEnabled())
               {
                  log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.proxy.endpointMBeanProxy.lock_out",
                        stats.getName()));
               }
            }
         }
      });
   }

   @Override
   public synchronized String getDescription() throws IOException
   {
      trace("getDescription()");
      return (String) proxyMBeanSupport.doRemoteGetAttributeCall("Description", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return ProxyEndpointMBeanFacade.super.getDescription();
         }
      });
   }

   @Override
   public synchronized TypeDescriptor getConnectionDescriptor() throws IOException
   {
      trace("getConnectionDescriptor()");
      return (TypeDescriptor) proxyMBeanSupport.doRemoteGetAttributeCall("ConnectionDescriptor", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return ProxyEndpointMBeanFacade.super.getConnectionDescriptor();
         }
      });
   }

   @Override
   public synchronized TypeDescriptor getProtocolDescriptor() throws IOException
   {
      trace("getProtocolDescriptor()");
      return (TypeDescriptor) proxyMBeanSupport.doRemoteGetAttributeCall("ProtocolDescriptor", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return ProxyEndpointMBeanFacade.super.getProtocolDescriptor();
         }
      });
   }

   @Override
   public synchronized void setConnectionProperties(final Map<String, String> nvPairs) throws IOException
   {
      trace("setConnectionProperties(final Map<String, String> nvPairs)");
      proxyMBeanSupport.doRemoteSetAttributeCall("ConnectionProperties", nvPairs, new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            ProxyEndpointMBeanFacade.super.setConnectionProperties(nvPairs);
            return null;
         }
      });
      if (isOnline())
      {
         super.setConnectionProperties(nvPairs);
      }
   }

   @Override
   public synchronized void setEndpointProperties(final Map<String, String> nvPairs) throws IOException
   {
      trace("setEndpointProperties(final Map<String, String> nvPairs)");
      proxyMBeanSupport.doRemoteSetAttributeCall("EndpointProperties", nvPairs, new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            ProxyEndpointMBeanFacade.super.setEndpointProperties(nvPairs);
            return null;
         }
      });
      if (isOnline())
      {
         super.setEndpointProperties(nvPairs);
      }
   }

   @Override
   public synchronized void setEndpointProperty(final String name, final String value) throws IOException
   {
      trace("setEndpointProperty(final String name, final String value)");
      proxyMBeanSupport.doRemoteMethodCall("setEndpointProperty", new String[] { "java.lang.String", "java.lang.String" },
            new Object[] { name, value }, new Callable<Object>()
            {
               @Override
               public Object call() throws Exception
               {
                  ProxyEndpointMBeanFacade.super.setEndpointProperty(name, value);
                  return null;
               }
            });
      if (isOnline())
      {
         super.setEndpointProperty(name, value);
      }
   }

   @Override
   public synchronized void setProtocolProperties(final Map<String, String> nvPairs) throws IOException
   {
      trace("setProtocolProperties(final Map<String, String> nvPairs)");
      proxyMBeanSupport.doRemoteSetAttributeCall("ProtocolProperties", nvPairs, new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            ProxyEndpointMBeanFacade.super.setProtocolProperties(nvPairs);
            return null;
         }
      });
      if (isOnline())
      {
         super.setProtocolProperties(nvPairs);
      }
   }

   @Override
   public synchronized void setDescription(final String description) throws IOException
   {
      trace("setDescription(final String description)");
      proxyMBeanSupport.doRemoteSetAttributeCall("Description", description, new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            ProxyEndpointMBeanFacade.super.setDescription(description);
            return null;
         }
      });
      if (isOnline())
      {
         super.setDescription(description);
      }
   }

   @Override
   public synchronized void createSubscription(String eventType, boolean isBroadcastEnabled) throws IOException
   {
      trace("createSubscription(String eventType, boolean isBroadcastEnabled)");
      proxySubscriptionMBeanSupport.createSubscription(eventType, isBroadcastEnabled);
   }

   @Override
   public synchronized void createSubscription(String eventType, Map<String, String> eventProperties, boolean isBroadcastEnabled)
         throws IOException
   {
      trace("createSubscription(String eventType, Map<String, String> eventProperties, boolean isBroadcastEnabled)");
      proxySubscriptionMBeanSupport.createSubscription(eventType, eventProperties, isBroadcastEnabled);
   }

   @Override
   public synchronized void addSubscriptionFacet(Integer sequence, String stepType, Map<String, String> stepProperties,
         String workPool) throws IOException
   {
      trace("addSubscriptionFacet(Integer sequence, String stepType, Map<String, String> stepProperties, String workPool)");
      proxySubscriptionMBeanSupport.addSubscriptionFacet(sequence, stepType, stepProperties, workPool);
   }

   @Override
   public synchronized void addSubscriptionFacet(Integer sequence, String stepName, String workPool) throws IOException
   {
      trace("addSubscriptionFacet(Integer sequence, String stepName, String workPool)");
      proxySubscriptionMBeanSupport.addSubscriptionFacet(sequence, stepName, workPool);
   }

   @Override
   public synchronized void removeSubscriptionFacet() throws IOException
   {
      trace("removeSubscriptionFacet()");
      proxySubscriptionMBeanSupport.removeSubscriptionFacet();
   }

   @Override
   public synchronized void removeSubscriptionFacet(int sequence) throws IOException
   {
      trace("removeSubscriptionFacet(int sequence)");
      proxySubscriptionMBeanSupport.removeSubscriptionFacet(sequence);
   }

   @Override
   public synchronized SubscriptionBean getContextSubscription() throws IOException
   {
      trace("getContextSubscription()");
      return proxySubscriptionMBeanSupport.getContextSubscription();
   }

   @Override
   public synchronized void subscribeWithContextSubscription() throws IOException
   {
      trace("subscribeWithContextSubscription()");
      proxySubscriptionMBeanSupport.subscribeWithContextSubscription();
   }

   @Override
   public synchronized void unsubscribeWithContextSubscription() throws IOException
   {
      trace("unsubscribeWithContextSubscription()");
      proxySubscriptionMBeanSupport.unsubscribeWithContextSubscription();
   }

   @Override
   public synchronized void removeContextSubscription() throws IOException
   {
      trace("removeContextSubscription()");
      proxySubscriptionMBeanSupport.removeContextSubscription();
   }

   @Override
   public synchronized void setContextSubscriptionEventProperty(String name, String value) throws IOException
   {
      trace("setContextSubscriptionEventProperty(String name, String value)");
      proxySubscriptionMBeanSupport.setContextSubscriptionEventProperty(name, value);
   }

   @Override
   public synchronized List<SubscriptionBean> getSubscriptions() throws IOException
   {
      trace("getSubscriptions()");
      return proxySubscriptionMBeanSupport.getSubscriptions();
   }

   @Override
   public synchronized boolean isOnline()
   {
      trace("isOnline");
      return proxyMBeanSupport.isOnline();
   }

   public synchronized void setJmxResource(JmxResource jmxResource)
   {
      trace("setJmxResource(JmxResource jmxResource)");
      proxyMBeanSupport.setJmxResource(jmxResource);
   }

   public synchronized void setObjInstance(ObjectInstance objInstance)
   {
      trace("setObjInstance(ObjectInstance objInstance)");
      proxyMBeanSupport.setObjInstance(objInstance);
   }

   @Override
   public void reRegisterForNotification()
   {
      dataStorage.reRegisterForNotification(Endpoint.class, endpoint.getName());
   }

   private void trace(String methodName)
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenControllerI18n.get("com.cerner.fsi.oen.controller.proxy.proxyendpointmbeanfacade.methodcall", methodName,
               endpoint.getName()));
      }
   }

   public void setIsOnLineOverRideFlag(boolean flag)
   {
      proxyMBeanSupport.setOnlineOverride(flag);
   }
}
