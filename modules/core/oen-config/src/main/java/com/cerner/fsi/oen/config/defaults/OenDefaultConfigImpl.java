package com.cerner.fsi.oen.config.defaults;

import java.io.IOException;
import java.net.URL;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.xml.bind.JAXBException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.SAXException;

import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.config.util.SubscriptionBuilder;
import com.cerner.fsi.oen.config.workpool.WorkPoolConfig;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.framework.MergableOenEventSubscriptionRegistryImpl;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.model.work.OenWorkPoolDescriptor;
import com.cerner.fsi.oen.schema.config.OenDefaultConfig;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.config.DefaultSubscriptionsType;
import com.cerner.fsi.oen.schema.xml.bind.config.StepListType;
import com.cerner.fsi.oen.schema.xml.bind.config.StepType;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionType;
import com.cerner.fsi.oen.schema.xml.bind.config.WorkPoolListType;
import com.cerner.fsi.oen.schema.xml.bind.config.WorkPoolType;
import com.cerner.fsi.oen.work.WorkPoolDescriptor;

public class OenDefaultConfigImpl implements OenDefaultConfig
{
   private static final Logger log = LoggerFactory.getLogger(OenDefaultConfig.class);

   private final Set<URL> defaultConfigs = Collections.synchronizedSet(new HashSet<URL>());

   private boolean validate = true;

   private WorkPoolConfig workPoolConfig;

   private StepConfig stepConfig;

   private SubscriptionBuilder subscriptionBuilder;

   private Map<String, OenDefaultSubscriptionRegistry> subscriptionRegistries = new ConcurrentHashMap<String, OenDefaultSubscriptionRegistry>();

   private Map<OenContext, Boolean> isLoaded = new ConcurrentHashMap<OenContext, Boolean>();

   public OenDefaultConfigImpl()
   {
   }

   public void addDefaultConfig(URL defaultConfigUrl)
   {
      if (defaultConfigs.contains(defaultConfigUrl))
      {
         throw new IllegalArgumentException(defaultConfigUrl.toString());
      }

      defaultConfigs.add(defaultConfigUrl);
   }

   public void removeDefaultConfig(URL defaultConfigUrl)
   {
      defaultConfigs.remove(defaultConfigUrl);
   }

   public synchronized void load(OenContext oenContext) throws IOException, SAXException, JAXBException
   {
      if (isLoaded(oenContext))
      {
         return;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.defaultconfig.loading", DEFAULT_CONFIG_RESOURCE_NAME));
      }

      OenEventSubscriptionRegistry defaultSubscriptionRegistry = getSubscriptionRegistry(oenContext.getName());

      workPoolConfig.load(oenContext);
      stepConfig.load();

      for (URL defaultConfigUrl : defaultConfigs)
      {
         try
         {
            loadDefaultConfig(oenContext, defaultSubscriptionRegistry, defaultConfigUrl);
         }
         catch (Exception e)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenConfigI18n.get("oen.defaultconfig.err.load.default_config_exception", defaultConfigUrl), e);
            }
         }
      }

      // Work manager will only exist on a context local to the running comserver, not an external
      // context.
      OenWorkManager workManager = oenContext.getWorkManager();
      if (workManager != null)
      {
         for (WorkPoolDescriptor descriptor : workPoolConfig.get(oenContext).getAllRegistered())
         {
            workManager.createWorkPool(descriptor);
         }
      }

      isLoaded.put(oenContext, Boolean.TRUE);

      if (log.isTraceEnabled())
      {
         log.trace(OenConfigI18n.get("oen.defaultconfig.loaded"));
      }
   }

   private void loadDefaultConfig(OenContext oenContext, OenEventSubscriptionRegistry defaultSubscriptionRegistry,
         URL defaultConfigUrl) throws Exception
   {
      try
      {
         DefaultSubscriptionsType defaultConfigType = XmlSchemaUtils.loadConfigDefaultsXml(defaultConfigUrl, validate);

         workPoolConfig.get(oenContext).newSnapshot();
         stepConfig.newSnapshot();

         loadWorkPools(defaultConfigType, oenContext);
         loadSteps(defaultConfigType);

         Collection<String> committedWorkPoolSnapshot = workPoolConfig.get(oenContext).commitNew();
         if (log.isDebugEnabled())
         {
            log.debug("[committedWorkPoolSnapshot = " + committedWorkPoolSnapshot + "]");
         }

         Collection<String> committedStepConfigSnapshot = stepConfig.commitNew();
         if (log.isDebugEnabled())
         {
            log.debug("[committedStepConfigSnapshot = " + committedStepConfigSnapshot + "]");
         }

         // TODO don't allow partial default subscriptions; rollback or subscribe to a cloned
         // registry then merge with the original

         for (SubscriptionType subscriptionType : defaultConfigType.getSubscriptions().getSubscription())
         {
            defaultSubscriptionRegistry.subscribe(subscriptionBuilder.createSubscription(subscriptionType, oenContext));
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         // FIXME undoing stepConfig snapshot causes Dispose exception for steps previously
         // subscribed.

         Collection<String> deletedWorkPoolSnapshot = workPoolConfig.get(oenContext).undoSnapshot();
         if (log.isDebugEnabled())
         {
            log.debug("[deletedWorkPoolSnapshot = " + deletedWorkPoolSnapshot + "]");
         }

         Collection<String> deletedStepSnapshot = stepConfig.undoSnapshot();
         if (log.isDebugEnabled())
         {
            log.debug("[deletedStepSnapshot = " + deletedStepSnapshot + "]");
         }

         throw e;
      }
      finally
      {
         // Clear the overrides for step names temporarily used for this default config import file.
         stepConfig.clearNameOverrides();
      }
   }

   private void loadWorkPools(DefaultSubscriptionsType defaultSubscriptionsType, OenContext oenContext)
   {
      WorkPoolListType workPoolListType = defaultSubscriptionsType.getWorkPools();
      if (workPoolListType != null)
      {
         for (WorkPoolType workPoolType : workPoolListType.getWorkPool())
         {
            OenWorkPoolDescriptor workPoolDescriptor = workPoolConfig.get(oenContext).get(workPoolType.getName());
            if (workPoolDescriptor == null)
            {
               workPoolDescriptor = workPoolConfig.create(workPoolType, oenContext);
               workPoolConfig.get(oenContext).registerNew(workPoolDescriptor);
            }
            else
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenConfigI18n.get("oen.defaultconfig.work_pool_exists", workPoolType.getName()));
               }
            }
         }
      }
   }

   private void loadSteps(DefaultSubscriptionsType defaultSubscriptionsType)
   {
      final StepListType stepListType = defaultSubscriptionsType.getSteps();
      if (stepListType != null)
      {
         for (StepType stepType : stepListType.getStep())
         {
            Step step = stepConfig.get(stepType.getName());
            if (step == null)
            {
               step = stepConfig.create(stepType);
               stepConfig.registerNew(step, true);
            }
            else
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenConfigI18n.get("oen.defaultconfig.step_exists", stepType.getName()));
               }
            }
         }
      }
   }

   public synchronized void clear(OenContext oenContext)
   {
      isLoaded.remove(oenContext);
      subscriptionRegistries.remove(oenContext.getName());
   }

   public synchronized OenEventSubscriptionRegistry getSubscriptionRegistry(String contextName)
   {
      OenDefaultSubscriptionRegistry subscriptionRegistry = subscriptionRegistries.get(contextName);

      if (subscriptionRegistry == null)
      {
         subscriptionRegistry = new OenDefaultSubscriptionRegistry(contextName);
         subscriptionRegistries.put(contextName, subscriptionRegistry);
      }

      return subscriptionRegistry;
   }

   public synchronized boolean isLoaded(OenContext oenContext)
   {
      return isLoaded.containsKey(oenContext);
   }

   public synchronized void setValidate(boolean validate)
   {
      this.validate = validate;
   }

   public synchronized void setWorkPoolConfig(WorkPoolConfig workPoolConfig)
   {
      this.workPoolConfig = workPoolConfig;
   }

   public synchronized void setStepConfig(StepConfig stepConfig)
   {
      this.stepConfig = stepConfig;
   }

   public synchronized void setSubscriptionBuilder(SubscriptionBuilder subscriptionBuilder)
   {
      this.subscriptionBuilder = subscriptionBuilder;
   }

   private static class OenDefaultSubscriptionRegistry extends MergableOenEventSubscriptionRegistryImpl
   {
      public OenDefaultSubscriptionRegistry(String contextName)
      {
         super(OpenEngineEvent.class, contextName);
      }
   }
}
