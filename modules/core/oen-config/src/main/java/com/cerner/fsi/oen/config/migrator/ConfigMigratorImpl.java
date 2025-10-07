package com.cerner.fsi.oen.config.migrator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.config.OenConfigUtil;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.generator.ConfigGenerator;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.config.workpool.WorkPoolConfig;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaConvertUtils;
import com.cerner.fsi.oen.schema.xml.bind.template.EndpointTemplateInputListType;
import com.cerner.fsi.oen.schema.xml.bind.template.EndpointTemplateInputListType.EndpointRef;
import com.cerner.fsi.oen.schema.xml.bind.template.NamedEndpointTemplateInputType;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateInputType;

public class ConfigMigratorImpl implements ConfigMigrator
{
   private static final Logger log = LoggerFactory.getLogger(ConfigMigrator.class);

   private volatile OenContextConfig oenContextConfig;

   private volatile WorkPoolConfig workPoolConfig;

   private volatile StepConfig stepConfig;

   private volatile EndpointConfig endpointConfig;

   private volatile ComChannelConfig comChannelConfig;

   private volatile ConfigGenerator configGenerator;

   private volatile boolean migrationEnabled = true;

   public ConfigMigratorImpl()
   {
      String migrationDisabled = System.getProperty("oen.migration.disabled");
      if (migrationDisabled != null && migrationDisabled.toLowerCase().equals("true"))
      {
         this.migrationEnabled = false;
      }
   }

   /**
    * @see com.cerner.fsi.oen.config.migrator.ConfigMigrator#migrateComChannelToTemplate(java.lang.String,
    *      java.lang.String, java.lang.String, boolean)
    */
   @Override
   public boolean migrateComChannelToTemplate(String comChannelName, String templateName, String contextName, boolean overwrite)
         throws TemplateException
   {
      if (!migrationEnabled)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.migration_disabled"));
         }

         return false;
      }

      OenContext oenContext = oenContextConfig.get(contextName);

      TemplateInputType templateInput = XmlSchemaConvertUtils.convertConfigToTemplateInput(new OenConfigUtil(oenContextConfig,
            workPoolConfig, stepConfig, endpointConfig, comChannelConfig).contextToXml(oenContext,
            new com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory()), comChannelName, templateName,
            new com.cerner.fsi.oen.schema.xml.bind.template.ObjectFactory());

      if (overwrite)
      {
         clearExistingSubscriptions(contextName, templateInput);
         removeSubscriptions(templateInput);
      }

      configGenerator.generateConfigFromTemplate(templateInput, oenContext);
      return true;
   }

   private void clearExistingSubscriptions(String contextName, TemplateInputType templateInput)
   {
      OenContext oenContext = oenContextConfig.get(contextName);

      EndpointTemplateInputListType sourceEndpoints = templateInput.getComChannel().getSourceEndpoints();
      if (sourceEndpoints != null)
      {
         for (EndpointRef endpoint : sourceEndpoints.getEndpointRef())
         {
            if (endpointConfig.get(oenContext).isRegistered(endpoint.getName()))
            {
               endpointConfig.get(oenContext).get(endpoint.getName()).clearSubscriptions();
            }
         }
      }
      EndpointTemplateInputListType destinationEndpoints = templateInput.getComChannel().getDestinationEndpoints();
      if (destinationEndpoints != null)
      {
         for (EndpointRef endpoint : destinationEndpoints.getEndpointRef())
         {
            if (endpointConfig.get(oenContext).isRegistered(endpoint.getName()))
            {
               endpointConfig.get(oenContext).get(endpoint.getName()).clearSubscriptions();
            }
         }
      }

      if (comChannelConfig.get(oenContext).isRegistered(templateInput.getComChannel().getName()))
      {
         comChannelConfig.get(oenContext).get(templateInput.getComChannel().getName()).clearSubscriptions();
      }
   }

   private static void removeSubscriptions(TemplateInputType templateInput)
   {
      TemplateInputType.ComChannel comChannelTemplateInput = templateInput.getComChannel();
      if (comChannelTemplateInput.getSubscriptions() != null)
      {
         comChannelTemplateInput.getSubscriptions().getSubscription().clear();
      }

      for (NamedEndpointTemplateInputType endpointTemplateInput : templateInput.getEndpoints().getEndpoint())
      {
         if (endpointTemplateInput.getSubscriptions() != null)
         {
            endpointTemplateInput.getSubscriptions().getSubscription().clear();
         }
      }
   }

   public void setOenContextConfig(OenContextConfig oenContextConfig)
   {
      this.oenContextConfig = oenContextConfig;
   }

   public void setWorkPoolConfig(WorkPoolConfig workPoolConfig)
   {
      this.workPoolConfig = workPoolConfig;
   }

   public void setStepConfig(StepConfig stepConfig)
   {
      this.stepConfig = stepConfig;
   }

   public void setEndpointConfig(EndpointConfig endpointConfig)
   {
      this.endpointConfig = endpointConfig;
   }

   public void setComChannelConfig(ComChannelConfig comChannelConfig)
   {
      this.comChannelConfig = comChannelConfig;
   }

   public void setConfigGenerator(ConfigGenerator configGenerator)
   {
      this.configGenerator = configGenerator;
   }

   public boolean isMigrationEnabled()
   {
      return migrationEnabled;
   }

   public void setMigrationEnabled(boolean migrationEnabled)
   {
      this.migrationEnabled = migrationEnabled;
   }
}
