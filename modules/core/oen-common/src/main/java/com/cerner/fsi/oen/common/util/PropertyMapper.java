package com.cerner.fsi.oen.common.util;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.collections.BeanMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedPropertiesMappingRule;

public abstract class PropertyMapper
{
   private static final Logger log = LoggerFactory.getLogger(PropertyMapper.class);

   private static final Map<Class<?>, Class<?>> primitiveToBoxedMap = new HashMap<Class<?>, Class<?>>(8);

   private final MappingRule[] mappingRules;

   protected final BeanMap beanMap;

   protected PropertyMapper(Object object, MappingRule... mappingRules)
   {
      this(object, null, mappingRules);
   }

   protected PropertyMapper(Object object, MappingRule[] mappingRules, MappingRule... mappingRules2)
   {
      this.beanMap = new BeanMap(object);
      this.mappingRules = combineMappingRules(mappingRules, mappingRules2);
      mapProperties();
   }

   private static MappingRule[] combineMappingRules(MappingRule[] mappingRules, MappingRule[] mappingRules2)
   {
      if (mappingRules == null)
         return mappingRules2;
      if (mappingRules2 == null)
         return mappingRules;

      MappingRule[] allMappingRules = new MappingRule[mappingRules.length + mappingRules2.length];
      System.arraycopy(mappingRules, 0, allMappingRules, 0, mappingRules.length);
      System.arraycopy(mappingRules2, 0, allMappingRules, mappingRules.length, mappingRules2.length);

      return allMappingRules;
   }

   private void mapProperties()
   {
      for (Object prop : beanMap.keySet())
      {
         String propName = (String) prop;

         if (isMappable(propName))
         {
            try
            {
               mapProperty(propName);
            }
            catch (RuntimeException e)
            {
//               if (log.isTraceEnabled())
//               {
//                  log.trace(e.getMessage());
//               }
            }
         }
      }
   }

   private boolean isMappable(String propName)
   {
      final Method readMethod = beanMap.getReadMethod(propName);
      final Method writeMethod = beanMap.getWriteMethod(propName);
      if (readMethod == null || writeMethod == null)
      {
         return false;
      }

      if (mappingRules != null)
      {
         for (MappingRule rule : mappingRules)
         {
            Object object = beanMap.getBean();
            Field field = ReflectionUtils.getDeclaredField(object.getClass(), propName);

            if (field == null || !rule.isMappable(object, readMethod, writeMethod, field, propName))
            {
               return false;
            }
         }
      }

      return true;
   }

   private boolean isOverridable(String propName)
   {      
      Object object = beanMap.getBean();
      Field field = ReflectionUtils.getDeclaredField(object.getClass(), propName);
      
      if ((field != null
            && field.isAnnotationPresent(com.cerner.fsi.oen.common.property.DescribedProperties.PropertyOverridable.class)))
      {
         return true;
      }

      return false;
   }

   protected abstract void mapProperty(String propName);

   public static interface MappingRule
   {
      boolean isMappable(Object object, Method readMethod, Method writeMethod, Field field, String propName);
   }

   public static abstract class From extends PropertyMapper
   {
      protected From(Object object, MappingRule... mappingRules)
      {
         super(object, null, mappingRules);
      }

      protected From(Object object, MappingRule[] mappingRules, MappingRule... mappingRules2)
      {
         super(object, mappingRules, mappingRules2);
      }

      @Override
      protected void mapProperty(String propName)
      {
         forEachProperty(propName, beanMap.get(propName));
      }

      protected void forEachProperty(String propName, Object propValue)
      {
         forEachProperty(propName, convertToString(propValue));
      }

      protected boolean isPropertyOverridable(String propName)
      {
         return super.isOverridable(propName);
      }

      protected abstract void forEachProperty(String propName, String propValue);
   }

   public static abstract class To extends PropertyMapper
   {
      protected To(Object object, MappingRule... mappingRules)
      {
         super(object, null, mappingRules);
      }

      protected To(Object object, MappingRule[] mappingRules, MappingRule... mappingRules2)
      {
         super(object, mappingRules, mappingRules2);
      }

      @Override
      protected void mapProperty(String propName)
      {
         forEachProperty(propName, forEachProperty(propName));
      }

      protected void forEachProperty(String propName, Object propValue)
      {
         setBeanMapProperty(beanMap, propName, propValue);
      }

      protected abstract Object forEachProperty(String propName);
   }

   public static void setProperties(Object object, final Map<String, ?> properties)
   {
      new PropertyMapper.To(properties)
      {
         @Override
         public Object forEachProperty(String propName)
         {
            return properties.get(propName);
         }
      };
   }

   public static void setProperty(Object object, String propName, Object propValue)
   {
      setBeanMapProperty(new BeanMap(object), propName, propValue);
   }

   @SuppressWarnings("unchecked")
   private static void setBeanMapProperty(BeanMap beanMap, String propName, Object propValue)
   {
      if (propValue == null)
      {
         return;
      }

      Class<?> propClass = beanMap.getType(propName);

      final boolean isPrimitive = propClass.isPrimitive();

      if (isPrimitive)
      {
         propClass = primitiveToBoxedMap.get(propClass);
      }

      if (propValue instanceof String)
      {
         if ("null".equals(propValue))
         {
            beanMap.put(propName, null);
         }
         else if (String.class.equals(propClass))
         {
            beanMap.put(propName, propValue);
         }
         else if (Collection.class.isAssignableFrom(propClass))
         {
            String[] propValues = parseDelimitedStringList((String) propValue);

            @SuppressWarnings("rawtypes")
            Collection propCollection = new ArrayList(propValues.length);
            propClass = getCollectionGenericTypeClass(beanMap, propName);

            if (propValues.length > 0)
               for (String pv : propValues)
                  propCollection.add(toObjectType(pv, propClass));

            beanMap.put(propName, propCollection);
         }
         else if (propClass.isArray())
         {
            String[] propValues = parseDelimitedStringList((String) propValue);

            Object propArray = Array.newInstance(propClass, propValues.length);
            propClass = propClass.getComponentType();

            for (int i = 0; i < propValues.length; i++)
               Array.set(propArray, i, toObjectType(propValues[i], propClass));

            beanMap.put(propName, propArray);
         }
         else
         {
            beanMap.put(propName, toObjectType(propValue, propClass));
         }
      }
      else if (propClass.isAssignableFrom(propValue.getClass()))
      {
         beanMap.put(propName, propValue);
      }
      else
      {
         throw new IllegalArgumentException("propValue = " + propValue);
      }
   }

   public static Object toObjectType(Object propValue, Class<?> propClass)
   {
      return toObjectType(propValue, propClass, null);
   }

   public static Object toObjectType(Object propValue, Class<?> propClass, ClassMappings classMappings)
   {
      if (propClass.isPrimitive())
      {
         propClass = primitiveToBoxedMap.get(propClass);
      }

      if (classMappings != null && propClass.equals(Class.class) && propValue instanceof String)
      {
         try
         {
            return classMappings.get(propClass, (String) propValue);
         }
         catch (IllegalArgumentException e)
         {
            // do nothing
         }
      }

      try
      {
         return propClass.getConstructor(String.class).newInstance(propValue);
      }
      catch (Exception e)
      {
         throw new IllegalArgumentException("propValue = " + propValue);
      }
   }

   public static String[] parseDelimitedStringList(String propValue)
   {
      return propValue.split(",\\s*");
   }

   public static String convertToString(Object propValue)
   {
      return convertToString(propValue, null);
   }

   @SuppressWarnings("unchecked")
   public static String convertToString(Object propValue, ClassMappings classMappings)
   {
      if (propValue == null)
      {
         return null;
      }

      final Class<?> propValueClass = propValue.getClass();
      final boolean isCollection = propValue instanceof Collection;
      final boolean isArray = propValueClass.isArray();

      if (isCollection || isArray)
      {
         Collection<Object> propCollection;
         if (isCollection)
         {
            propCollection = (Collection<Object>) propValue;
         }
         else
         {
            int len = Array.getLength(propValue);
            propCollection = new ArrayList<Object>(len);
            for (int i = 0; i < len; i++)
            {
               propCollection.add(Array.get(propValue, i));
            }
         }

         if (propCollection.size() > 0)
         {
            String[] propCollectionValues = new String[propCollection.size()];

            Class<?> propCollectionValuesClass = propCollection.iterator().next().getClass();

            if (String.class.equals(propCollectionValuesClass))
            {
               int i = 0;
               for (Object pv : propCollection)
               {
                  String propCollectionValue = (String) pv;

                  if (propCollectionValue.contains(","))
                  {
                     throw new IllegalArgumentException("propValue = " + propValue);
                  }

                  propCollectionValues[i++] = propCollectionValue;
               }
            }
            else if (Class.class.equals(propCollectionValuesClass))
            {
               int i = 0;
               for (Object pv : propCollection)
               {
                  Class<?> propCollectionValue = (Class<?>) pv;

                  propCollectionValues[i++] = classMappings != null && classMappings.isMapping(propCollectionValue) ? classMappings.get(propCollectionValue)
                        : propCollectionValue.getSimpleName();
               }
            }
            else
            {
               int i = 0;
               for (Object pv : propCollection)
               {
                  propCollectionValues[i++] = String.valueOf(pv);
               }
            }

            StringBuilder propCollectionValueString = new StringBuilder();

            for (int i = 0; i < propCollectionValues.length; i++)
            {
               propCollectionValueString.append(propCollectionValues[i]);

               if (i < propCollectionValues.length - 1)
               {
                  propCollectionValueString.append(",");
               }
            }

            return propCollectionValueString.toString();
         }

         return new String();
      }

      if (Class.class.equals(propValueClass))
      {
         Class<?> clazz = (Class<?>) propValue;
         return classMappings != null && classMappings.isMapping(clazz) ? classMappings.get(clazz) : clazz.getSimpleName();
      }

      return String.valueOf(propValue);
   }

   @SuppressWarnings("unchecked")
   public static Map<String, String> beanMapToStringMap(BeanMap beanMap)
   {
      final Map<String, String> propMap = new HashMap<String, String>(beanMap.size());
      for (Object entryObj : beanMap.entrySet())
      {
         final Entry<String, Object> entry = (Entry<String, Object>) entryObj;
         propMap.put(entry.getKey(), String.valueOf(entry.getValue()));
      }

      return propMap;
   }

   public static Class<?> getCollectionGenericTypeClass(Collection<?> object, String propName)
   {
      return getCollectionGenericTypeClass(new BeanMap(object), propName);
   }

   private static Class<?> getCollectionGenericTypeClass(BeanMap beanMap, String propName)
   {
      Method writeMethod = beanMap.getWriteMethod(propName);

      if (writeMethod != null)
      {
         Type[] types = writeMethod.getGenericParameterTypes();

         if (types != null && types.length == 1)
         {
            if (types[0] instanceof ParameterizedType)
            {
               types = ((ParameterizedType) types[0]).getActualTypeArguments();

               if (types != null && types.length == 1)
               {
                  if (types[0] instanceof Class)
                  {
                     return (Class<?>) types[0];
                  }
               }
            }
         }
      }

      throw new IllegalArgumentException("propName = " + propName);
   }

   static
   {
      primitiveToBoxedMap.put(Boolean.TYPE, Boolean.class);
      primitiveToBoxedMap.put(Character.TYPE, Character.class);
      primitiveToBoxedMap.put(Byte.TYPE, Byte.class);
      primitiveToBoxedMap.put(Short.TYPE, Short.class);
      primitiveToBoxedMap.put(Integer.TYPE, Integer.class);
      primitiveToBoxedMap.put(Long.TYPE, Long.class);
      primitiveToBoxedMap.put(Float.TYPE, Float.class);
      primitiveToBoxedMap.put(Double.TYPE, Double.class);
   }
}
