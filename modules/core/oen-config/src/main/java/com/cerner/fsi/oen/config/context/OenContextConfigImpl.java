package com.cerner.fsi.oen.config.context;

import java.util.Collection;
import java.util.Map;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.util.LaunchParametersUtil;
import com.cerner.fsi.oen.config.BaseNoncontextualConfig;
import com.cerner.fsi.oen.config.dao.NoncontextualNameableDao;
import com.cerner.fsi.oen.config.dao.context.OenContextDao;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
import com.cerner.fsi.oen.config.defaults.OenDefaultLaunchParameters;
import com.cerner.fsi.oen.config.defaults.OenDefaultLaunchParametersImpl;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.model.context.BaseOenContext;
import com.cerner.fsi.oen.model.context.MappedOenContext;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextLookup;
import com.cerner.fsi.oen.schema.config.OenDefaultConfig;
import com.cerner.fsi.oen.schema.xml.bind.config.ContextType;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;

/**
 * Configuration API for OenContext domain objects.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public class OenContextConfigImpl extends BaseNoncontextualConfig<OenContext, OenContextDo, ContextType> implements
      OenContextConfig
{
   private volatile OenContextDao oenContextDao;

   private volatile OenContextLookup oenContextLookup;

   private volatile OenDefaultConfig oenDefaultConfig;

   private volatile OenDefaultLaunchParameters oenDefaultLaunchParameters;

   public OenContextConfigImpl()
   {
   }

   @Override
   protected String getConfigType()
   {
      return OenConfigI18n.get("oen.config.nameable.type_context");
   }

   @Override
   protected OenContextRegistry initRegistry()
   {
      return new OenContextRegistry(this);
   }

   @Override
   protected String deriveNameBase(Nameable... nameComponents)
   {
      return NAME_BASE;
   }

   @Override
   public OenContext create(String contextName)
   {
      BaseOenContext oenContext;
      if (oenContextLookup != null)
      {
         oenContext = (BaseOenContext) oenContextLookup.lookup(contextName);
      }
      else
      {
         oenContext = null;
      }

      if (oenContext == null)
      {
         oenContext = new MappedOenContext(contextName);
      }

      // Usually a context retrieved from the runtime lookup will already have its default subscription registry set.
      if (oenContext.getDefaultSubscriptionRegistry() == null)
      {
         oenContext.setDefaultSubscriptionRegistry(oenDefaultConfig.getSubscriptionRegistry(oenContext.getName()));
      }

      // Merge any existing launch parameters with ones from the default launch parameters. Existing parameters will not be
      // overwritten.
      Map<String, String> launchParameters = oenDefaultLaunchParameters.get();
      launchParameters.putAll(oenContext.getLaunchParametersMap());
      oenContext.setLaunchParameters(launchParameters);

      return oenContext;
   }

   @Override
   public OenContext create(String name, String serviceUrl, String resourceGroup, String launchParameters)
   {
      final BaseOenContext baseOenContext = (BaseOenContext) create(name);

      baseOenContext.setServiceUrl(serviceUrl);
      baseOenContext.setResourceGroup(resourceGroup);

      // Merge any new launch parameters with the existing. Existing parameters could be overwritten.
      if (launchParameters != null)
      {
         Map<String, String> launchParametersMap = baseOenContext.getLaunchParametersMap();
         Map<String, String> newLaunchParametersMap = LaunchParametersUtil.toMap(launchParameters);

         // Merge the existing JVM args with the new.
         String jvmArgs = LaunchParametersUtil.mergeJvmArgs(launchParametersMap.get(OenDefaultLaunchParametersImpl.JVM_ARGS),
               newLaunchParametersMap.get(OenDefaultLaunchParametersImpl.JVM_ARGS));
         newLaunchParametersMap.put(OenDefaultLaunchParametersImpl.JVM_ARGS, jvmArgs);

         launchParametersMap.putAll(newLaunchParametersMap);
         baseOenContext.setLaunchParameters(launchParametersMap);
      }

      return baseOenContext;
   }

   @Override
   protected OenContext loadOrCreate(OenContextDo oenContextDo)
   {
      final BaseOenContext baseOenContext = (BaseOenContext) create(oenContextDo.getName(), oenContextDo.getServiceUrl(),
            oenContextDo.getResourceGroup(), oenContextDo.getLaunchParameters());

      if (baseOenContext.getId() == null)
      {
         baseOenContext.setId(oenContextDo.getId());
      }
      baseOenContext.setDescription(oenContextDo.getDescription());

      return baseOenContext;
   }

   public OenContext create(ContextType contextType)
   {
      final BaseOenContext baseOenContext = (BaseOenContext) create(contextType.getName(), contextType.getServiceUrl(),
            contextType.getResourceGroup(), contextType.getLaunchParameters());

      baseOenContext.setDescription(contextType.getDescription());

      return baseOenContext;
   }

   @Override
   public OenContextDo toDataObject(OenContext oenContext)
   {
      OenContextDo oenContextDo;

      Long id = oenContext.getId();
      if (isDataAccessEnabled())
      {
         // Because it may be a context found by the context lookup, it may exist in the database even if the runtime object doesn't
         // have an id set yet.
         if (id != null)
         {
            oenContextDo = oenContextDao.findById(id);
         }
         else
         {
            oenContextDo = oenContextDao.findByName(oenContext.getName());
         }

         if (oenContextDo == null)
         {
            oenContextDo = new OenContextDo();
         }
      }
      else
      {
         oenContextDo = new OenContextDo();
      }

      oenContextDo.setName(oenContext.getName());
      oenContextDo.setDescription(oenContext.getDescription());
      oenContextDo.setResourceGroup(oenContext.getResourceGroup());
      oenContextDo.setServiceUrl(oenContext.getServiceUrl());
      oenContextDo.setLaunchParameters(oenContext.getLaunchParameters());

      return oenContextDo;
   }

   @Override
   public ContextType toXmlObject(OenContext oenContext, ObjectFactory objectFactory)
   {
      final ContextType contextType = objectFactory.createContextType();

      contextType.setName(oenContext.getName());
      contextType.setDescription(oenContext.getDescription());
      contextType.setResourceGroup(oenContext.getResourceGroup());
      contextType.setServiceUrl(oenContext.getServiceUrl());
      contextType.setLaunchParameters(oenContext.getLaunchParameters());

      return contextType;
   }

   @Override
   public OenContext get(String name)
   {
      OenContext oenContext = super.get(name);

      if (oenContext == null && oenContextLookup != null)
      {
         oenContext = oenContextLookup.lookup(name);
         if (oenContext != null)
         {
            registerLoaded(oenContext);
         }
      }

      return oenContext;
   }

   @Override
   protected NoncontextualNameableDao<OenContextDo> getNameableDao()
   {
      return oenContextDao;
   }

   @Override
   protected Collection<OenContext> getSavable()
   {
      Collection<OenContext> oenContexts = super.getSavable();

      for (OenContext oenContext : oenContextLookup.lookupAll())
      {
         if (!oenContexts.contains(oenContext))
         {
            oenContexts.add(oenContext);
         }
      }

      return oenContexts;
   }

   public void setOenContextDao(OenContextDao oenContextDao)
   {
      this.oenContextDao = oenContextDao;
   }

   public void setOenContextLookup(OenContextLookup oenContextLookup)
   {
      this.oenContextLookup = oenContextLookup;
   }

   public void setOenDefaultConfig(OenDefaultConfig oenDefaultConfig)
   {
      this.oenDefaultConfig = oenDefaultConfig;
   }

   public void setOenDefaultLaunchParameters(OenDefaultLaunchParameters oenDefaultLaunchParameters)
   {
      this.oenDefaultLaunchParameters = oenDefaultLaunchParameters;
   }

   public static final class OenContextRegistry extends BaseNoncontextualRegistry<OenContext, OenContextDo, ContextType>
   {
      private OenContextRegistry(OenContextConfigImpl oenContextConfig)
      {
         super(oenContextConfig);
      }

      @Override
      public void registerNew(OenContext oenContext)
      {
         super.registerNew(oenContext);
      }
   }
}
