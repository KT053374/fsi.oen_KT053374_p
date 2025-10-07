package com.cerner.fsi.oen.common.property;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;

public interface DescribedProperties
{
   /**
    * Described properties of the described type
    */
   @Target(ElementType.TYPE)
   @Retention(RetentionPolicy.RUNTIME)
   @Inherited
   @interface Properties
   {
      boolean describeAll() default true;
   }

   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   @interface Property
   {
   }

   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   @interface PropertyDisplay
   {
      Class<? extends BaseOenI18nFactory> i18nClass();

      String i18nKey();
   }

   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   @interface PropertyDisplayType
   {
      enum ValidDisplayType
      {
         CHARSET,
         SCRIPT
      }

      ValidDisplayType value();
   }

   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   @interface PropertyDescription
   {
      Class<? extends BaseOenI18nFactory> i18nClass();

      String i18nKey();
   }

   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   @interface PropertyRange
   {
      int UNDEFINED = -1;

      int low() default UNDEFINED;

      int high() default UNDEFINED;
   }

   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   @interface PropertyRequired
   {
      boolean value() default true;
   }

   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   @interface PropertyRecommended
   {
      boolean value() default true;
   }

   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   @interface PropertyChoice
   {
      String[] value() default {};

      boolean exclusive() default true;
   }

   /**
    * Described property is hidden
    */
   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   @Inherited
   @interface PropertyHidden
   {
   }

   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   @interface PropertyReadOnly
   {
      boolean value() default true;
   }
   
   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   @interface PropertyOverridable
   {      
   }

   Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules);

   class DescribedPropertiesUtils
   {
      public static Map<String, String> map(DescribedProperties describedProperties, MappingRule... mappingRules)
      {
         final Map<String, String> propMap = new HashMap<String, String>();
         new PropertyMapper.From(describedProperties, mappingRules, new DescribedPropertiesMappingRule(true))
         {
            public void forEachProperty(String propName, String propValue)
            {
               propMap.put(propName, propValue);
            }
         };
         return propMap;
      }
   }
}
