package com.cerner.fsi.oen.common.util;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ReflectionUtils
{
   private static final Logger log = LoggerFactory.getLogger(ReflectionUtils.class);

   public static InnerClassHack innerClassHack;

   public static Field getDeclaredField(Class<?> objectClass, String name)
   {
      if (objectClass == null)
      {
         throw new IllegalArgumentException("object class = " + objectClass);
      }
      if (name == null || name.isEmpty())
      {
         throw new IllegalArgumentException("name = " + name);
      }

      Field field = null;
      do
      {
         try
         {
            field = objectClass.getDeclaredField(name);
         }
         catch (NoSuchFieldException e)
         {
            // will check superclasses
         }
      } while (field == null & (objectClass = objectClass.getSuperclass()) != null);

      return field;
   }

   public static Object newInstance(Class<?> clazz, Object... parameters)
   {
      final boolean doHack = (innerClassHack != null && clazz.getName().matches(
            innerClassHack.enclosingInstance.getClass().getName() + "\\$" + "\\d+\\w*"));

      if (doHack)
      {
         if (parameters == null || parameters.length == 0)
         {
            parameters = new Object[1];
            parameters[0] = innerClassHack.enclosingInstance;
         }
         else
         {
            Object[] parametersCopy = new Object[parameters.length + 1];
            System.arraycopy(parameters, 0, parametersCopy, 1, parameters.length);
            parametersCopy[0] = innerClassHack.enclosingInstance;
            parameters = parametersCopy;
         }
      }
      try
      {
         Constructor<?>[] constructors = clazz.getConstructors();
         if (constructors == null)
         {
            return null;
         }

         List<Constructor<?>> constructorList = Arrays.asList(constructors);
         Collections.sort(constructorList, new Comparator<Constructor<?>>()
         {
            public int compare(Constructor<?> o1, Constructor<?> o2)
            {
               return o1.getParameterTypes().length - o2.getParameterTypes().length;
            }
         });

         List<Throwable> constructorExceptions = new LinkedList<Throwable>();

         // Try all constructors, in order of least to greatest number of arguments
         // Note: primitive arguments will not work
         for (Constructor<?> c : constructorList)
         {
            // Skip constructors without the least number of required parameters.
            if (parameters != null && c.getParameterTypes().length < parameters.length)
               continue;

            Object[] parametersAttempt = new Object[c.getParameterTypes().length];

            if (parameters != null)
            {
               for (int i = 0; i < parameters.length; i++)
               {
                  parametersAttempt[i] = parameters[i];
               }
            }

            try
            {
               if (doHack)
               {
                  return innerClassHack.newInstance(c, parametersAttempt);
               }
               else
               {
                  return c.newInstance(parametersAttempt);
               }
            }
            catch (Throwable e)
            {
               constructorExceptions.add(e);
            }
         }

         if (log.isTraceEnabled())
         {
            // No viable constructor could be found, so log all constructor exceptions.
            for (Throwable e : constructorExceptions)
            {
               log.trace("[clazz = " + clazz + "]", e);
            }
         }

         // Anonymous inner classes have no constructors.
         if (doHack && constructorList.size() == 0)
         {
            throw new IllegalArgumentException("[constructorList = 0, clazz = " + clazz + "]");
         }
      }
      catch (Throwable e)
      {
         if (log.isTraceEnabled())
         {
            log.trace("[clazz = " + clazz + "]", e);
         }
      }

      return null;
   }

   public static Object clone(Object object)
   {
      if (object == null)
      {
         return null;
      }

      Class<?> clazz = object.getClass();

      if (clazz.isArray())
      {
         return copyArray(object);
      }

      // Try a clone method.
      try
      {
         return clazz.getMethod("clone").invoke(object);
      }
      catch (Exception e1)
      {
         // Try a copy constructor.
         try
         {
            return clazz.getConstructor(clazz).newInstance(object);
         }
         catch (Exception e2)
         {
            // Clone not supported. Try Bean copy.
            try
            {
               return BeanUtils.cloneBean(object);
            }
            catch (Exception e3)
            {
               return null;
            }
         }
      }
   }

   @SuppressWarnings("unchecked")
   public static <T> T copyArray(T array)
   {
      T cloneArray;

      if (array instanceof byte[])
      {
         byte[] byteArray = (byte[]) array;
         int len = byteArray.length;

         cloneArray = (T) new byte[len];
         System.arraycopy(byteArray, 0, cloneArray, 0, len);
      }
      else
      {
         Class<?> arrayClass = array.getClass();

         if (!arrayClass.isArray())
         {
            return null;
         }

         int len = Array.getLength(array);

         cloneArray = (T) Array.newInstance(arrayClass.getComponentType(), len);
         for (int i = 0; i < len; i++)
         {
            Array.set(cloneArray, i, Array.get(array, i));
         }
      }

      return cloneArray;
   }

   public static Map<String, String> beanToMap(Object bean)
   {
      final Map<String, String> map = new HashMap<String, String>();
      new PropertyMapper.From(bean)
      {
         public void forEachProperty(String propName, String propValue)
         {
            map.put(propName, propValue);
         }
      };

      return map;
   }

   public static int levelOfInheritance(Object obj, Class<?> clazz)
   {
      if (!obj.getClass().isAssignableFrom(clazz)) return -1;

      int levels = 0;
      while(!clazz.equals(obj.getClass()))
      {
         clazz = clazz.getSuperclass();
         levels++;
      }

      return levels;
   }

   public static abstract class InnerClassHack
   {
      private final Object enclosingInstance;

      public InnerClassHack(Object enclosingInstance)
      {
         this.enclosingInstance = enclosingInstance;
      }

      public abstract Object newInstance(Constructor<?> constructor, Object... parameters) throws Exception;
   }
}
