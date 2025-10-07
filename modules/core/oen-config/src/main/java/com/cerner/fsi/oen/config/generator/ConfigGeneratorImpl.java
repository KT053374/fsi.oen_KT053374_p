package com.cerner.fsi.oen.config.generator;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.JAXBException;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.SAXException;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.common.util.LaunchParametersUtil;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.defaults.OenDefaultLaunchParametersImpl;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.config.util.SubscriptionBuilder;
import com.cerner.fsi.oen.config.workpool.WorkPoolConfig;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelImpl;
import com.cerner.fsi.oen.model.comchannel.ComChannelPropertiesImpl;
import com.cerner.fsi.oen.model.comchannel.ComChannelTypeAwareConnectionProperties;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointProperties;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.template.ComChannelTemplate;
import com.cerner.fsi.oen.model.template.EndpointTemplate;
import com.cerner.fsi.oen.model.template.OenTemplate;
import com.cerner.fsi.oen.model.template.RootTemplate;
import com.cerner.fsi.oen.model.template.StepTemplate;
import com.cerner.fsi.oen.model.template.SubscriptionTemplate;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.model.work.OenWorkPoolDescriptor;
import com.cerner.fsi.oen.schema.template.xml.TemplateInputBuilder;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.config.ComChannelType;
import com.cerner.fsi.oen.schema.xml.bind.config.ContextType;
import com.cerner.fsi.oen.schema.xml.bind.config.EndpointRefListType.EndpointRef;
import com.cerner.fsi.oen.schema.xml.bind.config.EndpointType;
import com.cerner.fsi.oen.schema.xml.bind.config.StepType;
import com.cerner.fsi.oen.schema.xml.bind.config.WorkPoolType;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateInputType;
import com.cerner.fsi.oen.subscription.EventSubscription;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class ConfigGeneratorImpl implements ConfigGenerator
{
   private static final Logger log = LoggerFactory.getLogger(ConfigGenerator.class);

   private volatile OenContextConfig oenContextConfig;

   private volatile WorkPoolConfig workPoolConfig;

   private volatile StepConfig stepConfig;

   private volatile EndpointConfig endpointConfig;

   private volatile ComChannelConfig comChannelConfig;

   private volatile SubscriptionBuilder subscriptionBuilder;

   private final TemplateInputBuilder templateInputBuilder;

   private final ClassMappings classMappings;

   private volatile boolean validate = true;

   public ConfigGeneratorImpl(ClassMappings classMappings)
   {
      this.classMappings = classMappings;
      templateInputBuilder = new TemplateInputBuilder(classMappings);
   }

   /**
    * @see com.cerner.fsi.oen.config.generator.ConfigGenerator#createRootTemplate(com.cerner.fsi.oen.schema.xml.bind.template.TemplateInputType,
    *      com.cerner.fsi.oen.model.context.OenContext)
    */
   @Override
   public RootTemplate createRootTemplate(TemplateInputType templateInput, OenContext oenContext) throws TemplateException
   {
      String templateDefinitionName = templateInput.getTemplate();

      Class<? extends OenTemplate> templateClass = classMappings.get(OenTemplate.class, templateDefinitionName);
      if (templateClass == null)
      {
         throw new NoTemplateFoundException(templateDefinitionName);
      }

      OenTemplate templateDefinition;
      try
      {
         templateDefinition = templateClass.newInstance();
      }
      catch (Exception e)
      {
         throw new IllegalStateException(e);
      }

      RootTemplate rootTemplate = templateInputBuilder.createRootTemplate(templateInput);

      return templateDefinition.mergeTemplate(rootTemplate);
   }

   /**
    * @see com.cerner.fsi.oen.config.generator.ConfigGenerator#generateConfigFromTemplate(java.net.URL,
    *      java.lang.String)
    */
   @Override
   public void generateConfigFromTemplate(URL templateInputUrl, String contextName) throws IOException, JAXBException,
         SAXException, TemplateException
   {
      OenContext oenContext = oenContextConfig.get(contextName);
      if (oenContext == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.context.err.not_found", contextName));
      }

      TemplateInputType templateInput = XmlSchemaUtils.loadTemplateInputXml(templateInputUrl, validate);

      generateConfigFromTemplate(templateInput, oenContext);
   }

   /**
    * @see com.cerner.fsi.oen.config.generator.ConfigGenerator#generateConfigFromTemplate(java.lang.String,
    *      java.lang.String)
    */
   @Override
   public void generateConfigFromTemplate(String templateInputXml, String contextName) throws UnsupportedEncodingException,
         IOException, JAXBException, SAXException, TemplateException
   {
      OenContext oenContext = oenContextConfig.get(contextName);
      if (oenContext == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.context.err.not_found", contextName));
      }

      TemplateInputType templateInput = XmlSchemaUtils.loadTemplateInputXml(
            new ByteArrayInputStream(templateInputXml.getBytes("UTF-8")), validate);

      generateConfigFromTemplate(templateInput, oenContext);
   }

   @Override
   public void generateConfigFromTemplate(TemplateInputType templateInput, OenContext oenContext) throws TemplateException
   {
      generateConfigFromTemplate(createRootTemplate(templateInput, oenContext), oenContext);
   }

   /**
    * @see com.cerner.fsi.oen.config.generator.ConfigGenerator#generateConfigFromTemplate(com.cerner.fsi.oen.model.template.RootTemplate,
    *      com.cerner.fsi.oen.model.context.OenContext)
    */
   @Override
   public void generateConfigFromTemplate(RootTemplate rootTemplate, OenContext oenContext) throws TemplateException
   {
      try
      {
         generateComChannelFromTemplate(rootTemplate, oenContext);

      }
      finally
      {
         // Clear the step name overrides temporarily used for this template.
         stepConfig.clearNameOverrides();
      }
   }

   private ComChannel generateComChannelFromTemplate(final RootTemplate rootTemplate, final OenContext oenContext)
         throws TemplateException
   {
      final String templateDefinitionName = rootTemplate.getName();
      final ComChannelTemplate comChannelTemplate = rootTemplate.getComChannelTemplate();

      // Only set the temporary "template" pseudo-property when the type and template values don't
      // match.
      final String template = !templateDefinitionName.equals(comChannelTemplate.getChannelType()) ? templateDefinitionName : null;

      final ComChannelPropertiesImpl comChannelProperties = comChannelTemplate.getComChannelProperties();
      final Router<?> router = comChannelTemplate.getRouterTemplate().getRouter();

      @SuppressWarnings("unchecked")
      final ComChannelImpl comChannelImpl = (ComChannelImpl) comChannelConfig.create(comChannelTemplate.getName(),
            comChannelTemplate.getChannelType(), template,
            comChannelTemplate.getAutostart() != null ? comChannelTemplate.getAutostart() : false,
            router != null ? (Class<? extends Router<?>>) router.getClass() : null, router != null ? router.getRouterProperties()
                  .getDescribedPropertiesStringMap() : null,
            comChannelProperties != null ? comChannelProperties.getDescribedPropertiesStringMap() : null, oenContext);

      comChannelImpl.setDescription(comChannelTemplate.getDescription());

      if (!comChannelConfig.get(oenContext).isRegistered(comChannelImpl.getName()))
      {
         comChannelConfig.get(oenContext).registerNew(comChannelImpl);
      }

      ComChannelConfig.ComChannelContext.channelName.set(comChannelImpl.getName());
      try
      {
         for (EndpointTemplate endpointTemplate : comChannelTemplate.getSourceEndpointTemplates())
         {
            Endpoint endpoint = generateEndpointFromTemplate(endpointTemplate, oenContext);
            if (!(endpoint instanceof SourceEndpoint))
            {
               throw new TemplateException();
            }

            endpoint.register(comChannelImpl);

            if (!endpointConfig.get(oenContext).isRegistered(endpoint.getName()))
            {
               endpointConfig.get(oenContext).registerNew(endpoint);
            }

            comChannelImpl.addEndpoint((SourceEndpoint) endpoint);
         }

         for (EndpointTemplate endpointTemplate : comChannelTemplate.getDestinationEndpointTemplates())
         {
            Endpoint endpoint = generateEndpointFromTemplate(endpointTemplate, oenContext);
            if (!(endpoint instanceof DestinationEndpoint))
            {
               throw new TemplateException();
            }

            endpoint.register(comChannelImpl);

            if (!endpointConfig.get(oenContext).isRegistered(endpoint.getName()))
            {
               endpointConfig.get(oenContext).registerNew(endpoint);
            }

            comChannelImpl.addEndpoint((DestinationEndpoint) endpoint);
         }

         for (SubscriptionTemplate subscriptionTemplate : comChannelTemplate.getSubscriptionTemplates())
         {
            if (!comChannelImpl.subscribe(generateSubscriptionFromTemplate(subscriptionTemplate, oenContext)))
            {
               throw new IllegalArgumentException();
            }
         }
      }
      finally
      {
         ComChannelConfig.ComChannelContext.channelName.set(null);
      }

      return comChannelImpl;
   }

   private Endpoint generateEndpointFromTemplate(final EndpointTemplate endpointTemplate, final OenContext oenContext)
         throws TemplateException
   {
      final EndpointProperties endpointProperties = endpointTemplate.getEndpointProperties();
      final ConnectionAdapter<?> connectionAdapter = endpointTemplate.getConnectionAdapterTemplate().getConnectionAdapter();
      final Protocol protocol = endpointTemplate.getProtocolTemplate().getProtocol();

      @SuppressWarnings("unchecked")
      final BaseEndpoint baseEndpoint = (BaseEndpoint) endpointConfig.create(endpointTemplate.getName(),
            protocol != null ? protocol.getClass() : null, protocol != null ? protocol.getDescribedPropertiesStringMap() : null,
            connectionAdapter != null ? (Class<? extends ConnectionAdapter<?>>) connectionAdapter.getClass() : null,
            connectionAdapter != null ? connectionAdapter.getConnectionProperties().getDescribedPropertiesStringMap() : null,
            SourceEndpoint.class.isAssignableFrom(endpointTemplate.getEndpointType()),
            DestinationEndpoint.class.isAssignableFrom(endpointTemplate.getEndpointType()),
            endpointProperties != null ? endpointProperties.getDescribedPropertiesStringMap() : null, oenContext);

      baseEndpoint.setDescription(endpointTemplate.getDescription());

      for (SubscriptionTemplate subscriptionTemplate : endpointTemplate.getSubscriptionTemplates())
      {
         if (!baseEndpoint.subscribe(generateSubscriptionFromTemplate(subscriptionTemplate, oenContext)))
         {
            throw new IllegalArgumentException();
         }
      }

      // Do not register the endpoint until it has been registered to a channel.

      return baseEndpoint;
   }

   private EventSubscription<Step, OpenEngineEvent> generateSubscriptionFromTemplate(
         final SubscriptionTemplate subscriptionTemplate, final OenContext oenContext) throws TemplateException
   {
      final EventSubscription<Step, OpenEngineEvent> subscription = subscriptionBuilder.createSubscription(
            subscriptionTemplate.getEvent().getClass(), subscriptionTemplate.getEvent().getDescribedPropertiesStringMap(),
            subscriptionTemplate.getBroadcastNotification() != null ? subscriptionTemplate.getBroadcastNotification() : false,
            oenContext);

      for (StepTemplate stepTemplate : subscriptionTemplate.getStepTemplates())
      {
         subscription.getFacets().add(
               new EventSubscriptionFacet<Step, OpenEngineEvent>(generateStepFromTemplate(stepTemplate, oenContext),
                     subscription.getEvent(), stepTemplate.getWorkPoolName()));
      }

      return subscription;
   }

   private Step generateStepFromTemplate(final StepTemplate stepTemplate, final OenContext oenContext) throws TemplateException
   {
      BaseStep baseStep = (BaseStep) stepConfig.get(stepTemplate.getStep().getClass(), stepTemplate.getStep()
            .getDescribedPropertiesStringMap());

      if (baseStep == null)
      {
         // FIXME names may not match (hashcodes are different) because of null/nonexistent
         // properties being equivalent.
         // (when prop values are objects, need to delineate between nonexistent and null, as when a
         // default value changes from null
         // to valued problems can occur).

         baseStep = (BaseStep) stepConfig.create(null, stepTemplate.getStep().getClass(), stepTemplate.getStep()
               .getDescribedPropertiesStringMap());

         // Only set the description if a new step is created.
         baseStep.setDescription(stepTemplate.getDescription());

         stepConfig.registerNew(baseStep);
      }

      return baseStep;
   }

   @Override
   public void generateConfigFromImport(URL importUrl, OenContext oenContext) throws IOException, JAXBException, SAXException
   {
      ContextType contextType = XmlSchemaUtils.loadConfigImportXml(importUrl, validate);

      generateConfigFromImport(contextType, oenContext);
   }

   @Override
   public void generateConfigFromImport(String importXml, OenContext oenContext) throws UnsupportedEncodingException, IOException,
         JAXBException, SAXException
   {
      ContextType contextType = XmlSchemaUtils.loadConfigImportXml(new ByteArrayInputStream(importXml.getBytes("UTF-8")), validate);

      generateConfigFromImport(contextType, oenContext);
   }

   @Override
   public void generateConfigFromImport(final ContextType contextType, OenContext oenContext)
   {
      if (!oenContext.getName().equals(contextType.getName()))
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.generator.err.context_name_mismatch",
               oenContext.getName(), contextType.getName()));
      }

      // Merge the OenContext's JVM args.
      String newJvmArgs = LaunchParametersUtil.toMap(contextType.getLaunchParameters())
            .get(OenDefaultLaunchParametersImpl.JVM_ARGS);
      String jvmArgs = LaunchParametersUtil.mergeJvmArgs(
            oenContext.getLaunchParametersMap().get(OenDefaultLaunchParametersImpl.JVM_ARGS), newJvmArgs);
      oenContext.getLaunchParametersMap().put(OenDefaultLaunchParametersImpl.JVM_ARGS, jvmArgs);

      try
      {
         for (WorkPoolType workPoolType : contextType.getWorkPools().getWorkPool())
         {
            if (!workPoolConfig.get(oenContext).isRegistered(workPoolType.getName()))
            {
               OenWorkPoolDescriptor workPoolDescriptor = workPoolConfig.create(workPoolType, oenContext);
               workPoolConfig.get(oenContext).registerNew(workPoolDescriptor);
            }
         }

         for (StepType stepType : contextType.getSteps().getStep())
         {
            if (stepType.getName() == null)
            {
               Step step = stepConfig.create(stepType);
               if (!stepConfig.isRegistered(step.getName()))
               {
                  stepConfig.registerNew(step, true);
               }
            }
            else if (!stepConfig.isRegistered(stepType.getName()))
            {
               Step step = stepConfig.create(stepType);
               stepConfig.registerNew(step, true);
            }
         }

         Map<String, String> endpointRenames = new HashMap<String, String>(contextType.getEndpoints().getEndpoint().size());

         for (EndpointType endpointType : contextType.getEndpoints().getEndpoint())
         {
            String oldName = null;

            if (endpointType.getName() != null && endpointConfig.isNameExisting(endpointType.getName()))
            {
               oldName = endpointType.getName();
               endpointType.setName(null);
            }

            ComChannelType comChannelType = null;
            if (oldName != null)
            {
               // Find Comchannel that uses this endpoint
               FOUND: for (ComChannelType c : contextType.getComChannels().getComChannel())
               {
                  for (EndpointRef e : c.getSourceEndpoints().getEndpointRef())
                  {
                     if (e.getName() != null && e.getName().equals(oldName))
                     {
                        comChannelType = c;
                        break FOUND;
                     }
                  }
                  for (EndpointRef e : c.getDestinationEndpoints().getEndpointRef())
                  {
                     if (e.getName() != null && e.getName().equals(oldName))
                     {
                        comChannelType = c;
                        break FOUND;
                     }
                  }
               }
            }

            Endpoint endpoint;
            try
            {
               if (comChannelType != null)
               {
                  ComChannelConfig.ComChannelContext.channelName.set(comChannelType.getName());
               }

               endpoint = endpointConfig.create(endpointType, oenContext);
               endpointConfig.get(oenContext).registerNew(endpoint);
            }
            finally
            {
               ComChannelConfig.ComChannelContext.channelName.set(null);
            }

            // Endpoint was renamed.
            if (oldName != null)
            {
               endpointRenames.put(oldName, endpoint.getName());
            }
         }

         for (ComChannelType comChannelType : contextType.getComChannels().getComChannel())
         {
            renameEndpointRefs(comChannelType.getSourceEndpoints().getEndpointRef(), endpointRenames);
            renameEndpointRefs(comChannelType.getDestinationEndpoints().getEndpointRef(), endpointRenames);

            String oldName = null;

            if (comChannelConfig.isNameExisting(comChannelType.getName()))
            {
               String name = comChannelConfig.generateName(comChannelType.getName());
               oldName = comChannelType.getName();
               comChannelType.setName(name);
            }

            ComChannel comChannel = comChannelConfig.create(comChannelType, oenContext);
            comChannelConfig.get(oenContext).registerNew(comChannel);

            if (oldName != null)
            {
               renameComChannelTypeAwareConnectionProperties(oenContext, endpointRenames, oldName, comChannel.getName());
            }
         }
      }
      finally
      {
         // Clear the step name overrides temporarily used for this import.
         stepConfig.clearNameOverrides();
      }
   }

   private void renameEndpointRefs(List<EndpointRef> endpointRefs, Map<String, String> renames)
   {
      if (endpointRefs != null)
      {
         for (EndpointRef endpointRef : endpointRefs)
         {
            String rename = renames.get(endpointRef.getName());
            if (rename != null)
            {
               endpointRef.setName(rename);
            }
         }
      }
   }

   private void renameComChannelTypeAwareConnectionProperties(OenContext oenContext, Map<String, String> endpointRenames,
         String oldName, String newName)
   {
      for (String endpointRename : endpointRenames.values())
      {
         Endpoint endpoint = endpointConfig.get(oenContext).get(endpointRename);
         if (endpoint.getConnectionAdapter() != null)
         {
            ConnectionProperties connectionProperties = endpoint.getConnectionAdapter().getConnectionProperties();
            if (connectionProperties instanceof ComChannelTypeAwareConnectionProperties)
            {
               ComChannelTypeAwareConnectionProperties channelTypeProperties = (ComChannelTypeAwareConnectionProperties) connectionProperties;
               if (oldName.equals(channelTypeProperties.getChannelName()))
               {
                  channelTypeProperties.setChannelName(newName);
                  endpoint.getConnectionAdapter().setConnectionProperties(connectionProperties);
               }
            }
         }
      }
   }

   /**
    * @param oenContextConfig
    *           the oenContextConfig to set
    */
   public void setOenContextConfig(OenContextConfig oenContextConfig)
   {
      this.oenContextConfig = oenContextConfig;
   }

   /**
    * @param workPoolConfig
    *           the workPoolConfig to set
    */
   public void setWorkPoolConfig(WorkPoolConfig workPoolConfig)
   {
      this.workPoolConfig = workPoolConfig;
   }

   /**
    * @param stepConfig
    *           the stepConfig to set
    */
   public void setStepConfig(StepConfig stepConfig)
   {
      this.stepConfig = stepConfig;
   }

   /**
    * @param endpointConfig
    *           the endpointConfig to set
    */
   public void setEndpointConfig(EndpointConfig endpointConfig)
   {
      this.endpointConfig = endpointConfig;
   }

   /**
    * @param comChannelConfig
    *           the comChannelConfig to set
    */
   public void setComChannelConfig(ComChannelConfig comChannelConfig)
   {
      this.comChannelConfig = comChannelConfig;
   }

   /**
    * @param subscriptionBuilder
    *           the subscriptionBuilder to set
    */
   public void setSubscriptionBuilder(SubscriptionBuilder subscriptionBuilder)
   {
      this.subscriptionBuilder = subscriptionBuilder;
   }

   /**
    * @param validate
    *           the validate to set
    */
   public void setValidate(boolean validate)
   {
      this.validate = validate;
   }
}
