package com.cerner.fsi.oen.common.property;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.common.util.ReflectionUtils;

public class DirtyPropertiesMappingRule implements MappingRule
{
   private static final Logger log = LoggerFactory.getLogger(MappingRule.class);

   private final Class<? extends DirtyProperties> dirtyPropertiesClass;

   private final Object defaultObject;

   public DirtyPropertiesMappingRule(Class<? extends DirtyProperties> dirtyPropertiesClass)
   {
      this(dirtyPropertiesClass, ReflectionUtils.newInstance(dirtyPropertiesClass));
   }

   public DirtyPropertiesMappingRule(DirtyProperties dirtyProperties)
   {
      this(dirtyProperties.getClass(), dirtyProperties);
   }

   private DirtyPropertiesMappingRule(Class<? extends DirtyProperties> dirtyPropertiesClass, Object defaultObject)
   {
      this.dirtyPropertiesClass = dirtyPropertiesClass;
      this.defaultObject = defaultObject;
   }

   public boolean isMappable(Object object, Method readMethod, Method writeMethod, Field field, String propName)
   {
      if (defaultObject == null)
      {
         return true;
      }

      final Class<?> objectClass = object.getClass();

      if (dirtyPropertiesClass.isAssignableFrom(objectClass))
      {
         try
         {
            Object value = readMethod.invoke(object);
            Object defaultValue = readMethod.invoke(defaultObject);

            return !((value == null && defaultValue == null) || (value != null && value.equals(defaultValue)));
         }
         catch (Exception e)
         {
            if (log.isTraceEnabled())
            {
               log.trace("", e);
            }
         }
      }

      return true;
   }
}
