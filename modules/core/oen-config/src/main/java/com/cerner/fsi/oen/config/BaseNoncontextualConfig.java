package com.cerner.fsi.oen.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.config.dao.NoncontextualNameableDao;
import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.schema.xml.bind.config.NameableType;

public abstract class BaseNoncontextualConfig<O extends Nameable, D extends NameableDo, X extends NameableType> extends
      BaseNameableConfig<O, D, X> implements NameableConfig<O, D, X>, NameableRegistry<O, D, X>
{
   private final BaseNoncontextualRegistry<O, D, X> registry;

   public BaseNoncontextualConfig()
   {
      registry = initRegistry();
   }

   protected abstract BaseNoncontextualRegistry<O, D, X> initRegistry();

   @Override
   protected int doLoad()
   {
      return registry.load();
   }

   @Override
   protected void loadDependencyConfigs()
   {
   }

   @Override
   public void doClear()
   {
      registry.clear();
   }

   @Override
   protected void clearDependencyConfigs()
   {
   }

   @Override
   public void clear(String name)
   {
      registry.clear(name);
   }

   @Override
   public O get(String name)
   {
      return registry.get(name);
   }

   @Override
   public boolean isRegistered(String name)
   {
      return registry.isRegistered(name);
   }

   @Override
   public boolean refresh(O nameable)
   {
      return registry.refresh(nameable);
   }

   @Override
   public Collection<String> commitNew()
   {
      return registry.commitNew();
   }

   @Override
   public void commitNew(O O)
   {
      registry.commitNew(O);
   }

   @Override
   public void newSnapshot()
   {
      registry.newSnapshot();
   }

   @Override
   public Collection<String> undoSnapshot()
   {
      return registry.undoSnapshot();
   }

   @Override
   public void save()
   {
      registry.save();
   }

   protected Collection<O> getSavable()
   {
      return registry.getSavable();
   }

   @Override
   public void save(O o)
   {
      registry.save(o);
   }

   @Override
   public Collection<String> delete()
   {
      return registry.delete();
   }

   public void delete(O nameable)
   {
      delete(nameable.getName());
   }

   @Override
   public void delete(String name)
   {
      registry.delete(name);
   }

   @Override
   public Collection<O> getAllRegistered()
   {
      return registry.getAllRegistered();
   }

   @Override
   public boolean isLoaded()
   {
      return registry.isLoaded();
   }

   @Override
   public void registerNew(O nameable)
   {
      registry.registerNew(nameable);
   }

   @Override
   public Collection<NameableRegistry<O, D, X>> getRegistries()
   {
      Collection<NameableRegistry<O, D, X>> registries = new ArrayList<NameableRegistry<O, D, X>>(1);
      registries.add(registry);

      return registries;
   }

   protected void registerLoaded(O nameable)
   {
      registry.registerLoaded(nameable);
   }

   protected void checkLoaded()
   {
      registry.checkLoaded();
   }

   protected void checkRegistered(String name)
   {
      registry.checkRegistered(name);
   }

   @Override
   protected abstract NoncontextualNameableDao<D> getNameableDao();

   protected static abstract class BaseNoncontextualRegistry<O extends Nameable, D extends NameableDo, X extends NameableType>
         extends BaseNameableRegistry<O, D, X>
   {
      private final BaseNoncontextualConfig<O, D, X> baseConfig;

      public BaseNoncontextualRegistry(BaseNoncontextualConfig<O, D, X> baseConfig)
      {
         super(baseConfig);
         this.baseConfig = baseConfig;
      }

      @Override
      public int load()
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.loading", baseConfig.getConfigType()));
         }

         int loaded = super.load();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.loaded", baseConfig.getConfigType(), loaded));
         }

         return loaded;
      }

      @Override
      protected List<D> findNameableDos()
      {
         return baseConfig.getNameableDao().findAll();
      }

      @Override
      public O get(String name)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenConfigI18n.get("oen.config.registry.noncontextual.get", baseConfig.getConfigType(), name));
         }

         return super.get(name);
      }

      @Override
      public void clear()
      {
         super.clear();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.cleared", baseConfig.getConfigType()));
         }
      }

      @Override
      public void clear(String name)
      {
         super.clear(name);

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.cleared.name", baseConfig.getConfigType(), name));
         }
      }

      @Override
      public Collection<String> commitNew()
      {
         Collection<String> names = super.commitNew();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.commit_all", baseConfig.getConfigType(), names));
         }

         return names;
      }

      @Override
      public void commitNew(O nameable)
      {
         super.commitNew(nameable);

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.commit", baseConfig.getConfigType(), nameable));
         }
      }

      @Override
      public void newSnapshot()
      {
         super.newSnapshot();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.new_snapshot", baseConfig.getConfigType()));
         }
      }

      @Override
      public Collection<String> undoSnapshot()
      {
         Collection<String> names = super.undoSnapshot();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.undo_snapshot", baseConfig.getConfigType(), names));
         }

         return names;
      }

      @Override
      public void save()
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.saving_all", baseConfig.getConfigType()));
         }

         super.save();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.saved_all", baseConfig.getConfigType()));
         }
      }

      @Override
      public Collection<String> delete()
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.deleting_all", baseConfig.getConfigType()));
         }

         Collection<String> names = super.delete();

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.deleted_all", baseConfig.getConfigType()));
         }

         return names;
      }

      @Override
      public void save(O nameable)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.saving", baseConfig.getConfigType(), nameable));
         }

         super.save(nameable);

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.saved", baseConfig.getConfigType(), nameable));
         }
      }

      @Override
      public void delete(String name)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.deleting", baseConfig.getConfigType(), name));
         }

         super.delete(name);

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.noncontextual.deleted", baseConfig.getConfigType(), name));
         }
      }

      @Override
      protected void checkLoaded()
      {
         if (!isLoaded())
         {
            throw new IllegalStateException(OenConfigI18n.get("oen.config.registry.noncontextual.err.not_loaded",
                  baseConfig.getConfigType()));
         }
      }

      @Override
      protected void checkRegistered(String name)
      {
         if (!isRegistered(name))
         {
            throw new IllegalStateException(OenConfigI18n.get("oen.config.registry.noncontextual.err.not_registered",
                  baseConfig.getConfigType(), name));
         }
      }

      @Override
      protected D findNameableDo(String name)
      {
         return baseConfig.getNameableDao().findByName(name);
      }
   }
}
