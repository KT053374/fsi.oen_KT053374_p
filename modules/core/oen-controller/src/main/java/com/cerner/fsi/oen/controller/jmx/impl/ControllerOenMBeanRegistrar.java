/**
 * Created: Nov 18, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Nov 18, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.controller.jmx.impl;

import java.net.MalformedURLException;

import javax.management.JMException;
import javax.management.MBeanServer;
import javax.management.ObjectInstance;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBeanFacade;
import com.cerner.fsi.oen.controller.proxy.ProxyComServerMBeanFacade;
import com.cerner.fsi.oen.controller.proxy.ProxyEndpointMBeanFacade;
import com.cerner.fsi.oen.controller.proxy.ProxyStepMBeanFacade;
import com.cerner.fsi.oen.controller.util.JmxResource;
import com.cerner.fsi.oen.controller.util.MBeanConnectionResource;
import com.cerner.fsi.oen.controller.util.OenControllerUtil;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.jmx.impl.BaseOenMBeanRegistrar;
import com.cerner.fsi.oen.model.jmx.impl.OenMBeanRegistrar;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.plugin.OenPluginRegistry;
import com.cerner.fsi.oen.stats.EndpointStats;
import com.cerner.fsi.oen.work.WorkPool;

/**
 * Controller uses this Registrar to register Proxy MBeas for ComServer, Endpoints and ComChannel to RMI registry. There will be
 * actual no components running in JVM but just the proxy object that can be used on behalf of actual ComServer, Endpoints and
 * ComChannel to make changes to their configuration. Controller registers the proxy object when new components are created but not
 * started or component already exists in database but are not started.
 * 
 * @author JS011247
 * @author [System Integration]
 * 
 */
public class ControllerOenMBeanRegistrar extends BaseOenMBeanRegistrar
{
   private final OenConfig oenConfig;

   private final ClassMappings classMappings;

   private final OenPluginRegistry oenPluginRegistry;

   private final OenControllerDataStorage dataStorage;

   public ControllerOenMBeanRegistrar(MBeanServer server, OenConfig oenConfig, ClassMappings classMappings, OenControllerDataStorage dataStorage,
         OenPluginRegistry oenPluginRegistry)
   {
      super(server);
      this.classMappings = classMappings;
      this.oenConfig = oenConfig;
      this.dataStorage = dataStorage;
      this.oenPluginRegistry = oenPluginRegistry;

   }

   public void registerComserverMBean(OenContext oenContext) throws JMException
   {
      MBeanConnectionResource resource = dataStorage.comServerMBeanMap.get(oenContext.getName());
      
      if (resource == null)
      {
         JmxResource jmxResource;
   		try 
   		{
   			jmxResource = dataStorage.createNewJmxResource(oenContext.getServiceUrl(), oenContext.getName());
   		} 
   		catch (MalformedURLException e) 
   		{
   			//TODO log i18n log at error level for this exception.
   			throw new RuntimeException(e);
   		}
        	
         if (jmxResource.isOnline())
         {
            ObjectInstance instance = OenControllerUtil.createObjectInstance(OenContext.class, oenContext.getName(), jmxResource);
            resource = new MBeanConnectionResource(jmxResource, instance);
         }
         else
         {
            resource = new MBeanConnectionResource(jmxResource, null);
         }
         dataStorage.comServerMBeanMap.put(oenContext.getName(), resource);
      }

      ProxyComServerMBeanFacade comserverFacade = (ProxyComServerMBeanFacade) registerMBean(oenContext, OenContext.class, ProxyComServerMBeanFacade.class,
            new Class<?>[] { MBeanConnectionResource.class, OenContext.class, OenConfig.class, ClassMappings.class, OenPluginRegistry.class,
                  OenMBeanRegistrar.class, OenControllerDataStorage.class }, new Object[] { resource, oenContext, oenConfig, classMappings, oenPluginRegistry,
                  this, dataStorage });

      dataStorage.comServerProxyMap.put(oenContext.getName(), comserverFacade);
   }

   public void unregisterComserverMBean(String name) throws JMException
   {
      unregisterMBean(OenContext.class, name);
   }

   /**
    * Method to register {@link ProxyComChannelMBeanFacade} to the JMX server. 
    * @param comChannel instance of {@link ComChannel} whose proxy needs to be registered.
    * @throws JMException if registration fails
    */
   public void registerComChannelMBean(ComChannel comChannel) throws JMException
   {
      //Get MBeanConnectionResource
      MBeanConnectionResource resource = dataStorage.comChannelMBeanMap.get(comChannel.getName());
      
      //resource might be null if this comChannel is imported instead of created. In this case we need to create new
      //MBeanConnectionResource using JMX resource of ComServer and setting instance object to null if JMX resource is not online.
      if (resource == null)
      {
         JmxResource jmxResource = dataStorage.comServerMBeanMap.get(comChannel.getOenContext().getName()).getJmxResource();
         if (jmxResource.isOnline())
         {
            ObjectInstance instance = OenControllerUtil.createObjectInstance(ComChannel.class, comChannel.getName(), jmxResource);
            resource = new MBeanConnectionResource(jmxResource, instance);
         }
         else
         {
            resource = new MBeanConnectionResource(jmxResource, null);
         }
         dataStorage.comChannelMBeanMap.put(comChannel.getName(), resource);
      }
      
      ComChannelConfig comChannelConfig = oenConfig.getComChannelConfig();
      EndpointConfig endpointConfig = oenConfig.getEndpointConfig();
      StepConfig stepConfig = oenConfig.getStepConfig();

      ProxyComChannelMBeanFacade channelFacade = (ProxyComChannelMBeanFacade) registerMBean(comChannel, ComChannel.class, ProxyComChannelMBeanFacade.class,
            new Class<?>[] { MBeanConnectionResource.class, ComChannel.class, ComChannelConfig.class, EndpointConfig.class, StepConfig.class,
                  ClassMappings.class, OenMBeanRegistrar.class, OenControllerDataStorage.class }, new Object[] { resource, comChannel, comChannelConfig,
                  endpointConfig, stepConfig, classMappings, this, dataStorage });

      dataStorage.comChannelProxyMap.put(comChannel.getName(), channelFacade);
      dataStorage.setNewComChannelInfo(comChannel);

   }

   /**
    * Method to unregister a {@link ProxyComChannelMBeanFacade} represented by name. If name is not identified, it does nothing.
    * @param name that is name of the ComChannel that needs to be unregister.
    * @throws JMException if unregister fails.
    */
   public void unregisterComChannelMBean(String name) throws JMException
   {
      unregisterMBean(ComChannel.class, name);
   }

   public void registerEndpointMBean(Endpoint endpoint) throws JMException
   {
      String endpointName = endpoint.getName();
      MBeanConnectionResource resource = dataStorage.endpointMBeanMap.get(endpointName);
      
      //resource might be null if this endpoint is imported instead of created. In this case we need to create new
      //MBeanConnectionResource using JMX resource of ComServer and setting instance object to null if JMX resource is not online.
      if (resource == null)
      {
         JmxResource jmxResource = dataStorage.comServerMBeanMap.get(endpoint.getOenContext().getName()).getJmxResource();
         
         if(jmxResource.isOnline())
         {
            ObjectInstance instance = OenControllerUtil.createObjectInstance(Endpoint.class, endpointName, jmxResource);
         resource = new MBeanConnectionResource(jmxResource, instance);
         }
         else
         {
            resource = new MBeanConnectionResource(jmxResource, null);
         }
         //Save the resource for later use.
         dataStorage.endpointMBeanMap.put(endpointName, resource);
      }
      
      EndpointStats stats = dataStorage.getEndpointStats(endpointName);

      if (stats == null)
      {
         dataStorage.setNewEndpointInfo(endpoint);
         stats = dataStorage.getEndpointStats(endpointName);
      }

      EndpointConfig endpointConfig = oenConfig.getEndpointConfig();
      StepConfig stepConfig = oenConfig.getStepConfig();

      ProxyEndpointMBeanFacade endPointFacade = (ProxyEndpointMBeanFacade) registerMBean(endpoint, Endpoint.class, ProxyEndpointMBeanFacade.class,
            new Class<?>[] { MBeanConnectionResource.class, EndpointStats.class, Endpoint.class, EndpointConfig.class, StepConfig.class, ClassMappings.class,
                  OenMBeanRegistrar.class, OenControllerDataStorage.class }, 
            new Object[] { resource, stats, endpoint, endpointConfig, stepConfig, classMappings, this, dataStorage });

      dataStorage.endpointProxyMap.put(endpointName, endPointFacade);
   }

   public void unregisterEndpointMBean(String name) throws JMException
   {
      unregisterMBean(Endpoint.class, name);
   }

   public void registerStepMBean(Step step) throws JMException
   {
      StepConfig stepConfig = oenConfig.getStepConfig();

      ProxyStepMBeanFacade stepProxy = (ProxyStepMBeanFacade)registerMBean(step, Step.class, ProxyStepMBeanFacade.class, new Class<?>[] { Step.class, StepConfig.class, OenMBeanRegistrar.class }, new Object[] {
            step, stepConfig, this });
      
      dataStorage.stepProxyMap.put(step.getName(), stepProxy);
   }

   public void unregisterStepMBean(String name) throws JMException
   {
      unregisterMBean(Step.class, name);
   }

   public void registerWorkPoolMBean(WorkPool pool) throws JMException
   {
      // Do nothing
   }

   public void unregisterWorkPoolMBean(String name) throws JMException
   {
      // Do nothing

   }

}
