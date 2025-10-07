/**
 * Created: Oct 19, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Oct 19, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.controller.proxy;

import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Callable;

import javax.management.NotCompliantMBeanException;
import javax.management.ObjectInstance;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.controller.jmx.impl.OenControllerDataStorage;
import com.cerner.fsi.oen.controller.util.JmxResource;
import com.cerner.fsi.oen.controller.util.MBeanConnectionResource;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.jmx.impl.BaseComserverMBeanFacade;
import com.cerner.fsi.oen.model.jmx.impl.ConfigTypeCallbackHelper;
import com.cerner.fsi.oen.model.jmx.impl.ConfigTypeCallbackHelper.ConfigTypeCallback;
import com.cerner.fsi.oen.model.jmx.impl.OenMBeanRegistrar;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.plugin.OenPluginRegistry;
import com.cerner.fsi.oen.stats.ConfigType;
import com.cerner.fsi.oen.stats.descriptor.TypeDescriptor;
import com.cerner.fsi.oen.work.WorkPool;

/**
 * @author JS011247
 * @author [System Integration]
 *         <p>
 *         Proxy Object for comserver. Control creates this proxy MBean and registers to its MBean
 *         server when it gets request from controller to create a communication server. Controller
 *         than grabs the MBean handle to this proxy and configure communication server by adding
 *         endpoints, channel and so on.... If controller doesn't call save on the proxy
 *         communication server, the comserver itself is saved but configuration to the comserver is
 *         not saved.
 */
public class ProxyComServerMBeanFacade extends BaseComserverMBeanFacade implements ProxyComserverMBean
{
   private final OenContext context;

   private final OenControllerDataStorage dataStorage;

   private final OenContextConfig oenContextConfig;

   private final EndpointConfig endpointConfig;

   private final StepConfig stepConfig;

   private final ComChannelConfig comChannelConfig;

   private ProxyMBeanSupport proxyMBeanSupport;

   protected static final Logger log = LoggerFactory.getLogger(ProxyComServerMBeanFacade.class);

   public ProxyComServerMBeanFacade(MBeanConnectionResource resource, OenContext oenContext, OenConfig oenConfig,
         ClassMappings classMappings, OenPluginRegistry oenPluginRegistry, OenMBeanRegistrar oenRegistrar,
         OenControllerDataStorage dataStorage) throws NotCompliantMBeanException
   {
      super(oenConfig, classMappings, oenPluginRegistry, oenRegistrar);

      if (resource != null)
      {
         JmxResource jmxResource = resource.getJmxResource();
         proxyMBeanSupport = new ProxyMBeanSupport(OenContext.class, oenContext.getName(), this);
         proxyMBeanSupport.setJmxResource(jmxResource);
         proxyMBeanSupport.setObjInstance(resource.getInstance());
         proxyMBeanSupport.setConnectionResource(resource);
      }
      else
      {
         throw new IllegalStateException("Cannot have null MBeanConnectionResource for comserver " + oenContext.getName());
      }

      context = oenContext;
      this.dataStorage = dataStorage;
      this.oenContextConfig = oenConfig.getOenContextConfig();
      this.endpointConfig = oenConfig.getEndpointConfig();
      this.stepConfig = oenConfig.getStepConfig();
      this.comChannelConfig = oenConfig.getComChannelConfig();

   }

   public synchronized void clearMemory() throws IOException
   {
      trace("clearMemory()");
      proxyMBeanSupport.doRemoteMethodCall("clearMemory", null, null);
   }

   public synchronized String getDescription() throws IOException
   {
      trace("getDescription()");
      return (String) proxyMBeanSupport.doRemoteGetAttributeCall("Description", new Callable<Object>()
      {
         public Object call() throws Exception
         {
            if (!oenContextConfig.isLoaded())
            {
               oenContextConfig.get(context.getName());
            }
            return ProxyComServerMBeanFacade.super.getDescription();
         }
      });
   }

   public synchronized String getName()
   {
      return context.getName();
   }

   public synchronized String getNodeName() throws IOException
   {
      return super.getNodeName();
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.controller.proxy.ProxyComserverMbean#loadMemory()
    */
   @Override
   public synchronized void loadMemory() throws IOException
   {
      trace("loadMemory()");
      proxyMBeanSupport.doRemoteMethodCall("loadMemory", null, null);
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.controller.proxy.ProxyComserverMbean#startServices()
    */
   @Override
   public synchronized void startServices() throws IOException
   {
      trace("startServices()");
      proxyMBeanSupport.doRemoteMethodCall("startServices", null, null);
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.controller.proxy.ProxyComserverMbean#stopServices()
    */
   @Override
   public synchronized void stopServices() throws IOException
   {
      trace("stopServices()");
      proxyMBeanSupport.doRemoteMethodCall("stopServices", null, null, ProxyMBeanSupport.NULL_CALLABLE);
   }

   public synchronized void createComChannel(String name, boolean isAutoStart) throws IOException
   {
      trace("createComChannel(String name, boolean isAutoStart)");
      comChannelConfig.load(context);
      super.createComChannel(name, isAutoStart);

      dataStorage.setOnlineOverRideFlagForProxy(ComChannel.class, name, true);
   }

   public synchronized void createComChannel(String name, String channelType, boolean isAutoStart, String router)
         throws IOException
   {
      trace("createComChannel(String name, String channelType, boolean isAutoStart, String router)");
      comChannelConfig.load(context);
      super.createComChannel(name, channelType, isAutoStart, router);

      dataStorage.setOnlineOverRideFlagForProxy(ComChannel.class, name, true);
   }

   public synchronized void createComChannel(String name, String channelType, boolean isAutoStart, String routerType,
         Map<String, String> routerProperties, Map<String, String> comChannelProperties) throws IOException
   {
      trace("createComChannel(String name, String channelType, boolean isAutoStart, String routerType, Map<String, String> routerProperties, Map<String, String> comChannelProperties)");
      comChannelConfig.load(context);
      super.createComChannel(name, channelType, isAutoStart, routerType, routerProperties, comChannelProperties);

      dataStorage.setOnlineOverRideFlagForProxy(ComChannel.class, name, true);
   }

   public synchronized String createStep(String stepType) throws IOException
   {
      trace("createStep(String stepType)");
      stepConfig.load();
      return super.createStep(stepType);
   }

   public synchronized String createStep(String name, Map<String, String> stepPropertyMap) throws IOException
   {
      trace("createStep(String name, Map<String, String> stepPropertyMap)");
      stepConfig.load();
      return super.createStep(name, stepPropertyMap);
   }

   public synchronized String exportConfigXML() throws IOException
   {
      trace("exportConfigXML(final String url)");
      return (String) proxyMBeanSupport.doRemoteMethodCall("exportConfigXML", new String[0], new Object[0], new Callable<Object>()
      {
         public Object call() throws Exception
         {
            if (!oenContextConfig.isLoaded())
            {
               oenContextConfig.get(context.getName());
            }
            return ProxyComServerMBeanFacade.super.exportConfigXML();
         }
      });
   }

   public synchronized void importConfigXML(final String url) throws IOException
   {
      trace("importConfigXML(final String url)");
      super.importConfigXML(url);
   }

   public synchronized void applyTemplateXML(String templateInputXml) throws IOException
   {
      trace("applyTemplateXML(String templateInputXml)");
      super.applyTemplateXML(templateInputXml);
   }

   protected void doAfterImportComChannelMBean(ComChannel comChannel) throws Exception
   {
      trace("doAfterImportComChannelMBean(ComChannel comChannel");
      // We need to do super now so that proxies can be created and registered.
      super.doAfterImportComChannelMBean(comChannel);

      // Need to set proxy off line until it is saved
      dataStorage.setOnlineOverRideFlagForProxy(ComChannel.class, comChannel.getName(), true);
   }

   protected void doAfterImportEndpointMBean(Endpoint endpoint) throws Exception
   {
      trace("doAfterImportEndpointMBean(Endpoint endpoint)");
      // We need to do super now so that proxies can be created and registered.
      super.doAfterImportEndpointMBean(endpoint);

      dataStorage.setOnlineOverRideFlagForProxy(Endpoint.class, endpoint.getName(), true);

      if (dataStorage.isManagedQueueConnectionAdapter(endpoint.getName()))
      {
         dataStorage.registerManagedQueueListenerProxy(endpoint.getName());
      }

   }

   protected void doAfterImportStepMBean(Step step) throws Exception
   {
      trace("doAfterImportStepMBean(Step step)");
      // Do nothing we don't care for steps
   }

   protected void doAfterImportWorkPoolMBean(WorkPool workPool) throws Exception
   {
      trace("doAfterImportWorkPoolMBean(WorkPool workPool)");
      // Do nothing we don't care for workpools
   }

   @SuppressWarnings("unchecked")
   public synchronized Map<ConfigType, Collection<String>> saveConfig() throws IOException
   {
      trace("saveConfig()");
      // Save locally to commit any newly created domain objects.
      Map<ConfigType, Collection<String>> committedNames = super.saveConfig();

      // Load the commited domain objects in the resident Comserver if it is online.
      if (isOnline())
      {
         loadMBeansInResidentComserver(committedNames);

         // Save remotely in the resident Comserver. No new domain objects should be committed by
         // the resident online Comserver, as
         // this results in potential syncing issues between it and the Controller.
         final Map<ConfigType, Collection<String>> illegalCommittedNames = (Map<ConfigType, Collection<String>>) proxyMBeanSupport.doRemoteMethodCall(
               "saveConfig", null, null, new Callable<Map<ConfigType, Collection<String>>>()
               {
                  public Map<ConfigType, Collection<String>> call() throws Exception
                  {
                     return null;
                  }
               });

         // Verify nothing was committed by the resident Comserver.
         ConfigTypeCallbackHelper.forAllConfigTypes(illegalCommittedNames, new ConfigTypeCallback()
         {
            public void call(ConfigType configType, String name)
            {
               if (log.isErrorEnabled())
               {
                  log.error("[illegalCommitedNames = " + illegalCommittedNames + "]");
               }

               // TODO work pools are != null
               // throw new IllegalStateException();
            }
         });
      }

      // Now that we have saved the configuration, and if it was imported we need to set the over
      // ride flag to false.
      for (Entry<ConfigType, Collection<String>> committedEntry : committedNames.entrySet())
      {
         Class<?> typeClass = null;
         ConfigType type = committedEntry.getKey();
         if (type == ConfigType.COMCHANNEL)
         {
            typeClass = ComChannel.class;
         }
         else if (type == ConfigType.ENDPOINT)
         {
            typeClass = Endpoint.class;
         }
         else if (type == ConfigType.OEN_CONTEXT)
         {
            typeClass = OenContext.class;
         }
         else
         {
            continue;
         }

         for (String committedEntityName : committedEntry.getValue())
         {
            dataStorage.setOnlineOverRideFlagForProxy(typeClass, committedEntityName, false);
         }
      }

      return committedNames;
   }

   public synchronized Map<ConfigType, Collection<String>> rollbackConfig()
   {
      trace("rollbackConfig()");
      // before we return we need to delete all items from
      // OenControllerDataStorage.
      Map<ConfigType, Collection<String>> rolledbackItemMap = super.rollbackConfig();

      for (Entry<ConfigType, Collection<String>> entrySet : rolledbackItemMap.entrySet())
      {
         dataStorage.removeFromStorage(entrySet.getKey(), entrySet.getValue());
      }

      return rolledbackItemMap;
   }

   public synchronized void createWorkPool(String name, int corePoolSize, int maxPoolSize, int keepAliveSeconds, int queueCapacity)
         throws IOException
   {
      trace("createWorkPool(String name, int corePoolSize, int maxPoolSize, int keepAliveSeconds, int queueCapacity)");
      proxyMBeanSupport.doRemoteMethodCall("createWorkPool", new String[] { "java.lang.String", "int", "int", "int", "int" },
            new Object[] { name, corePoolSize, maxPoolSize, keepAliveSeconds, queueCapacity });
   }

   @SuppressWarnings("unchecked")
   public synchronized Map<ConfigType, Collection<String>> deleteConfig() throws IOException
   {
      trace("deleteConfig()");
      Map<ConfigType, Collection<String>> deletedItemMap = (Map<ConfigType, Collection<String>>) proxyMBeanSupport.doRemoteMethodCall(
            "deleteConfig", null, null, new Callable<Object>()
            {
               public Object call() throws Exception
               {
                  return ProxyComServerMBeanFacade.super.deleteConfig();
               }
            });

      // Delete proxy MBeans in the Controller's MBean server if the delete was made in the online
      // resident Comserver.
      if (isOnline())
      {
         unregisterMBeans(deletedItemMap);
      }

      for (Entry<ConfigType, Collection<String>> entrySet : deletedItemMap.entrySet())
      {
         dataStorage.removeFromStorage(entrySet.getKey(), entrySet.getValue());
      }

      return deletedItemMap;
   }

   public synchronized TypeDescriptor[] getConnectionPlugins() throws IOException
   {
      trace("getConnectionPlugins()");
      return (TypeDescriptor[]) proxyMBeanSupport.doRemoteGetAttributeCall("ConnectionPlugins", new Callable<Object>()
      {
         public Object call() throws Exception
         {
            if (!oenContextConfig.isLoaded())
            {
               oenContextConfig.get(context.getName());
            }
            return ProxyComServerMBeanFacade.super.getConnectionPlugins();

         }
      });
   }

   public synchronized TypeDescriptor[] getProtocolPlugins() throws IOException
   {
      trace("getProtocolPlugins()");
      return (TypeDescriptor[]) proxyMBeanSupport.doRemoteGetAttributeCall("ProtocolPlugins", new Callable<Object>()
      {
         public Object call() throws Exception
         {
            if (!oenContextConfig.isLoaded())
            {
               oenContextConfig.get(context.getName());
            }
            return ProxyComServerMBeanFacade.super.getProtocolPlugins();

         }
      });

   }

   public synchronized TypeDescriptor[] getRouterPlugins() throws IOException
   {
      trace("getRouterPlugins()");
      return (TypeDescriptor[]) proxyMBeanSupport.doRemoteGetAttributeCall("RouterPlugins", new Callable<Object>()
      {
         public Object call() throws Exception
         {
            if (!oenContextConfig.isLoaded())
            {
               oenContextConfig.get(context.getName());
            }
            return ProxyComServerMBeanFacade.super.getRouterPlugins();

         }
      });
   }

   public synchronized TypeDescriptor[] getStepPlugins() throws IOException
   {
      trace("getStepPlugins()");
      return (TypeDescriptor[]) proxyMBeanSupport.doRemoteGetAttributeCall("StepPlugins", new Callable<Object>()
      {
         public Object call() throws Exception
         {
            if (!oenContextConfig.isLoaded())
            {
               oenContextConfig.get(context.getName());
            }
            return ProxyComServerMBeanFacade.super.getStepPlugins();
         }
      });
   }

   public synchronized void setDescription(final String description) throws IOException
   {
      trace("setDescription(String description)");
      proxyMBeanSupport.doRemoteSetAttributeCall("Description", description, new Callable<Object>()
      {
         public Object call() throws Exception
         {
            ProxyComServerMBeanFacade.super.setDescription(description);
            return null;
         }
      });
   }

   public synchronized void createEndpoint(final String name, final String protocolType, final String connectionType,
         final boolean isSource, final boolean isDestination) throws IOException
   {
      trace("createEndpoint(final String name, final String protocolType, final String connectionType, final boolean isSource, "
            + "final boolean isDestination)");
      endpointConfig.load(context.getName());
      super.createEndpoint(name, protocolType, connectionType, isSource, isDestination);

      dataStorage.setOnlineOverRideFlagForProxy(Endpoint.class, name, true);
   }

   public synchronized void createEndpoint(final String name, final String protocolType,
         final Map<String, String> protocolProperties, final String connectionType, final Map<String, String> connectionProperties,
         final boolean isSource, final boolean isDestination, final Map<String, String> endpointProperties) throws IOException
   {
      trace("createEndpoint(final String name, final Map<String, String> protocolProperties, final String protocolType, final String connectionType, "
            + "final Map<String, String> connectionProperties, final boolean isSource, final boolean isDestination, "
            + "final Map<String, String> endpointProperties)");

      endpointConfig.load(context.getName());
      super.createEndpoint(name, protocolType, protocolProperties, connectionType, connectionProperties, isSource, isDestination,
            endpointProperties);

      dataStorage.setOnlineOverRideFlagForProxy(Endpoint.class, name, true);
   }

   public synchronized String createEndpoint(final String protocolType, final Map<String, String> protocolProperties,
         final String connectionType, final Map<String, String> connectionProperties, final boolean isSource,
         final boolean isDestination, final Map<String, String> endpointProperties) throws IOException
   {
      trace("createEndpoint(final String protocolType, final Map<String, String> protocolProperties, final String connectionType, final Map<String, String> "
            + "connectionProperties, final boolean isSource, final boolean isDestination, final Map<String, String> "
            + "endpointProperties)");
      endpointConfig.load(context.getName());
      String name = super.createEndpoint(protocolType, protocolProperties, connectionType, connectionProperties, isSource,
            isDestination, endpointProperties);

      dataStorage.setOnlineOverRideFlagForProxy(Endpoint.class, name, true);

      return name;
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.controller.proxy.ProxyComserverMbean#getState()
    */
   @Override
   public synchronized int getState() throws IOException
   {
      trace("isStopped()");
      return (Integer) proxyMBeanSupport.doRemoteGetAttributeCall("State", new Callable<Object>()
      {
         public Object call() throws Exception
         {
            return ComserverState.STOPPED.ordinal();
         }
      });
   }

   public synchronized boolean isError() throws IOException
   {
      trace("isError()");
      return (Boolean) proxyMBeanSupport.doRemoteGetAttributeCall("Error", new Callable<Object>()
      {
         public Object call() throws Exception
         {
            return false;
         }
      });
   }

   public synchronized boolean isRemotingEnabled() throws IOException
   {
      trace("isRemotingEnabled()");
      return (Boolean) proxyMBeanSupport.doRemoteGetAttributeCall("RemotingEnabled", new Callable<Object>()
      {
         public Object call() throws Exception
         {
            return false;
         }
      });
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.controller.proxy.ProxyComserverMbean#isOnline()
    */
   @Override
   public synchronized boolean isOnline()
   {
      trace("isOnline()");
      return proxyMBeanSupport.isOnline();
   }

   public synchronized void setJmxResource(JmxResource jmxResource)
   {
      proxyMBeanSupport.setJmxResource(jmxResource);
   }

   public synchronized void setObjInstance(ObjectInstance objInstance)
   {
      proxyMBeanSupport.setObjInstance(objInstance);
   }

   protected synchronized OenContext getContext()
   {
      trace("getContext()");
      return context;
   }

   public void reRegisterForNotification()
   {
      dataStorage.reRegisterForNotification(OenContext.class, context.getName());
   }

   private void loadMBeansInResidentComserver(Map<ConfigType, Collection<String>> loadNames)
   {
      ConfigTypeCallbackHelper.forAllConfigTypes(loadNames, new ConfigTypeCallback()
      {
         public void call(ConfigType configType, String name)
         {
            try
            {
               loadMBeanInResidentComserver(configType, name);
            }
            catch (IOException e)
            {
               // Logged in proxy support.
            }
         }
      });
   }

   private void loadMBeanInResidentComserver(ConfigType configType, String name) throws IOException
   {
      String loadMethodName = null;
      switch (configType)
      {
         case COMCHANNEL:
            loadMethodName = "loadComChannel";
            break;

         case ENDPOINT:
            loadMethodName = "loadEndpoint";
            break;

         case STEP:
            loadMethodName = "loadStep";
            break;

         case WORK_POOL:
            loadMethodName = "loadWorkPool";
            break;
      }

      if (loadMethodName != null)
      {
         proxyMBeanSupport.doRemoteMethodCall(loadMethodName, new String[] { "java.lang.String" }, new Object[] { name },
               new Callable<Object>()
               {
                  public Object call() throws Exception
                  {
                     // No offline logic
                     return null;
                  }
               });
      }
   }

   private void trace(String methodName)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.proxy.proxycomservermbeanfacade.methodcall", methodName,
               context.getName()));
      }
   }

   public void setIsOnLineOverRideFlag(boolean flag)
   {
      proxyMBeanSupport.setOnlineOverride(flag);
   }
}
