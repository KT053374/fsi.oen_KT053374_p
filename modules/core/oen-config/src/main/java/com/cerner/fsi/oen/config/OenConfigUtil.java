package com.cerner.fsi.oen.config;

import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.config.workpool.WorkPoolConfig;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.work.OenWorkPoolDescriptor;
import com.cerner.fsi.oen.schema.xml.bind.config.ContextType;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;

public class OenConfigUtil
{
   private volatile OenContextConfig oenContextConfig;

   private volatile WorkPoolConfig workPoolConfig;

   private volatile StepConfig stepConfig;

   private volatile EndpointConfig endpointConfig;

   private volatile ComChannelConfig comChannelConfig;

   public OenConfigUtil(OenContextConfig oenContextConfig, WorkPoolConfig workPoolConfig, StepConfig stepConfig,
         EndpointConfig endpointConfig, ComChannelConfig comChannelConfig)
   {
      this.oenContextConfig = oenContextConfig;
      this.workPoolConfig = workPoolConfig;
      this.stepConfig = stepConfig;
      this.endpointConfig = endpointConfig;
      this.comChannelConfig = comChannelConfig;
   }

   public ContextType contextToXml(OenContext oenContext, ObjectFactory factory)
   {
      final ContextType contextType = oenContextConfig.toXmlObject(oenContext, factory);

      contextType.setWorkPools(factory.createWorkPoolListType());
      for (OenWorkPoolDescriptor workPool : workPoolConfig.get(oenContext).getAllRegistered())
      {
         contextType.getWorkPools().getWorkPool().add(workPoolConfig.toXmlObject(workPool, factory));
      }

      contextType.setSteps(factory.createStepListType());
      for (Step step : stepConfig.getAllRegistered())
      {
         contextType.getSteps().getStep().add(stepConfig.toXmlObject(step, factory));
      }

      contextType.setEndpoints(factory.createEndpointListType());
      for (Endpoint endpoint : endpointConfig.get(oenContext).getAllRegistered())
      {
         contextType.getEndpoints().getEndpoint().add(endpointConfig.toXmlObject(endpoint, factory));
      }

      contextType.setComChannels(factory.createComChannelListType());
      for (ComChannel comChannel : comChannelConfig.get(oenContext).getAllRegistered())
      {
         contextType.getComChannels().getComChannel().add(comChannelConfig.toXmlObject(comChannel, factory));
      }

      return contextType;
   }
}
