package com.cerner.fsi.oen.common.property;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import com.cerner.fsi.oen.common.property.DescribedProperties.Properties;
import com.cerner.fsi.oen.common.property.DescribedProperties.Property;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;

public class DescribedPropertiesMappingRule implements MappingRule
{
   private final boolean ignoreHidden;

   public DescribedPropertiesMappingRule(boolean ignoreHidden)
   {
      this.ignoreHidden = ignoreHidden;
   }

   public boolean isMappable(Object object, Method readMethod, Method writeMethod, Field field, String propName)
   {
      if (!(object instanceof DescribedProperties))
      {
         return false;
      }

      Class<?> objectClass = object.getClass();
      Properties propertiesAnnotation = objectClass.getAnnotation(Properties.class);

      if ((propertiesAnnotation != null && !propertiesAnnotation.describeAll() && !field.isAnnotationPresent(Property.class))
            || (ignoreHidden && field.isAnnotationPresent(com.cerner.fsi.oen.common.property.DescribedProperties.PropertyHidden.class)))
      {
         return false;
      }

      return true;
   }
}
