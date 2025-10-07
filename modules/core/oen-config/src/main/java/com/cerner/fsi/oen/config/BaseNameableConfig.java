package com.cerner.fsi.oen.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.state.Disposable;
import com.cerner.fsi.oen.common.state.Identifiable;
import com.cerner.fsi.oen.common.state.IsModified;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.state.SetIdentity;
import com.cerner.fsi.oen.common.state.SetName;
import com.cerner.fsi.oen.common.util.ClassMappingException;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.dao.NameableDao;
import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.schema.xml.bind.config.NameableType;

public abstract class BaseNameableConfig<O extends Nameable, D extends NameableDo, X extends NameableType> implements
      NameableConfig<O, D, X>
{
   protected final Logger log = LoggerFactory.getLogger(getClass());

   protected volatile ClassMappings classMappings;

   private volatile boolean isDataAccessEnabled = true;

   private static final int MAX_NAME_SIZE = 255;

   public BaseNameableConfig()
   {
   }

   protected abstract String getConfigType();

   @Override
   public int load()
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.nameable.loading", getConfigType()));
      }

      loadDependencyConfigs();

      int loaded = doLoad();

      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.nameable.loaded", getConfigType(), loaded));
      }

      return loaded;
   }

   protected abstract int doLoad();

   protected abstract void loadDependencyConfigs();

   @Override
   public void clear()
   {
      doClear();

      clearDependencyConfigs();

      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.nameable.cleared", getConfigType()));
      }
   }

   protected abstract void doClear();

   protected abstract void clearDependencyConfigs();

   @Override
   public String generateName()
   {
      return doGenerateName(null, (Nameable[]) null);
   }

   @Override
   public String generateName(String nameBase)
   {
      return doGenerateName(nameBase, (Nameable[]) null);
   }

   protected String generateName(O nameable)
   {
      return doGenerateName(null, nameable);
   }

   protected String doGenerateName(String nameBase, Nameable... nameComponents)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenConfigI18n.get("oen.config.nameable.generating_name", getConfigType()));
      }

      String name;
      nameBase = nameBase != null ? nameBase : deriveNameBase(nameComponents);

      name = nameBase;

      if (isIncrementOnNameExisting())
      {
         int attempt = 1;
         while (isNameExisting(name) || name.length() >= MAX_NAME_SIZE)
         {
            Integer foundNum = null;
            final int numStart = name.lastIndexOf("-");
            if (numStart > -1)
            {
               String maybeNum = name.substring(numStart + 1);
               try
               {
                  foundNum = Integer.valueOf(maybeNum);
               }
               catch (NumberFormatException e)
               {
               }
            }

            int num;

            ++attempt;

            if (foundNum != null)
            {
               // first try will be one after the found num
               num = foundNum + 1;
               nameBase = name.substring(0, numStart);
            }
            else
            {
               // first try will be name-2
               num = attempt;
            }

            name = nameBase + "-" + num;

            if (name.length() >= MAX_NAME_SIZE)
            {
               nameBase = nameBase.substring(0, MAX_NAME_SIZE - (1 + (int) Math.log(num)));
            }
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenConfigI18n.get("oen.config.nameable.generated_name", getConfigType(), name));
      }

      return name;
   }

   protected abstract String deriveNameBase(Nameable... nameComponents);

   protected boolean isIncrementOnNameExisting()
   {
      return true;
   }

   @Override
   public boolean isNameExisting(String name)
   {
      for (NameableRegistry<O, D, X> registry : getRegistries())
      {
         if (registry.isRegistered(name))
         {
            return true;
         }
      }

      if (isDataAccessEnabled())
      {
         return getNameableDao().findAnyByName(name).size() > 0;
      }
      else
      {
         return false;
      }
   }

   @Override
   public O create(D nameableDo)
   {
      O nameable = loadOrCreate(nameableDo);

      return nameable;
   }

   protected abstract O loadOrCreate(D nameableDo);

   protected abstract Collection<NameableRegistry<O, D, X>> getRegistries();

   protected abstract NameableDao<D> getNameableDao();

   public void setClassMappings(ClassMappings classMappings)
   {
      this.classMappings = classMappings;
   }

   @Override
   public boolean isDataAccessEnabled()
   {
      return isDataAccessEnabled;
   }

   @Override
   public void setDataAccessEnabled(boolean isDataAccessEnabled)
   {
      this.isDataAccessEnabled = isDataAccessEnabled;
   }

   protected static abstract class BaseNameableRegistry<O extends Nameable, D extends NameableDo, X extends NameableType>
         implements NameableRegistry<O, D, X>
   {
      protected final Logger log = LoggerFactory.getLogger(getClass());

      protected final NameableObjectSnapshotStore<O> store = new NameableObjectSnapshotStore<O>();

      protected final BaseNameableConfig<O, D, X> baseConfig;

      protected volatile boolean isLoaded;

      public BaseNameableRegistry(BaseNameableConfig<O, D, X> baseConfig)
      {
         this.baseConfig = baseConfig;
      }

      @Override
      public int load()
      {
         if (isLoaded)
         {
            return 0;
         }

         isLoaded = true;

         int loaded = 0;

         if (baseConfig.isDataAccessEnabled())
         {
            final List<D> nameableDos = findNameableDos();

            for (D nameableDo : nameableDos)
            {
               if (store.get(nameableDo.getName()) == null)
               {
                  O nameable;
                  try
                  {
                     nameable = baseConfig.loadOrCreate(nameableDo);
                  }
                  catch (ClassMappingException e)
                  {
                     if (log.isWarnEnabled())
                     {
                        log.warn(OenConfigI18n.get("oen.config.registry.err.load.classmapping", baseConfig.getConfigType(),
                              nameableDo.getName(), e.getMessage()));
                     }

                     continue;
                  }
                  catch (Exception e)
                  {
                     if (log.isErrorEnabled())
                     {
                        log.error(
                              OenConfigI18n.get("oen.config.registry.err.load", baseConfig.getConfigType(), nameableDo.getName()),
                              e);
                     }

                     continue;
                  }

                  registerLoaded(nameable);
                  loaded++;
               }
            }
         }
         else
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenConfigI18n.get("oen.config.registry.data_access_disabled", baseConfig.getConfigType()));
            }
         }

         return loaded;
      }

      protected abstract List<D> findNameableDos();

      @Override
      public void clear()
      {
         store.clear();
         isLoaded = false;
      }

      @Override
      public void clear(String name)
      {
         store.remove(name);
      }

      @Override
      public void registerNew(O nameable)
      {
         checkLoaded();

         String name = nameable.getName();
         if (name == null)
         {
            if (nameable instanceof SetName)
            {
               name = baseConfig.generateName(nameable);
               ((SetName) nameable).setName(name);
            }
         }

         if (store.contains(name))
         {
            throw new IllegalArgumentException(OenConfigI18n.get("oen.config.registry.err.register_new.exists",
                  baseConfig.getConfigType(), name));
         }

         if (nameable instanceof IsModified)
         {
            ((IsModified) nameable).setModified(true);
         }

         store.add(nameable);

         if (log.isDebugEnabled())
         {
            log.debug(OenConfigI18n.get("oen.config.registry.register_new", baseConfig.getConfigType(), name));
         }
      }

      protected void registerLoaded(O nameable)
      {
         final String name = nameable.getName();

         if (!store.contains(name))
         {
            store.add(nameable);
            store.commit(nameable);

            if (log.isDebugEnabled())
            {
               log.debug(OenConfigI18n.get("oen.config.registry.register_loaded", baseConfig.getConfigType(), name));
            }
         }
      }

      private final ThreadLocal<Boolean> recursionCheck = new ThreadLocal<Boolean>()
      {
         @Override
         protected Boolean initialValue()
         {
            return false;
         }
      };

      @Override
      public O get(String name)
      {
         if (name == null)
         {
            return null;
         }

         O nameable;

         try
         {
            nameable = store.get(name);

            if (nameable == null)
            {
               if (baseConfig.isDataAccessEnabled())
               {
                  D nameableDo = findNameableDo(name);
                  if (nameableDo != null)
                  {
                     if (!recursionCheck.get())
                     {
                        recursionCheck.set(true);

                        nameable = baseConfig.loadOrCreate(nameableDo);
                        if (nameable instanceof SetIdentity)
                        {
                           if (((Identifiable) nameable).getId() == null)
                           {
                              ((SetIdentity) nameable).setId(nameableDo.getId());
                           }
                        }
                        if (nameable != null)
                        {
                           registerLoaded(nameable);
                        }
                     }
                  }
               }
               else
               {
                  if (log.isDebugEnabled())
                  {
                     log.debug(OenConfigI18n.get("oen.config.registry.data_access_disabled", baseConfig.getConfigType()));
                  }
               }
            }
         }
         finally
         {
            recursionCheck.set(false);
         }

         return nameable;
      }

      protected abstract D findNameableDo(String name);

      @Override
      public boolean isRegistered(String name)
      {
         return store.contains(name);
      }

      @Override
      public boolean refresh(O nameable)
      {
         if (baseConfig.isDataAccessEnabled())
         {
            if (nameable instanceof Identifiable && ((Identifiable) nameable).getId() == null)
            {
               String name = nameable.getName();

               D nameableDo = findNameableDo(name);
               if (nameableDo != null)
               {
                  if (nameable instanceof SetIdentity)
                  {
                     if (((Identifiable) nameable).getId() == null)
                     {
                        ((SetIdentity) nameable).setId(nameableDo.getId());
                     }

                     return true;
                  }
               }
            }
         }

         return false;
      }

      @Override
      public Collection<String> commitNew()
      {
         checkLoaded();

         Collection<O> nameables = store.commitSnapshot();
         Collection<String> names = new ArrayList<String>(nameables.size());
         for (O nameable : nameables)
         {
            names.add(nameable.getName());
         }

         return names;
      }

      @Override
      public void commitNew(O nameable)
      {
         checkLoaded();
         checkRegistered(nameable.getName());
         store.commit(nameable);
      }

      @Override
      public void newSnapshot()
      {
         checkLoaded();
         store.newSnapshot();
      }

      @Override
      public Collection<String> undoSnapshot()
      {
         checkLoaded();

         Collection<O> nameables = store.undoSnapshot();

         return delete0(nameables);
      }

      @Override
      public void save()
      {
         checkLoaded();

         if (baseConfig.isDataAccessEnabled())
         {
            Collection<O> savables = getSavable();
            for (O savable : savables)
            {
               save(savable);
            }
         }
         else
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenConfigI18n.get("oen.config.registry.data_access_disabled", baseConfig.getConfigType()));
            }
         }
      }

      protected Collection<O> getSavable()
      {
         return store.getAllNotNew();
      }

      @Override
      public void save(O nameable) throws RuntimeException
      {
         checkLoaded();
         checkRegistered(nameable.getName());

         if (baseConfig.isDataAccessEnabled())
         {
            D nameableDo = baseConfig.toDataObject(nameable);

            if (nameableDo == null)
            {
               if (log.isWarnEnabled())
               {
                  long id = nameableDo instanceof Identifiable ? ((Identifiable) nameable).getId() : -1;
                  log.warn(OenConfigI18n.get("oen.config.registry.err.save.inconsistent_data", baseConfig.getConfigType(),
                        nameable, id));
               }

               return;
            }

            if (nameableDo.getId() == null)
            {
               baseConfig.getNameableDao().add(nameableDo);

               if (nameable instanceof SetIdentity)
               {
                  if (((Identifiable) nameable).getId() == null)
                  {
                     ((SetIdentity) nameable).setId(nameableDo.getId());
                  }
               }

               if (log.isDebugEnabled())
               {
                  log.debug(OenConfigI18n.get("oen.config.registry.saving.add", baseConfig.getConfigType(), nameableDo.getName(),
                        nameableDo.getId()));
               }
            }
            else
            {
               baseConfig.getNameableDao().update(nameableDo);

               if (log.isDebugEnabled())
               {
                  log.debug(OenConfigI18n.get("oen.config.registry.saving.update", baseConfig.getConfigType(),
                        nameableDo.getName(), nameableDo.getId()));
               }
            }
         }
         else
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenConfigI18n.get("oen.config.registry.data_access_disabled", baseConfig.getConfigType()));
            }
         }

         if (nameable instanceof IsModified)
         {
            ((IsModified) nameable).setModified(false);
         }
      }

      @Override
      public Collection<String> delete()
      {
         checkLoaded();

         Collection<O> nameables = getAllRegistered();

         if (baseConfig.isDataAccessEnabled())
         {
            return delete0(nameables);
         }
         else
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenConfigI18n.get("oen.config.registry.data_access_disabled", baseConfig.getConfigType()));
            }

            return new ArrayList<String>(0);
         }
      }

      @Override
      public void delete(String name)
      {
         checkLoaded();
         checkRegistered(name);

         final O nameable = get(name);
         if (nameable == null)
         {
            throw new IllegalArgumentException(OenConfigI18n.get("oen.config.registry.err.not_found", baseConfig.getConfigType(),
                  name));
         }

         synchronized (nameable)
         {
            if (nameable instanceof Disposable)
            {
               try
               {
                  ((Disposable) nameable).dispose();
               }
               catch (Exception e)
               {
                  throw new RuntimeException(e);
               }
            }

            if (baseConfig.isDataAccessEnabled())
            {
               if (nameable instanceof Identifiable)
               {
                  Long id = ((Identifiable) nameable).getId();
                  if (id != null)
                  {
                     D nameableDo = baseConfig.toDataObject(nameable);

                     if (nameableDo != null)
                     {
                        baseConfig.getNameableDao().delete(nameableDo);
                     }
                     else
                     {
                        if (log.isWarnEnabled())
                        {
                           log.warn(OenConfigI18n.get("oen.config.registry.err.save.inconsistent_data", baseConfig.getConfigType(),
                                 nameable, id));
                        }
                     }

                     if (nameable instanceof SetIdentity)
                     {
                        ((SetIdentity) nameable).setId(null);
                     }
                  }
               }
            }
            else
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenConfigI18n.get("oen.config.registry.data_access_disabled", baseConfig.getConfigType()));
               }
            }

            store.remove(name);
         }
      }

      @Override
      public Collection<O> getAllRegistered()
      {
         checkLoaded();
         return new ArrayList<O>(store.getAll());
      }

      protected abstract void checkLoaded();

      protected abstract void checkRegistered(String name);

      @Override
      public boolean isLoaded()
      {
         return isLoaded;
      }

      private Collection<String> delete0(Collection<O> nameables)
      {
         assert isLoaded : "Can only delete if the registry is loaded.";

         Collection<String> deletedNames = new ArrayList<String>(nameables.size());

         for (O nameable : nameables)
         {
            String name = nameable.getName();
            try
            {
               delete(name);
               deletedNames.add(nameable.getName());
            }
            catch (RuntimeException e)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenConfigI18n.get("oen.config.registry.err.delete", name), e);
               }

               throw e;
            }
         }

         return deletedNames;
      }
   }
}
