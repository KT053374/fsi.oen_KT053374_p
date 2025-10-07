package com.cerner.fsi.oen.common.util;

import java.net.URI;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;

public class ClassMapper implements ClassMappings
{
   private static final Logger log = LoggerFactory.getLogger(ClassMapper.class);

   private static final String KEY_PART_DELIMITER = ".";

   private final Map<URI, Set<Class<?>>> classMappingUris = new HashMap<URI, Set<Class<?>>>();

   private final Map<Class<?>, Map<String, Class<?>>> classMappings = new HashMap<Class<?>, Map<String, Class<?>>>();

   private final Set<Class<?>> classMappingCategories = new HashSet<Class<?>>();

   private final Map<Class<?>, String> inverseClassMappings = new HashMap<Class<?>, String>();

   private volatile boolean waitForMappings = true;

   private static final int TIMEOUT_MS = 5 * 1000; // 5 seconds

   public ClassMapper()
   {
   }

   public synchronized void load(String key, Class<?> clazz, URI classMappingPropertiesUri)
   {
      Map<String, Class<?>> loadMappings = new HashMap<String, Class<?>>(1);
      loadMappings.put(key, clazz);
      load(loadMappings, classMappingPropertiesUri);
   }

   public synchronized void load(Map<String, Class<?>> loadMappings, URI classMappingPropertiesUri)
   {
      if (isLoaded(classMappingPropertiesUri))
      {
         throw new IllegalStateException(OenCommonI18n.get("oen.classmappings.err.is_loaded", classMappingPropertiesUri));
      }

      loadClasses(loadMappings);

      Set<Class<?>> classes = classMappingUris.get(classMappingPropertiesUri);
      if (classes == null)
      {
         classes = new HashSet<Class<?>>(loadMappings.values());
         classMappingUris.put(classMappingPropertiesUri, classes);
      }
      else
      {
         classes.addAll(loadMappings.values());
      }
   }

   public synchronized boolean isLoaded(URI classMappingPropertiesUri)
   {
      return classMappingUris.containsKey(classMappingPropertiesUri);
   }

   public synchronized void createCategory(Class<?> classMappingCategory)
   {
      if (getCategory(classMappingCategory) != null)
      {
         return;
      }

      if (classMappingCategories.add(classMappingCategory))
      {
         classMappings.put(classMappingCategory, new HashMap<String, Class<?>>());
      }
   }

   @Override
   public synchronized Class<?> getCategory(Class<?> clazz)
   {
      for (Class<?> category : classMappingCategories)
      {
         if (category.isAssignableFrom(clazz))
         {
            return category;
         }
      }

      return null;
   }

   @Override
   public synchronized Map<String, Class<?>> getGroup(Class<?> clazz)
   {
      final Class<?> category = getCategory(clazz);
      if (category == null)
      {
         return null;
      }

      final Map<String, Class<?>> classMappingGroup = classMappings.get(category);
      if (classMappingGroup == null)
      {
         return null;
      }

      return classMappingGroup;
   }

   @Override
   @SuppressWarnings("unchecked")
   public synchronized <T> Class<? extends T> get(Class<T> expectedClass, String... keyParts)
   {
      final String key = assembleKeyParts(keyParts);

      final Map<String, Class<?>> classMappingGroup = getGroup(expectedClass);
      if (classMappingGroup == null)
      {
         throw new ClassMappingException(OenCommonI18n.get("oen.classmappings.err.invalid_category", expectedClass.getName()));
      }

      Class<?> clazz = classMappingGroup.get(key);
      if (clazz == null && waitForMappings)
      {
         try
         {
            new ThreadPauser.ObjectMonitorThreadPauser(this)
            {
               @Override
               protected boolean wakeupCondition()
               {
                  return classMappingGroup.containsKey(key);
               }
            }.pause(TIMEOUT_MS);
         }
         catch (InterruptedException e)
         {
            Thread.currentThread().interrupt();
            return null;
         }

         clazz = classMappingGroup.get(key);
      }

      if (clazz == null)
      {
         throw new ClassMappingException(OenCommonI18n.get("oen.classmappings.err.no_class_found", key, expectedClass.getName()));
      }

      Class<T> typedClass;
      try
      {
         typedClass = (Class<T>) clazz;
      }
      catch (ClassCastException cce)
      {
         throw new ClassMappingException(OenCommonI18n.get("oen.classmappings.err.invalid_class_found", key, clazz.getName(),
               expectedClass.getName()), cce);
      }

      return typedClass;
   }

   @Override
   public synchronized String get(Class<?> clazz)
   {
      String key = inverseClassMappings.get(clazz);

      if (key == null)
      {
         throw new ClassMappingException(OenCommonI18n.get("oen.classmappings.err.no_key_found", clazz.getName()));
      }

      return key;
   }

   public synchronized boolean isCategory(Class<?> category)
   {
      return classMappingCategories.contains(category);
   }

   @Override
   public synchronized boolean isMapping(String... keyParts)
   {
      return inverseClassMappings.containsValue(assembleKeyParts(keyParts));
   }

   @Override
   public synchronized <T> boolean isMapping(Class<T> expectedClass, String... keyParts)
   {
      Map<String, Class<?>> classMappingGroup = getGroup(expectedClass);
      if (classMappingGroup == null)
      {
         return false;
      }

      Class<?> clazz = classMappingGroup.get(assembleKeyParts(keyParts));
      if (clazz == null)
      {
         return false;
      }

      return expectedClass.isInstance(clazz);
   }

   @Override
   public synchronized boolean isMapping(Class<?> clazz)
   {
      return inverseClassMappings.containsKey(clazz);
   }

   public synchronized void unload(URI classMappingsPropertyUri)
   {
      if (!isLoaded(classMappingsPropertyUri))
      {
         throw new IllegalStateException(OenCommonI18n.get("oen.classmappings.err.not_loaded", classMappingsPropertyUri));
      }

      final Set<Class<?>> classes = classMappingUris.get(classMappingsPropertyUri);

      for (Class<?> clazz : classes)
      {
         Map<String, Class<?>> classMappingGroup = getGroup(clazz);
         assert classMappingGroup != null : "Class mapping group must have been defined before the URI was saved.";

         classMappingGroup.remove(inverseClassMappings.remove(clazz));
      }

      classMappingUris.remove(classMappingsPropertyUri);
   }

   public synchronized void clear()
   {
      classMappingCategories.clear();
      classMappingUris.clear();
      classMappings.clear();
      inverseClassMappings.clear();
   }

   public static Map<String, Class<?>> propertiesToMap(Properties properties, ClassLoader classLoader)
   {
      final Map<String, Class<?>> classMappings = new HashMap<String, Class<?>>(properties.size());

      for (Entry<Object, Object> entry : properties.entrySet())
      {
         String key = (String) entry.getKey();
         String value = (String) entry.getValue();

         Class<?> clazz;

         try
         {
            clazz = classLoader.loadClass(value);
         }
         catch (ClassNotFoundException cnfe)
         {
            throw new IllegalArgumentException(OenCommonI18n.get("oen.classmappings.err.class_not_valid", value, key), cnfe);
         }

         if (log.isTraceEnabled())
         {
            log.trace("[key = " + key + ", value = " + value + "]");
         }

         classMappings.put(key, clazz);
      }

      return classMappings;
   }

   private void loadClasses(Map<String, Class<?>> loadedMappings)
   {
      for (Entry<String, Class<?>> entry : loadedMappings.entrySet())
      {
         String key = entry.getKey();
         Class<?> clazz = entry.getValue();

         loadMapping(new String[] { key }, clazz);
      }
   }

   private void loadMapping(String[] keyParts, Class<?> clazz)
   {
      assert Thread.holdsLock(this) : "Calling thread must hold the object lock.";

      String key = assembleKeyParts(keyParts);

      Map<String, Class<?>> classMappingGroup = getGroup(clazz);
      if (classMappingGroup == null)
      {
         throw new IllegalArgumentException("clazz = " + clazz);
      }

      classMappingGroup.put(key, clazz);

      inverseClassMappings.put(clazz, key);

      // Notify all threads waiting for a class mapping.
      notifyAll();
   }

   private static String assembleKeyParts(String[] keyParts)
   {
      StringBuilder key = new StringBuilder();

      for (int i = 0, len = keyParts.length; i < len; i++)
      {
         key.append(keyParts[i]);
         if (i < len - 1)
            key.append(KEY_PART_DELIMITER);
      }

      return key.toString();
   }

   public void setWaitForMappings(boolean waitForMappings)
   {
      this.waitForMappings = waitForMappings;
   }
}
