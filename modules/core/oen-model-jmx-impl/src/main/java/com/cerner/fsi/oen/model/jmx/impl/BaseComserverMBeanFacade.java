package com.cerner.fsi.oen.model.jmx.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.management.JMException;
import javax.management.NotCompliantMBeanException;
import javax.management.ObjectName;
import javax.management.StandardMBean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.comserver.jmx.ComChannelMBean;
import com.cerner.fsi.oen.comserver.jmx.ComserverMBean;
import com.cerner.fsi.oen.comserver.jmx.EndpointMBean;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.context.BaseOenContext;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.jmx.impl.ConfigTypeCallbackHelper.ConfigTypeCallback;
import com.cerner.fsi.oen.model.plugin.util.OenPluginTypeDescriptorConverter;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.template.OenTemplate;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.model.work.OenWorkPoolDescriptor;
import com.cerner.fsi.oen.plugin.OenPluginRegistry;
import com.cerner.fsi.oen.plugin.OenPluginType;
import com.cerner.fsi.oen.stats.ConfigType;
import com.cerner.fsi.oen.stats.descriptor.TypeDescriptor;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionBean;
import com.cerner.fsi.oen.work.WorkPool;

public abstract class BaseComserverMBeanFacade extends StandardMBean implements ComserverMBean
{
   protected static final Logger log = LoggerFactory.getLogger(BaseComserverMBeanFacade.class);

   protected final OenConfig oenConfig;

   private final ClassMappings classMappings;

   private final OenPluginRegistry oenPluginRegistry;

   protected final OenMBeanRegistrar oenMBeanRegistrar;

   private final OenPluginTypeDescriptorConverter pluginTypeDescriptorConverter;

   public BaseComserverMBeanFacade(OenConfig oenConfig, ClassMappings classMappings, OenPluginRegistry oenPluginRegistry,
         OenMBeanRegistrar oenMBeanRegistrar) throws NotCompliantMBeanException
   {
      super(ComserverMBean.class);

      this.oenConfig = oenConfig;
      this.classMappings = classMappings;
      this.oenPluginRegistry = oenPluginRegistry;
      this.oenMBeanRegistrar = oenMBeanRegistrar;
      this.pluginTypeDescriptorConverter = new OenPluginTypeDescriptorConverter(oenPluginRegistry);
   }

   protected abstract OenContext getContext();

   @Override
   public synchronized void createComChannel(String name, boolean isAutoStart) throws IOException
   {
      createComChannel0(name, null, isAutoStart, null, null, null);
   }

   @Override
   public synchronized void createComChannel(String name, String channelType, boolean isAutoStart, String routerType)
         throws IOException
   {
      createComChannel0(name, channelType, isAutoStart, routerType, null, null);
   }

   @Override
   public synchronized void createComChannel(String name, String channelType, boolean isAutoStart, String routerType,
         Map<String, String> routerProperties, Map<String, String> comChannelProperties) throws IOException
   {
      createComChannel0(name, channelType, isAutoStart, routerType, routerProperties, comChannelProperties);
   }

   private void createComChannel0(String name, String channelType, boolean isAutoStart, String routerType,
         Map<String, String> routerProperties, Map<String, String> comChannelProperties) throws IOException
   {
      try
      {
         @SuppressWarnings("unchecked")
         ComChannel comChannel = oenConfig.getComChannelConfig().create(name, channelType, null, isAutoStart,
               routerType != null ? (Class<? extends Router<?>>) classMappings.get(Router.class, routerType) : null,
               routerProperties, comChannelProperties, getContext());
         oenConfig.getComChannelConfig().get(getContext()).registerNew(comChannel);
         oenMBeanRegistrar.registerComChannelMBean(comChannel);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   @Override
   public synchronized void createEndpoint(String name, String protocolType, String connectionType, boolean isSource,
         boolean isDestination) throws IOException
   {
      createEndpoint0(name, protocolType, null, connectionType, null, isSource, isDestination, null);
   }

   @Override
   public synchronized void createEndpoint(String name, String protocolType, Map<String, String> protocolProperties,
         String connectionType, Map<String, String> connectionProperties, boolean isSource, boolean isDestination,
         Map<String, String> endpointProperties) throws IOException
   {
      createEndpoint0(name, protocolType, protocolProperties, connectionType, connectionProperties, isSource, isDestination,
            endpointProperties);
   }

   @Override
   public synchronized String createEndpoint(String protocolType, Map<String, String> protocolProperties, String connectionType,
         Map<String, String> connectionProperties, boolean isSource, boolean isDestination, Map<String, String> endpointProperties)
         throws IOException
   {
      return createEndpoint0(null, protocolType, protocolProperties, connectionType, connectionProperties, isSource, isDestination,
            endpointProperties);
   }

   private String createEndpoint0(String name, String protocolType, Map<String, String> protocolProperties, String connectionType,
         Map<String, String> connectionProperties, boolean isSource, boolean isDestination, Map<String, String> endpointProperties)
         throws IOException
   {
      try
      {
         @SuppressWarnings("unchecked")
         Endpoint endpoint = oenConfig.getEndpointConfig().create(name, classMappings.get(Protocol.class, protocolType),
               protocolProperties,
               (Class<? extends ConnectionAdapter<?>>) classMappings.get(ConnectionAdapter.class, connectionType),
               connectionProperties, isSource, isDestination, endpointProperties, getContext());
         oenConfig.getEndpointConfig().get(getContext()).registerNew(endpoint);
         oenMBeanRegistrar.registerEndpointMBean(endpoint);

         return endpoint.getName();
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   @Override
   public synchronized String createStep(String stepType) throws IOException
   {
      return createStep0(stepType, null);
   }

   @Override
   public synchronized String createStep(String stepType, Map<String, String> stepProperties) throws IOException
   {
      return createStep0(stepType, stepProperties);
   }

   private String createStep0(String stepType, Map<String, String> stepProperties) throws IOException
   {
      Step step;
      try
      {
         step = oenConfig.getStepConfig().create(null, classMappings.get(Step.class, stepType), stepProperties);
         oenConfig.getStepConfig().registerNew(step);
         oenMBeanRegistrar.registerStepMBean(step);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }

      return step.getName();
   }

   @Override
   public synchronized void createWorkPool(String name, int corePoolSize, int maxPoolSize, int keepAliveSeconds, int queueCapacity)
         throws JMException, IOException
   {
      try
      {
         OenWorkPoolDescriptor descriptor = oenConfig.getWorkPoolConfig().create(name, corePoolSize, maxPoolSize, keepAliveSeconds,
               queueCapacity, getContext());
         WorkPool pool = getContext().getWorkManager().createWorkPool(descriptor);
         oenConfig.getWorkPoolConfig().get(getContext()).registerNew(descriptor);
         oenMBeanRegistrar.registerWorkPoolMBean(pool);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   @Override
   public synchronized Map<ConfigType, Collection<String>> saveConfig() throws IOException
   {
      Map<ConfigType, Collection<String>> committedNames;
      try
      {
         committedNames = oenConfig.commit(getContext().getName());
         oenConfig.save(getContext().getName());
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }

      return committedNames;
   }

   @Override
   public synchronized Map<ConfigType, Collection<String>> deleteConfig() throws IOException
   {
      Map<ConfigType, Collection<String>> deletedNames;
      try
      {
         deletedNames = oenConfig.delete(getContext().getName());
         unregisterMBeans(deletedNames);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }

      return deletedNames;
   }

   @Override
   public synchronized void takeConfigSnapshot() throws IOException
   {
      oenConfig.snapshot(getContext().getName());
   }

   @Override
   public synchronized Map<ConfigType, Collection<String>> rollbackConfig()
   {
      Map<ConfigType, Collection<String>> rollbackNames = oenConfig.rollback(getContext().getName());
      unregisterMBeans(rollbackNames);

      return rollbackNames;
   }

   @Override
   public synchronized void importConfigXML(String configXml) throws IOException
   {
      try
      {
         oenConfig.snapshot(getContext().getName());

         boolean success = false;

         try
         {
            oenConfig.importConfigXml(configXml, getContext().getName());

            success = true;
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }

            throw new IOException(e.getMessage());
         }
         finally
         {
            if (success)
            {
               Map<ConfigType, Collection<String>> commited = oenConfig.commit(getContext().getName());
               afterImportMBeans(commited);
            }
            else
            {
               oenConfig.rollback(getContext().getName());
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   @Override
   public synchronized String exportConfigXML() throws IOException
   {
      String configXml = null;
      try
      {
         IOException exception = null;
         try
         {
            configXml = oenConfig.exportConfigXml(getContext().getName());
         }
         catch (IOException ioe)
         {
            exception = ioe;
         }
         catch (Exception e)
         {
            exception = new IOException(e.getMessage());
         }

         if (exception != null)
         {
            if (log.isErrorEnabled())
            {
               log.error("", exception);
            }

            throw exception;
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new RuntimeException(e);
      }

      return configXml;
   }

   @Override
   public synchronized void applyTemplateXML(String templateInputXml) throws IOException
   {
      try
      {
         oenConfig.snapshot(getContext().getName());

         boolean success = false;

         try
         {
            oenConfig.applyTemplateXml(templateInputXml, getContext().getName());

            success = true;
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }

            throw new IOException(e.getMessage());
         }
         finally
         {
            if (success)
            {
               Map<ConfigType, Collection<String>> commited = oenConfig.commit(getContext().getName());
               afterImportMBeans(commited);
            }
            else
            {
               oenConfig.rollback(getContext().getName());
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   @Override
   public void migrateComChannelToTemplate(String comChannelName, String templateName, boolean overwrite) throws IOException
   {
      try
      {
         oenConfig.snapshot(getContext().getName());

         boolean success = false;

         try
         {
            oenConfig.migrateComChannelToTemplate(comChannelName, templateName, getContext().getName(), overwrite);

            success = true;
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }

            throw new IOException(e.getMessage());
         }
         finally
         {
            if (success)
            {
               Map<ConfigType, Collection<String>> commited = oenConfig.commit(getContext().getName());
               afterImportMBeans(commited);
            }
            else
            {
               oenConfig.rollback(getContext().getName());
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   @Override
   public synchronized void loadEndpoint(String name) throws IOException
   {
      throw new UnsupportedOperationException();
   }

   @Override
   public synchronized void loadComChannel(String name) throws IOException
   {
      throw new UnsupportedOperationException();
   }

   @Override
   public synchronized void loadStep(String name) throws IOException
   {
      throw new UnsupportedOperationException();
   }

   @Override
   public synchronized void loadWorkPool(String name) throws IOException
   {
      throw new UnsupportedOperationException();
   }

   @Override
   public String getName() throws IOException
   {
      return getContext().getName();
   }

   @Override
   public String getDescription() throws IOException
   {
      return getContext().getDescription();
   }

   @Override
   public void setDescription(String description) throws IOException
   {
      ((BaseOenContext) getContext()).setDescription(description);
   }

   @Override
   public String getNodeName() throws IOException
   {
      return getContext().getResourceGroup();
   }

   @Override
   public int getRemotePort() throws IOException
   {
      return getContext().getRemotePort();
   }

   @Override
   public ObjectName[] getComChannels()
   {
      try
      {
         if (!oenConfig.getComChannelConfig().isLoaded(getContext().getName()))
         {
            return new ObjectName[0];
         }

         Collection<ComChannel> comChannels = oenConfig.getComChannelConfig().get(getContext()).getAllRegistered();
         List<ObjectName> comChannelNames = new ArrayList<ObjectName>(comChannels.size());

         for (ComChannel c : comChannels)
         {
            comChannelNames.add(oenMBeanRegistrar.getObjectName(ComChannel.class, c.getName()));
         }

         return comChannelNames.toArray(new ObjectName[0]);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new RuntimeException(e);
      }
   }

   @Override
   public ObjectName[] getEndpoints() throws IOException
   {
      try
      {
         if (!oenConfig.getEndpointConfig().isLoaded(getContext().getName()))
         {
            return new ObjectName[0];
         }

         Collection<Endpoint> endpoints = oenConfig.getEndpointConfig().get(getContext()).getAllRegistered();
         List<ObjectName> endpointNames = new ArrayList<ObjectName>(endpoints.size());

         for (Endpoint ep : endpoints)
         {
            endpointNames.add(oenMBeanRegistrar.getObjectName(Endpoint.class, ep.getName()));
         }

         return endpointNames.toArray(new ObjectName[0]);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new RuntimeException(e);
      }
   }

   @Override
   public Map<String, List<SubscriptionBean>> getComChannelSubscriptions() throws IOException
   {
      ObjectName[] comChannelObjectNames = getComChannels();
      Map<String, List<SubscriptionBean>> subscriptions = new HashMap<String, List<SubscriptionBean>>(comChannelObjectNames.length);
      for (ObjectName on : comChannelObjectNames)
      {
         ComChannelMBean comChannelMbean = oenMBeanRegistrar.getRegisteredMBean(ComChannelMBean.class, on);
         subscriptions.put(comChannelMbean.getName(), comChannelMbean.getSubscriptions());
      }

      return subscriptions;
   }

   @Override
   public Map<String, List<SubscriptionBean>> getEndpointSubscriptions() throws IOException
   {
      ObjectName[] endpointObjectNames = getEndpoints();
      Map<String, List<SubscriptionBean>> subscriptions = new HashMap<String, List<SubscriptionBean>>(endpointObjectNames.length);
      for (ObjectName on : endpointObjectNames)
      {
         EndpointMBean endpointMbean = oenMBeanRegistrar.getRegisteredMBean(EndpointMBean.class, on);
         subscriptions.put(endpointMbean.getName(), endpointMbean.getSubscriptions());
      }

      return subscriptions;
   }

   @Override
   public TypeDescriptor[] getConnectionPlugins() throws IOException
   {
      TypeDescriptor[] connectionPlugins = getPlugins(ConnectionAdapter.class);

      if (log.isTraceEnabled())
      {
         log.trace("[connectionPlugins = " + connectionPlugins + "]");
      }

      return connectionPlugins;
   }

   @Override
   public TypeDescriptor[] getStepPlugins() throws IOException
   {
      TypeDescriptor[] stepPlugins = getPlugins(Step.class);

      if (log.isTraceEnabled())
      {
         log.trace("[stepPlugins = " + stepPlugins + "]");
      }

      return stepPlugins;
   }

   @Override
   public TypeDescriptor[] getEventPlugins() throws IOException
   {
      TypeDescriptor[] eventPlugins = getPlugins(OpenEngineEvent.class);

      if (log.isTraceEnabled())
      {
         log.trace("[eventPlugins = " + eventPlugins + "]");
      }

      return eventPlugins;
   }

   @Override
   public TypeDescriptor[] getProtocolPlugins() throws IOException
   {
      TypeDescriptor[] protocolPlugins = getPlugins(Protocol.class);

      if (log.isTraceEnabled())
      {
         log.trace("[protocolPlugins = " + protocolPlugins + "]");
      }

      return protocolPlugins;
   }

   @Override
   public TypeDescriptor[] getRouterPlugins() throws IOException
   {
      TypeDescriptor[] routerPlugins = getPlugins(Router.class);

      if (log.isTraceEnabled())
      {
         log.trace("[routerPlugins = " + routerPlugins + "]");
      }

      return routerPlugins;
   }

   @Override
   public TypeDescriptor[] getTemplatePlugins() throws IOException
   {
      TypeDescriptor[] templatePlugins = getPlugins(OenTemplate.class);

      if (log.isTraceEnabled())
      {
         log.trace("[templatePlugins = " + templatePlugins + "]");
      }

      return templatePlugins;
   }

   @SuppressWarnings({ "unchecked", "rawtypes" })
   private TypeDescriptor[] getPlugins(Class<? extends OenPluginType> pluginClass) throws IOException
   {
      try
      {
         return (TypeDescriptor[]) pluginTypeDescriptorConverter.convertDescribedTypes((Collection) oenPluginRegistry.getAll(pluginClass),
               classMappings).toArray(new TypeDescriptor[0]);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   protected void registerAllMBeans()
   {
      // Register Comserver MBean's object name for lookup.
      try
      {
         oenMBeanRegistrar.registerComserverMBean(getContext());
      }
      catch (JMException jme)
      {
         log.error("", jme);
      }

      final String contextName = getContext().getName();

      final ComChannelConfig comChannelConfig = oenConfig.getComChannelConfig();
      final EndpointConfig endpointConfig = oenConfig.getEndpointConfig();
      final StepConfig stepConfig = oenConfig.getStepConfig();
      final OenWorkManager workManager = getContext().getWorkManager();

      for (ComChannel comChannel : comChannelConfig.get(contextName).getAllRegistered())
      {
         try
         {
            oenMBeanRegistrar.registerComChannelMBean(comChannel);
         }
         catch (JMException jme)
         {
            log.error("", jme);
         }
      }

      for (Endpoint endpoint : endpointConfig.get(contextName).getAllRegistered())
      {
         try
         {
            oenMBeanRegistrar.registerEndpointMBean(endpoint);
         }
         catch (JMException jme)
         {
            log.error("", jme);
         }
      }

      for (Step step : stepConfig.getAllRegistered())
      {
         try
         {
            oenMBeanRegistrar.registerStepMBean(step);
         }
         catch (JMException jme)
         {
            log.error("", jme);
         }
      }

      for (WorkPool pool : workManager.getAllWorkPools())
      {
         try
         {
            oenMBeanRegistrar.registerWorkPoolMBean(pool);
         }
         catch (JMException jme)
         {
            log.error("", jme);
         }
      }
   }

   private void afterImportMBeans(Map<ConfigType, Collection<String>> importedNames)
   {
      final String contextName = getContext().getName();

      final ComChannelConfig comChannelConfig = oenConfig.getComChannelConfig();
      final EndpointConfig endpointConfig = oenConfig.getEndpointConfig();
      final StepConfig stepConfig = oenConfig.getStepConfig();
      final OenWorkManager workManager = getContext().getWorkManager();

      for (String name : importedNames.get(ConfigType.COMCHANNEL))
      {
         try
         {
            doAfterImportComChannelMBean(comChannelConfig.get(contextName).get(name));
         }
         catch (Exception e)
         {
            log.error("", e);
         }
      }

      for (String name : importedNames.get(ConfigType.ENDPOINT))
      {
         try
         {
            doAfterImportEndpointMBean(endpointConfig.get(contextName).get(name));
         }
         catch (Exception e)
         {
            log.error("", e);
         }
      }

      for (String name : importedNames.get(ConfigType.STEP))
      {
         try
         {
            doAfterImportStepMBean(stepConfig.get(name));
         }
         catch (Exception e)
         {
            log.error("", e);
         }
      }

      for (String name : importedNames.get(ConfigType.WORK_POOL))
      {
         try
         {
            doAfterImportWorkPoolMBean(workManager.getWorkPool(name));
         }
         catch (Exception e)
         {
            log.error("", e);
         }
      }
   }

   protected void doAfterImportComChannelMBean(ComChannel comChannel) throws Exception
   {
      oenMBeanRegistrar.registerComChannelMBean(comChannel);
   }

   protected void doAfterImportEndpointMBean(Endpoint endpoint) throws Exception
   {
      oenMBeanRegistrar.registerEndpointMBean(endpoint);
   }

   protected void doAfterImportStepMBean(Step step) throws Exception
   {
      oenMBeanRegistrar.registerStepMBean(step);
   }

   protected void doAfterImportWorkPoolMBean(WorkPool workPool) throws Exception
   {
      oenMBeanRegistrar.registerWorkPoolMBean(workPool);
   }

   protected void unregisterMBeans(Map<ConfigType, Collection<String>> unregisterNames)
   {
      ConfigTypeCallbackHelper.forAllConfigTypes(unregisterNames, new ConfigTypeCallback()
      {
         @Override
         public void call(ConfigType configType, String name)
         {
            try
            {
               unregisterMBean(configType, name);
            }
            catch (JMException jme)
            {
               log.error("", jme);
            }
         }
      });
   }

   private void unregisterMBean(ConfigType configType, String name) throws JMException
   {
      switch (configType)
      {
         case OEN_CONTEXT:
            oenMBeanRegistrar.unregisterComserverMBean(name);
            break;

         case COMCHANNEL:
            oenMBeanRegistrar.unregisterComChannelMBean(name);
            break;

         case ENDPOINT:
            oenMBeanRegistrar.unregisterEndpointMBean(name);
            break;

         case STEP:
            oenMBeanRegistrar.unregisterStepMBean(name);
            break;

         case WORK_POOL:
            oenMBeanRegistrar.unregisterWorkPoolMBean(name);
            break;
      }
   }
}
