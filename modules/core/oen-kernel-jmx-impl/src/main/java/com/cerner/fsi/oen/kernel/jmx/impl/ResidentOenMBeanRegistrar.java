package com.cerner.fsi.oen.kernel.jmx.impl;

import javax.management.JMException;
import javax.management.MBeanServer;
import javax.management.ObjectName;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.jmx.impl.BaseOenMBeanRegistrar;
import com.cerner.fsi.oen.model.jmx.impl.OenMBeanRegistrar;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.work.WorkPool;
import com.cerner.fsi.oen.work.jmx.impl.WorkPoolMBeanFacade;

public class ResidentOenMBeanRegistrar extends BaseOenMBeanRegistrar
{
   private final OenConfig oenConfig;

   private final ClassMappings classMappings;

   private volatile String contextName;

   public ResidentOenMBeanRegistrar(MBeanServer server, OenConfig oenConfig, ClassMappings classMappings)
   {
      super(server);
      this.oenConfig = oenConfig;
      this.classMappings = classMappings;
   }

   public void registerComserverMBean(OenContext context) throws JMException
   {
      if (contextName != null && !contextName.equals(context.getName()))
      {
         throw new IllegalStateException();
      }

      contextName = context.getName();

      // Comserver already registered; just add its name.
      objectNameMap.put(new ObjectNameMapKey(OenContext.class, contextName), createObjectName(OenContext.class, contextName));
   }

   public void unregisterComserverMBean(String name) throws JMException
   {
      // Do nothing; the resident comserver mbean shouldn't unregister itself.
   }

   public void registerComChannelMBean(ComChannel comChannel) throws JMException
   {
      registerMBean(comChannel, ComChannel.class, ResidentComChannelMBeanFacade.class, new Class<?>[] { ComChannel.class,
            ComChannelConfig.class, EndpointConfig.class, StepConfig.class, ClassMappings.class, OenMBeanRegistrar.class },
            new Object[] { comChannel, oenConfig.getComChannelConfig(), oenConfig.getEndpointConfig(), oenConfig.getStepConfig(),
                  classMappings, this });
   }

   public void unregisterComChannelMBean(String name) throws JMException
   {
      unregisterMBean(ComChannel.class, name);
   }

   public void registerEndpointMBean(Endpoint endpoint) throws JMException
   {
      registerMBean(endpoint, Endpoint.class, ResidentEndpointMbeanFacade.class, new Class<?>[] { Endpoint.class,
            EndpointConfig.class, StepConfig.class, ClassMappings.class, OenMBeanRegistrar.class }, new Object[] { endpoint,
            oenConfig.getEndpointConfig(), oenConfig.getStepConfig(), classMappings, this });
   }

   public void unregisterEndpointMBean(String name) throws JMException
   {
      unregisterMBean(Endpoint.class, name);
   }

   public void registerStepMBean(Step step) throws JMException
   {
      registerMBean(step, Step.class, ResidentStepMBeanFacade.class, new Class<?>[] { Step.class, StepConfig.class,
            OenMBeanRegistrar.class }, new Object[] { step, oenConfig.getStepConfig(), this });
   }

   public void unregisterStepMBean(String name) throws JMException
   {
      unregisterMBean(Step.class, name);
   }

   public void registerWorkPoolMBean(WorkPool pool) throws JMException
   {
      registerMBean(pool, WorkPool.class, WorkPoolMBeanFacade.class, new Class<?>[] { WorkPool.class }, new Object[] { pool });
   }

   public void unregisterWorkPoolMBean(String name) throws JMException
   {
      unregisterMBean(WorkPool.class, name);
   }

   public synchronized void clear()
   {
      ObjectName comserverObjectName = null;
      ObjectNameMapKey comserverObjectNameMapKey = null;

      // Remove context name now so that the Comserver MBean isn't removed.
      if (contextName != null)
      {
         comserverObjectNameMapKey = new ObjectNameMapKey(OenContext.class, contextName);
         comserverObjectName = objectNameMap.remove(comserverObjectNameMapKey);
      }

      super.clear();

      // Add the context name back.
      if (comserverObjectName != null)
      {
         objectNameMap.put(comserverObjectNameMapKey, comserverObjectName);
      }
   }
}
