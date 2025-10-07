package com.cerner.fsi.oen.config;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.JAXBException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.SAXException;

import com.cerner.fsi.oen.common.state.NameableUtils;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.generator.ConfigGenerator;
import com.cerner.fsi.oen.config.generator.NoTemplateFoundException;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.config.migrator.ConfigMigrator;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.config.workpool.WorkPoolConfig;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.template.RootTemplate;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.config.ContextType;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;
import com.cerner.fsi.oen.stats.ConfigType;

public class OenConfigImpl implements OenConfig
{
   private static final Logger log = LoggerFactory.getLogger(OenConfig.class);

   private volatile boolean validate = true;

   private volatile OenContextConfig oenContextConfig;

   private volatile WorkPoolConfig workPoolConfig;

   private volatile StepConfig stepConfig;

   private volatile EndpointConfig endpointConfig;

   private volatile ComChannelConfig comChannelConfig;

   private volatile ConfigGenerator configGenerator;

   private volatile ConfigMigrator configMigrator;

   public OenConfigImpl()
   {
   }

   @Override
   public synchronized void load(String contextName)
   {
      if (oenContextConfig == null || stepConfig == null || endpointConfig == null || comChannelConfig == null)
      {
         throw new IllegalStateException();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.loading", contextName));
      }

      OenContext context = oenContextConfig.get(contextName);
      if (context == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.err.context_not_exists", contextName));
      }

      workPoolConfig.load(context);
      stepConfig.load();
      endpointConfig.load(context);
      comChannelConfig.load(context);

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.loaded", contextName));
      }
   }

   public synchronized void migrateStandardTemplateComChannels(String contextName)
   {
      Collection<ComChannel> comChannels = comChannelConfig.get(contextName).getAllRegistered();

      boolean migrated = false;

      for (ComChannel comChannel : comChannels)
      {
         try
         {
            // TODO for now use a pseudo-property "template" to determine the ComChannel's template
            // and assume they are both custom and should be migrated. If no template is defined,
            // then assume the type is a template.
            String template = comChannel.getTemplate() != null ? comChannel.getTemplate() : comChannel.getType();
            if (template != null)
            {
               migrated |= configMigrator.migrateComChannelToTemplate(comChannel.getName(), template, contextName, true);
            }
         }
         catch (NoTemplateFoundException e)
         {
            if (log.isWarnEnabled())
            {
               log.warn("", e);
            }
         }
         catch (TemplateException e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }
         }
      }

      if (migrated)
      {
         // These were loaded, so re-synch with the database.
         save(NameableUtils.toNames(comChannels), contextName);
      }
   }

   private void save(Collection<String> comChannelNames, String contextName)
   {
      OenContext oenContext = oenContextConfig.get(contextName);

      workPoolConfig.get(oenContext).save();
      stepConfig.save();

      for (String comChannelName : comChannelNames)
      {
         ComChannel comChannel = comChannelConfig.get(oenContext).get(comChannelName);
         for (Endpoint endpoint : comChannel.getEndpoints())
         {
            endpointConfig.get(oenContext).save(endpoint);
         }

         comChannelConfig.get(oenContext).save(comChannel);
      }
   }

   @Override
   public synchronized void clear()
   {
      oenContextConfig.clear();
      workPoolConfig.clear();
      stepConfig.clear();
      endpointConfig.clear();
      comChannelConfig.clear();

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.cleared"));
      }
   }

   @Override
   public synchronized void clear(String contextName)
   {
      OenContext context = oenContextConfig.get(contextName);

      workPoolConfig.clear(context);
      stepConfig.clear();
      endpointConfig.clear(context);
      comChannelConfig.clear(context);

      oenContextConfig.clear(contextName);

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.cleared.context", contextName));
      }
   }

   @Override
   public synchronized Map<ConfigType, Collection<String>> commit(String contextName)
   {
      Map<ConfigType, Collection<String>> allCommitNames = new HashMap<ConfigType, Collection<String>>();
      Collection<String> commitNames;

      OenContext context = oenContextConfig.get(contextName);

      commitNames = workPoolConfig.get(context).commitNew();
      allCommitNames.put(ConfigType.WORK_POOL, commitNames);

      commitNames = stepConfig.commitNew();
      allCommitNames.put(ConfigType.STEP, commitNames);

      commitNames = endpointConfig.get(context).commitNew();
      allCommitNames.put(ConfigType.ENDPOINT, commitNames);

      commitNames = comChannelConfig.get(context).commitNew();
      allCommitNames.put(ConfigType.COMCHANNEL, commitNames);

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.committed", contextName));
      }

      return allCommitNames;
   }

   @Override
   public synchronized void snapshot(String contextName)
   {
      OenContext context = oenContextConfig.get(contextName);

      workPoolConfig.get(context).newSnapshot();
      stepConfig.newSnapshot();
      endpointConfig.get(context).newSnapshot();
      comChannelConfig.get(context).newSnapshot();

      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.snapshot", contextName));
      }
   }

   @Override
   public synchronized Map<ConfigType, Collection<String>> rollback(String contextName)
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.rollback", contextName));
      }

      Map<ConfigType, Collection<String>> allRollbackNames = new HashMap<ConfigType, Collection<String>>();
      Collection<String> rollbackNames;

      OenContext context = oenContextConfig.get(contextName);

      rollbackNames = comChannelConfig.get(context).undoSnapshot();
      allRollbackNames.put(ConfigType.COMCHANNEL, rollbackNames);

      rollbackNames = endpointConfig.get(context).undoSnapshot();
      allRollbackNames.put(ConfigType.ENDPOINT, rollbackNames);

      rollbackNames = stepConfig.undoSnapshot();
      allRollbackNames.put(ConfigType.STEP, rollbackNames);

      rollbackNames = workPoolConfig.get(context).undoSnapshot();
      allRollbackNames.put(ConfigType.WORK_POOL, rollbackNames);

      // Logically the context would be next, but a context can't be rolled back since the rollback
      // occurs within a context. As a result, no rollback is called on the context here.

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.rollback.finish", contextName));
      }

      return allRollbackNames;
   }

   @Override
   public synchronized void save(String contextName)
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.saving", contextName));
      }

      OenContext context = oenContextConfig.get(contextName);
      oenContextConfig.save(context);
      workPoolConfig.get(context).save();
      stepConfig.save();
      endpointConfig.get(context).save();
      comChannelConfig.get(context).save();

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.saved", contextName));
      }
   }

   @Override
   public synchronized Map<ConfigType, Collection<String>> delete(String contextName)
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.deleting", contextName));
      }

      final Map<ConfigType, Collection<String>> allDeleteNames = new HashMap<ConfigType, Collection<String>>();
      Collection<String> deleteNames;

      OenContext context = oenContextConfig.get(contextName);

      deleteNames = comChannelConfig.get(context).delete();
      allDeleteNames.put(ConfigType.COMCHANNEL, deleteNames);

      deleteNames = endpointConfig.get(context).delete();
      allDeleteNames.put(ConfigType.ENDPOINT, deleteNames);

      // Steps would logically be next but they are not part of a particular context, they are just
      // loaded by them. As a result steps are not deleted here.

      deleteNames = workPoolConfig.get(context).delete();
      allDeleteNames.put(ConfigType.WORK_POOL, deleteNames);

      // Delete only the passed context.
      oenContextConfig.delete(contextName);
      deleteNames = new ArrayList<String>(1);
      deleteNames.add(contextName);
      allDeleteNames.put(ConfigType.OEN_CONTEXT, deleteNames);

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.deleted", contextName, allDeleteNames));
      }

      return allDeleteNames;
   }

   @Override
   public synchronized void importConfigXml(URL importUrl, String contextName) throws JAXBException, SAXException, IOException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.import"));
      }

      OenContext context = oenContextConfig.get(contextName);
      if (context == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.err.context_not_exists", contextName));
      }

      configGenerator.generateConfigFromImport(importUrl, context);

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.import.success"));
      }
   }

   @Override
   public synchronized void importConfigXml(String importXml, String contextName) throws JAXBException, SAXException, IOException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.import"));
      }

      OenContext context = oenContextConfig.get(contextName);
      if (context == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.err.context_not_exists", contextName));
      }

      configGenerator.generateConfigFromImport(importXml, context);

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.import.success"));
      }
   }

   @Override
   public synchronized void exportConfigXml(URL outputUrl, String contextName) throws JAXBException, SAXException, IOException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.export"));
      }

      ObjectFactory factory = new ObjectFactory();

      ContextType contextType = toXml(contextName, factory);

      try
      {
         XmlSchemaUtils.saveConfigImportXml(factory.createContext(contextType), outputUrl, validate);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new RuntimeException(e);
      }

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.export.success"));
      }
   }

   @Override
   public synchronized String exportConfigXml(String contextName) throws IOException, JAXBException, SAXException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.export"));
      }

      ObjectFactory factory = new ObjectFactory();

      ContextType contextType = toXml(contextName, factory);

      ByteArrayOutputStream output = new ByteArrayOutputStream();

      try
      {
         XmlSchemaUtils.saveConfigImportXml(factory.createContext(contextType), output, validate);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new RuntimeException(e);
      }

      String exportXml = new String(output.toByteArray(), "UTF-8");

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.export.success"));
      }

      return exportXml;
   }

   @Override
   public ContextType toXml(final String contextName, final ObjectFactory factory)
   {
      return new OenConfigUtil(oenContextConfig, workPoolConfig, stepConfig, endpointConfig, comChannelConfig).contextToXml(
            oenContextConfig.get(contextName), factory);
   }

   @Override
   public synchronized void applyTemplateXml(URL templateInputUrl, String contextName) throws UnsupportedEncodingException,
         IOException, JAXBException, SAXException, TemplateException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.apply_template"));
      }

      configGenerator.generateConfigFromTemplate(templateInputUrl, contextName);

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.apply_template.success"));
      }
   }

   @Override
   public synchronized void applyTemplateXml(String templateInputXml, String contextName) throws UnsupportedEncodingException,
         IOException, JAXBException, SAXException, TemplateException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.apply_template"));
      }

      configGenerator.generateConfigFromTemplate(templateInputXml, contextName);

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.apply_template.success"));
      }
   }

   @Override
   public synchronized void applyTemplate(RootTemplate templateInput, String contextName) throws TemplateException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.apply_template"));
      }

      configGenerator.generateConfigFromTemplate(templateInput, oenContextConfig.get(contextName));

      if (log.isInfoEnabled())
      {
         log.info(OenConfigI18n.get("oen.config.apply_template.success"));
      }
   }

   @Override
   public synchronized void migrateComChannelToTemplate(String comChannelName, String templateName, String contextName,
         boolean overwrite) throws TemplateException
   {
      if (configMigrator.migrateComChannelToTemplate(comChannelName, templateName, contextName, overwrite))
      {
         save(Collections.singletonList(comChannelName), contextName);
      }
   }

   @Override
   public boolean isLoaded(String contextName)
   {
      return oenContextConfig.isRegistered(contextName);
   }

   @Override
   public OenContextConfig getOenContextConfig()
   {
      return oenContextConfig;
   }

   public void setOenContextConfig(OenContextConfig oenContextConfig)
   {
      this.oenContextConfig = oenContextConfig;
   }

   @Override
   public ComChannelConfig getComChannelConfig()
   {
      return comChannelConfig;
   }

   public void setComChannelConfig(ComChannelConfig comChannelConfig)
   {
      this.comChannelConfig = comChannelConfig;
   }

   @Override
   public EndpointConfig getEndpointConfig()
   {
      return endpointConfig;
   }

   public void setEndpointConfig(EndpointConfig endpointConfig)
   {
      this.endpointConfig = endpointConfig;
   }

   @Override
   public StepConfig getStepConfig()
   {
      return stepConfig;
   }

   public void setStepConfig(StepConfig stepConfig)
   {
      this.stepConfig = stepConfig;
   }

   @Override
   public WorkPoolConfig getWorkPoolConfig()
   {
      return workPoolConfig;
   }

   public void setWorkPoolConfig(WorkPoolConfig workPoolConfig)
   {
      this.workPoolConfig = workPoolConfig;
   }

   public void setConfigGenerator(ConfigGenerator configGenerator)
   {
      this.configGenerator = configGenerator;
   }

   public void setConfigMigrator(ConfigMigrator configMigrator)
   {
      this.configMigrator = configMigrator;
   }

   public void setValidate(boolean validate)
   {
      this.validate = validate;
   }
}
