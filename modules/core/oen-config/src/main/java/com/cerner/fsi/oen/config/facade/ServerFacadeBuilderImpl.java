//package com.cerner.fsi.oen.config.facade;
//
//import com.cerner.fsi.oen.common.util.LaunchParametersUtil;
//import com.cerner.fsi.oen.config.OenConfig;
//import com.cerner.fsi.oen.config.facade.step.ServerFacadeStep;
//import com.cerner.fsi.oen.facade.OenServerFacade;
//import com.cerner.fsi.oen.facade.ServerFacadeBuilder;
//import com.cerner.fsi.oen.facade.ServerFacadeDefinition;
//import com.cerner.fsi.oen.facade.ServerFacadeDefinition.ChannelFacadeDefinition;
//import com.cerner.fsi.oen.model.comchannel.ComChannelOpenedEvent;
//import com.cerner.fsi.oen.model.context.OenContext;
//import com.cerner.fsi.oen.model.template.ComChannelTemplate;
//import com.cerner.fsi.oen.model.template.RootTemplate;
//import com.cerner.fsi.oen.model.template.StepTemplate;
//import com.cerner.fsi.oen.model.template.SubscriptionTemplate;
//import com.cerner.fsi.oen.schema.config.OenDefaultConfig;
//
//public class ServerFacadeBuilderImpl implements ServerFacadeBuilder
//{
//   protected final OenConfig oenConfig;
//
//   protected final OenDefaultConfig oenDefaultConfig;
//
//   public ServerFacadeBuilderImpl(OenConfig oenConfig, OenDefaultConfig oenDefaultConfig)
//   {
//      this.oenConfig = oenConfig;
//      this.oenDefaultConfig = oenDefaultConfig;
//   }
//
//   @Override
//   public void build(final OenServerFacade facade)
//   {
//      String contextName = constructContextName(facade.getServerDefinition());
//
//      // Create new Oen Context if doesn't yet exist.
//
//      OenContext oenContext = oenConfig.getOenContextConfig().create(contextName, null, null,
//            LaunchParametersUtil.toString(facade.getServerDefinition().getLaunchParameters()));
//
//      oenConfig.snapshot(contextName);
//
//      try
//      {
//         oenConfig.getOenContextConfig().registerNew(oenContext);
//
//         oenDefaultConfig.load(oenContext);
//
//         // Create Comchannels in Comserver if don't yet exist.
//
//         ServerFacadeStep serverFacadeStep = new ServerFacadeStep();
//         serverFacadeStep.setFacadeName(facade.getServerDefinition().getName());
//
//         for (ChannelFacadeDefinition channelDefinition : facade.getServerDefinition().getComChannelDefinitions())
//         {
//            String channelName = constructChannelName(facade.getServerDefinition(), channelDefinition);
//
//            RootTemplate templateInput = new RootTemplate();
//            templateInput.setName(channelDefinition.getTemplate());
//
//            ComChannelTemplate comChannelTemplate = new ComChannelTemplate();
//            comChannelTemplate.setAutostart(true);
//            comChannelTemplate.setName(channelName);
//            templateInput.setComChannelTemplate(comChannelTemplate);
//
//            StepTemplate stepTemplate = new StepTemplate();
//            stepTemplate.setStep(serverFacadeStep);
//
//            SubscriptionTemplate subscriptionTemplate = new SubscriptionTemplate();
//            subscriptionTemplate.setEvent(new ComChannelOpenedEvent(oenContext));
//            subscriptionTemplate.getStepTemplates().add(stepTemplate);
//
//            comChannelTemplate.getSubscriptionTemplates().add(subscriptionTemplate);
//
//            oenConfig.applyTemplate(templateInput, contextName);
//         }
//      }
//      catch (Exception e)
//      {
//         oenConfig.rollback(contextName);
//
//         throw new RuntimeException(e);
//      }
//
//      oenConfig.commit(contextName);
//      oenConfig.save(contextName);
//
//   }
//
//   private static String constructContextName(ServerFacadeDefinition serverDefinition)
//   {
//      return serverDefinition.getName() + "-" + serverDefinition.getServerInstance();
//   }
//
//   private static String constructChannelName(ServerFacadeDefinition serverDefinition, ChannelFacadeDefinition channelDefinition)
//   {
//      return channelDefinition.getName() + "-" + serverDefinition.getServerInstance();
//   }
//}
