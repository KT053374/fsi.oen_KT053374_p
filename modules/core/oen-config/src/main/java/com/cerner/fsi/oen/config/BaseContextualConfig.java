package com.cerner.fsi.oen.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.dao.ContextualNameableDao;
import com.cerner.fsi.oen.config.dao.data.OenContextualDo;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.schema.xml.bind.config.NameableType;

public abstract class BaseContextualConfig<O extends Nameable & OenContextual, D extends OenContextualDo, X extends NameableType>
      extends BaseNameableConfig<O, D, X> implements ContextualConfig<O, D, X>
{
   private final Map<String, NameableRegistry<O, D, X>> contextualRegistryMap = new ConcurrentHashMap<String, NameableRegistry<O, D, X>>();

   protected volatile OenContextConfig oenContextConfig;

   public BaseContextualConfig()
   {
   }

   protected abstract BaseContextualRegistry<O, D, X> initRegistry(OenContext oenContext);

   @Override
   protected void loadDependencyConfigs()
   {
      if (!oenContextConfig.isLoaded())
      {
         oenContextConfig.load();
      }
   }

   protected void loadDependencyConfigs(String contextName)
   {
      if (!oenContextConfig.isLoaded())
      {
         oenContextConfig.load();
      }
   }

   @Override
   public int doLoad()
   {
      int loaded = 0;

      for (OenContext oenContext : oenContextConfig.getAllRegistered())
      {
         loaded += load(oenContext);
      }

      return loaded;
   }

   @Override
   public int load(String contextName)
   {
      return load(oenContextConfig.get(contextName));
   }

   @Override
   public int load(OenContext oenContext)
   {
      final String contextName = oenContext.getName();

      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.contextual.loading", getConfigType(), oenContext));
      }

      int loaded;

      if (isLoaded(contextName))
      {
         loaded = 0;
      }
      else
      {
         NameableRegistry<O, D, X> registry = contextualRegistryMap.get(contextName);

         if (registry == null)
         {
            registry = initRegistry(oenContext);
            contextualRegistryMap.put(contextName, registry);
         }

         loadDependencyConfigs(contextName);

         loaded = registry.load();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.contextual.loaded", getConfigType(), oenContext, loaded));
      }

      return loaded;
   }

   @Override
   public O create(D nameableDo)
   {
      final String contextName = nameableDo.getOenContextName();

      if (!isLoaded(contextName))
      {
         throw new IllegalStateException(OenConfigI18n.get("oen.config.contextual.err.not_loaded", getConfigType(), contextName));
      }

      return super.create(nameableDo);
   }

   @Override
   public NameableRegistry<O, D, X> get(OenContext oenContext)
   {
      return get(oenContext.getName());
   }

   @Override
   public NameableRegistry<O, D, X> get(String contextName)
   {
      if (!isLoaded(contextName))
      {
         throw new IllegalStateException(OenConfigI18n.get("oen.config.contextual.err.not_loaded", getConfigType(), contextName));
      }

      return contextualRegistryMap.get(contextName);
   }

   public void save(O nameable)
   {
      get(nameable.getOenContext()).save(nameable);
   }

   public void delete(O nameable)
   {
      get(nameable.getOenContext()).delete(nameable.getName());
   }

   @Override
   protected void doClear()
   {
      for (NameableRegistry<O, D, X> registry : getRegistries())
      {
         registry.clear();
      }

      contextualRegistryMap.clear();
   }

   @Override
   public void clear(String contextName)
   {
      clear(oenContextConfig.get(contextName));
   }

   @Override
   public void clear(OenContext oenContext)
   {
      if (oenContext == null)
      {
         return;
      }

      final String contextName = oenContext.getName();

      NameableRegistry<O, D, X> registry = contextualRegistryMap.remove(contextName);
      if (registry != null)
      {
         registry.clear();
      }

      clearDependencyConfigs(contextName);

      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.contextual.cleared.context", getConfigType(), contextName));
      }
   }

   @Override
   protected void clearDependencyConfigs()
   {
      oenContextConfig.clear();
   }

   protected void clearDependencyConfigs(String contextName)
   {
      oenContextConfig.clear(contextName);
   }

   @Override
   public boolean isLoaded()
   {
      if (!oenContextConfig.isLoaded())
      {
         return false;
      }

      for (OenContext oenContext : oenContextConfig.getAllRegistered())
      {
         NameableRegistry<O, D, X> registry = contextualRegistryMap.get(oenContext.getName());
         if (registry == null || !registry.isLoaded())
         {
            return false;
         }
      }

      return true;
   }

   @Override
   public boolean isLoaded(String contextName)
   {
      return contextualRegistryMap.containsKey(contextName);
   }

   @Override
   protected Collection<NameableRegistry<O, D, X>> getRegistries()
   {
      return contextualRegistryMap.values();
   }

   public void setOenContextConfig(OenContextConfig oenContextConfig)
   {
      this.oenContextConfig = oenContextConfig;
   }

   @Override
   protected abstract ContextualNameableDao<D> getNameableDao();

   protected static abstract class BaseContextualRegistry<O extends Nameable & OenContextual, D extends OenContextualDo, X extends NameableType>
         extends BaseNameableRegistry<O, D, X>
   {
      protected final OenContext oenContext;

      private final BaseContextualConfig<O, D, X> baseConfig;

      protected BaseContextualRegistry(BaseContextualConfig<O, D, X> baseConfig, OenContext oenContext)
      {
         super(baseConfig);
         this.baseConfig = baseConfig;
         this.oenContext = oenContext;
      }

      @Override
      public int load()
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.loading", baseConfig.getConfigType(), oenContext));
         }

         int loaded = super.load();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.loaded", baseConfig.getConfigType(), oenContext, loaded));
         }

         return loaded;
      }

      @Override
      protected List<D> findNameableDos()
      {
         return baseConfig.getNameableDao().findAll(oenContext.getName());
      }

      @Override
      public O get(String name)
      {
         if (name == null)
         {
            return null;
         }

         if (log.isTraceEnabled())
         {
            log.trace(OenConfigI18n.get("oen.config.registry.contextual.get", baseConfig.getConfigType(), oenContext, name));
         }

         return super.get(name);
      }

      @Override
      public void clear()
      {
         super.clear();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.cleared", baseConfig.getConfigType(), oenContext));
         }
      }

      @Override
      public void clear(String name)
      {
         super.clear(name);

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.cleared.name", baseConfig.getConfigType(), oenContext, name));
         }
      }

      @Override
      public Collection<String> commitNew()
      {
         Collection<String> names = super.commitNew();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.commit_all", baseConfig.getConfigType(), oenContext, names));
         }

         return names;
      }

      @Override
      public void commitNew(O nameable)
      {
         super.commitNew();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.commit", baseConfig.getConfigType(), oenContext,
                  nameable.getName()));
         }
      }

      @Override
      public void newSnapshot()
      {
         super.newSnapshot();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.new_snapshot", baseConfig.getConfigType(), oenContext));
         }
      }

      @Override
      public Collection<String> undoSnapshot()
      {
         Collection<String> names = super.undoSnapshot();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.undo_snapshot", baseConfig.getConfigType(), oenContext,
                  names));
         }

         return names;
      }

      @Override
      public void save()
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.saving_all", baseConfig.getConfigType(), oenContext));
         }

         super.save();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.saved_all", baseConfig.getConfigType(), oenContext));
         }
      }

      @Override
      public void save(O nameable)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.saving", baseConfig.getConfigType(), oenContext,
                  nameable.getName()));
         }

         super.save(nameable);

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.saved", baseConfig.getConfigType(), oenContext,
                  nameable.getName()));
         }
      }

      @Override
      public Collection<String> delete()
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.deleting_all", baseConfig.getConfigType(), oenContext));
         }

         Collection<String> names = super.delete();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.deleted_all", baseConfig.getConfigType(), oenContext));
         }

         return names;
      }

      @Override
      public void delete(String name)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.deleting", baseConfig.getConfigType(), oenContext, name));
         }

         super.delete(name);

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.contextual.deleted", baseConfig.getConfigType(), oenContext, name));
         }
      }

      @Override
      protected void checkLoaded()
      {
         if (!isLoaded())
         {
            throw new IllegalStateException(OenConfigI18n.get("oen.config.registry.contextual.err.not_loaded",
                  baseConfig.getConfigType(), oenContext));
         }
      }

      @Override
      protected void checkRegistered(String name)
      {
         if (!isRegistered(name))
         {
            throw new IllegalStateException(OenConfigI18n.get("oen.config.registry.contextual.err.not_registered",
                  baseConfig.getConfigType(), name, oenContext));
         }
      }

      @Override
      protected D findNameableDo(String name)
      {
         return baseConfig.getNameableDao().findByNameAndContext(name, oenContext.getName());
      }

      public OenContext getOenContext()
      {
         return oenContext;
      }
   }
}
