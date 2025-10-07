/**
 * Created: Jun 3, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Jun 3, 2009	   JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.controller.proxy;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import javax.management.MBeanServerConnection;
import javax.management.NotCompliantMBeanException;
import javax.management.ObjectInstance;
import javax.management.ObjectName;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.comserver.jmx.ComChannelMBean;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.controller.jmx.impl.OenControllerDataStorage;
import com.cerner.fsi.oen.controller.util.JmxResource;
import com.cerner.fsi.oen.controller.util.MBeanConnectionResource;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.jmx.impl.BaseComChannelMBeanFacade;
import com.cerner.fsi.oen.model.jmx.impl.OenMBeanRegistrar;
import com.cerner.fsi.oen.stats.ComChannelStats.ChannelState;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionBean;

/**
 * @author JS011247
 * @author [System Integration]
 *         <p>
 *         Proxy for getting attributes and calling methods of {@link ComChannelMBean}, if MBean for
 *         comchannel is registered, else this proxy is set in off-line mode. and only certain
 *         methods can be executed. If specific operation is not executable during off-line mode, it
 *         will throw {@link UnsupportedOperationException}
 *         </P>
 */
public class ProxyComChannelMBeanFacade extends BaseComChannelMBeanFacade implements ProxyComChannelMBean
{
   private ProxyMBeanSupport proxyMBeanSupport;

   private ProxySubscriptionMBeanSupport proxySubscriptionMBeanSupport;

   private final String comChannelName;

   private final OenControllerDataStorage dataStorage;

   protected static final Logger log = LoggerFactory.getLogger(ProxyComChannelMBeanFacade.class);

   /**
    * General purpose constructor to create MBean Proxy for ComChannel.
    * 
    * @param resource
    *           - MBeanConnectionResource that contains information about
    *           {@link MBeanServerConnection} and {@link ObjectInstance} for ComChannel. If null
    *           passed proxy will be set to off-line mode.
    * @param comChannel
    *           - ComChannel
    * @param comChannelConfig
    *           - ComChannelConfig instance to retrieve information from database when necessary.
    */
   public ProxyComChannelMBeanFacade(MBeanConnectionResource resource, ComChannel comChannel, ComChannelConfig comChannelConfig,
         EndpointConfig endpointConfig, StepConfig stepConfig, ClassMappings classMappings, OenMBeanRegistrar registrar,
         OenControllerDataStorage dataStorage) throws NotCompliantMBeanException
   {
      super(comChannel, comChannelConfig, endpointConfig, stepConfig, classMappings, registrar);

      if (resource != null)
      {
         proxyMBeanSupport = new ProxyMBeanSupport(ComChannel.class, comChannel.getName(), this);
         proxySubscriptionMBeanSupport = new ProxySubscriptionMBeanSupport(subscriptionMBeanSupport, proxyMBeanSupport);
         JmxResource jmxResource = resource.getJmxResource();
         proxyMBeanSupport.setJmxResource(jmxResource);
         proxyMBeanSupport.setObjInstance(resource.getInstance());
         proxyMBeanSupport.setConnectionResource(resource);
      }
      else
      {
         throw new IllegalStateException("Cannot have null MBeanConnectionResource");
      }

      this.comChannelName = comChannel.getName();
      this.dataStorage = dataStorage;
   }

   /**
    * <P>
    * Adds source endpoint to comChannel
    * </P>
    * 
    * @param name
    *           Name of the {@link SourceEndpoint} endpoint that needs to be added to comchannel.
    * @throws IllegalStateException
    *            If this proxy is not set off-line and calling to JMX call to com channel MBean
    *            fails.
    * @see com.cerner.fsi.oen.comserver.jmx.ComChannelMBean#addSourceEndpoint(java.lang.String)
    */
   @Override
   public synchronized void addSourceEndpoint(final String name) throws IOException
   {
      trace("addSourceEndpoint(final String name)");
      proxyMBeanSupport.doRemoteMethodCall("addSourceEndpoint", new String[] { "java.lang.String" }, new Object[] { name },
            new Callable<Object>()
            {
               @Override
               public Object call() throws Exception
               {
                  ProxyComChannelMBeanFacade.super.addSourceEndpoint(name);
                  return null;
               }
            });

      // Establish relation between endpoint and comchannel in memory.
      dataStorage.addEndpointToComChannel(comChannelName, name);
   }

   /**
    * <P>
    * Removes source endpoint from comChannel
    * </P>
    * 
    * @param name
    *           Name of the {@link SourceEndpoint} endpoint that needs to be removed from
    *           comchannel.
    * @throws IllegalStateException
    *            If this proxy is not set off-line and calling to JMX call to com channel MBean
    *            fails.
    * @see com.cerner.fsi.oen.comserver.jmx.ComChannelMBean#addSourceEndpoint(java.lang.String)
    */
   @Override
   public synchronized void removeSourceEndpoint(final String name) throws IOException
   {
      trace("removeSourceEndpoint(final String name)");
      proxyMBeanSupport.doRemoteMethodCall("removeSourceEndpoint", new String[] { "java.lang.String" }, new Object[] { name },
            new Callable<Object>()
            {
               @Override
               public Object call() throws Exception
               {
                  ProxyComChannelMBeanFacade.super.removeSourceEndpoint(name);
                  return null;
               }
            });

      // Remove relation between endpoint and comchannel in memory.
      dataStorage.removeEndpointFromComChannel(comChannelName, name);
   }

   /**
    * <P>
    * Adds destination endpoints to comChannel
    * </P>
    * 
    * @param name
    *           Name of the {@link DestinationEndpoint} that needs to be added to comchannel.
    * @throws IllegalStateException
    *            If this proxy is not set off-line and calling to JMX call to com channel MBean
    *            fails.
    */
   @Override
   public synchronized void addDestinationEndpoint(final String name) throws IOException
   {
      trace("addDestinationEndpoint(final String name)");
      proxyMBeanSupport.doRemoteMethodCall("addDestinationEndpoint", new String[] { "java.lang.String" }, new Object[] { name },
            new Callable<Object>()
            {
               @Override
               public Object call() throws Exception
               {
                  ProxyComChannelMBeanFacade.super.addDestinationEndpoint(name);
                  return null;
               }
            });

      dataStorage.addEndpointToComChannel(comChannelName, name);
   }

   /**
    * <P>
    * Removes destination endpoint from comChannel
    * </P>
    * 
    * @param name
    *           Name of the {@link DestinationEndpoint} endpoint that needs to be removed from
    *           comchannel.
    * @throws IllegalStateException
    *            If this proxy is not set off-line and calling to JMX call to com channel MBean
    *            fails.
    * @see com.cerner.fsi.oen.comserver.jmx.ComChannelMBean#addSourceEndpoint(java.lang.String)
    */
   @Override
   public synchronized void removeDestinationEndpoint(final String name) throws IOException
   {
      trace("removeDestinationEndpoint(final String name)");
      proxyMBeanSupport.doRemoteMethodCall("removeDestinationEndpoint", new String[] { "java.lang.String" }, new Object[] { name },
            new Callable<Object>()
            {
               @Override
               public Object call() throws Exception
               {
                  ProxyComChannelMBeanFacade.super.removeDestinationEndpoint(name);
                  return null;
               }
            });

      // Remove relation between endpoint and comchannel in memory.
      dataStorage.removeEndpointFromComChannel(comChannelName, name);
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean#close()
    */
   @Override
   public synchronized void close() throws IOException
   {
      trace("close()");
      proxyMBeanSupport.doRemoteMethodCall("close", null, null);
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
            ProxyComChannelMBeanFacade.super.delete();
            return null;
         }
      });

      dataStorage.removeComChannel(comChannelName);

      if (isOnline())
      {
         super.delete();
      }
   }

   /**
    * @return Number of currently active messages. Returns 0 if there is no active message or if
    *         ComChannel is off-line.
    * @throws UnsupportedOperationException
    *            If comchannel is off-line this method throws UnsupportedOperationException.
    * @see com.cerner.fsi.oen.comserver.jmx.ComChannelMBean#getActiveMessagesCount()
    */
   @Override
   public synchronized int getActiveMessagesCount() throws IOException
   {
      trace("getActiveMessagesCount()");
      return (Integer) proxyMBeanSupport.doRemoteGetAttributeCall("ActiveMessagesCount", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return comChannel.getActiveMessagesCount();
         }
      });

   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean#getChannelState()
    */
   @Override
   public synchronized int getChannelState() throws IOException
   {
      trace("getChannelState()");
      return (Integer) proxyMBeanSupport.doRemoteGetAttributeCall("ChannelState", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return ChannelState.CLOSED.ordinal();
         }
      });
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean#isOpen()
    */
   @Override
   public synchronized boolean isOpen() throws IOException
   {
      trace("isOpen()");
      return (Boolean) proxyMBeanSupport.doRemoteGetAttributeCall("Open", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return false;
         }
      });
   }

   @Override
   public synchronized ObjectName[] getDestinationEndpoints() throws IOException
   {
      trace("getDestinationEndpoints()");
      return (ObjectName[]) proxyMBeanSupport.doRemoteGetAttributeCall("DestinationEndpoints", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return ProxyComChannelMBeanFacade.super.getDestinationEndpoints();
         }
      });
   }

   @Override
   public synchronized String getName()
   {
      return comChannelName;
   }

   @Override
   public synchronized ObjectName[] getSourceEndpoints() throws IOException
   {
      trace("getSourceEndpoints()");
      return (ObjectName[]) proxyMBeanSupport.doRemoteGetAttributeCall("SourceEndpoints", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return ProxyComChannelMBeanFacade.super.getSourceEndpoints();
         }
      });
   }

   @Override
   public synchronized int getSubmittedMessagesCount() throws IOException
   {
      trace("getSubmittedMessagesCount()");
      return (Integer) proxyMBeanSupport.doRemoteGetAttributeCall("SubmittedMessagesCount", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return comChannel.getSubmittedMessagesCount();
         }
      });
   }

   @Override
   public synchronized int getProcessedMessagesCount() throws IOException
   {
      trace("getProcessedMessagesCount()");
      return (Integer) proxyMBeanSupport.doRemoteGetAttributeCall("ProcessedMessagesCount", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return comChannel.getProcessedMessagesCount();
         }
      });
   }

   @Override
   public synchronized long getLastSubmittedMessageTime() throws IOException
   {
      trace("getLastSubmittedMessageTime()");
      return (Long) proxyMBeanSupport.doRemoteGetAttributeCall("LastSubmittedMessageTime", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return comChannel.getLastSubmittedMessageTime();
         }
      });
   }

   @Override
   public synchronized long getLastCompletedMessageTime() throws IOException
   {
      trace("getLastCompletedMessageTime()");
      return (Long) proxyMBeanSupport.doRemoteGetAttributeCall("LastCompletedMessageTime", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return comChannel.getLastProcessedMessageTime();
         }
      });
   }

   @Override
   public synchronized boolean isAutoStart() throws IOException
   {
      trace("isAutoStart()");
      return (Boolean) proxyMBeanSupport.doRemoteGetAttributeCall("AutoStart", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return comChannel.isAutoStart();
         }
      });
   }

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

   @Override
   public synchronized boolean isProcessingMessages() throws IOException
   {
      trace("isProcessingMessages()");
      return (Boolean) proxyMBeanSupport.doRemoteGetAttributeCall("ProcessingMessages", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return false;
         }
      });
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean#open()
    */
   @Override
   public synchronized void open() throws IOException
   {
      trace("open()");
      proxyMBeanSupport.doRemoteMethodCall("open", null, null);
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
   public synchronized String getDescription() throws IOException
   {
      trace("getDescription()");
      return (String) proxyMBeanSupport.doRemoteGetAttributeCall("Description", new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            return ProxyComChannelMBeanFacade.super.getDescription();
         }
      });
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
            ProxyComChannelMBeanFacade.super.setDescription(description);
            return null;
         }
      });
      if (isOnline())
      {
         super.setDescription(description);
      }
   }

   @Override
   public synchronized void setComChannelProperty(final String name, final String value) throws IOException
   {
      trace("setComChannelProperty(final String name, final String value)");
      proxyMBeanSupport.doRemoteMethodCall("setComChannelProperty", new String[] { "java.lang.String", "java.lang.String" },
            new Object[] { name, value }, new Callable<Object>()
            {
               @Override
               public Object call() throws Exception
               {
                  ProxyComChannelMBeanFacade.super.setComChannelProperty(name, value);
                  return null;
               }
            });
      if (isOnline())
      {
         super.setComChannelProperty(name, value);
      }
   }

   @Override
   public synchronized void setComChannelProperties(final Map<String, String> nvPairs) throws IOException
   {
      trace("setComChannelProperties(final Map<String, String> nvPairs)");
      proxyMBeanSupport.doRemoteSetAttributeCall("ComChannelProperties", nvPairs, new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            ProxyComChannelMBeanFacade.super.setComChannelProperties(nvPairs);
            return null;
         }
      });
      if (isOnline())
      {
         super.setComChannelProperties(nvPairs);
      }
   }

   @Override
   public synchronized void setRouterProperty(final String name, final String value) throws IOException
   {
      trace("setRouterProperty(final String name, final String value)");
      proxyMBeanSupport.doRemoteMethodCall("setRouterProperty", new String[] { "java.lang.String", "java.lang.String" },
            new Object[] { name, value }, new Callable<Object>()
            {
               @Override
               public Object call() throws Exception
               {
                  ProxyComChannelMBeanFacade.super.setRouterProperty(name, value);
                  return null;
               }
            });
      if (isOnline())
      {
         super.setRouterProperty(name, value);
      }
   }

   @Override
   public synchronized void setRouterProperties(final Map<String, String> nvPairs) throws IOException
   {
      trace("setRouterProperties(final Map<String, String> nvPairs)");
      proxyMBeanSupport.doRemoteSetAttributeCall("RouterProperties", nvPairs, new Callable<Object>()
      {
         @Override
         public Object call() throws Exception
         {
            ProxyComChannelMBeanFacade.super.setRouterProperties(nvPairs);
            return null;
         }
      });
      if (isOnline())
      {
         super.setRouterProperties(nvPairs);
      }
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

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean#isOnline()
    */
   @Override
   public synchronized boolean isOnline()
   {
      trace("isOnline()");
      return proxyMBeanSupport.isOnline();
   }

   @Override
   public void reRegisterForNotification()
   {
      dataStorage.reRegisterForNotification(ComChannel.class, comChannel.getName());
   }

   private void trace(String methodName)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.proxy.proxycomchannelmbeanfacade.methodcall", methodName,
               comChannel.getName()));
      }
   }

   public void setIsOnLineOverRideFlag(boolean flag)
   {
      proxyMBeanSupport.setOnlineOverride(flag);
   }
}
