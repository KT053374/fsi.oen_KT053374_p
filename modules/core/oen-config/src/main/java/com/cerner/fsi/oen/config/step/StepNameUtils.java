package com.cerner.fsi.oen.config.step;

import java.util.Map;
import java.util.Map.Entry;
import java.util.SortedSet;
import java.util.TreeSet;

import com.cerner.fsi.oen.common.property.DescribedPropertiesMappingRule;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.model.step.Step;

public class StepNameUtils
{
   public static String generateName(Step step, ClassMappings classMappings)
   {
      return generateName(classMappings.get(step.getClass()), hashCode(step));
   }

   public static String generateName(Class<? extends Step> stepClass, ClassMappings classMappings,
         Map<String, String> stepProperties)
   {
      return generateName(classMappings.get(stepClass), hashCode(stepProperties));
   }

   private static String generateName(String stepType, int hashCode)
   {
      return stepType + "[" + hashCode + "]";
   }

   public static int hashCode(Step step)
   {
      final SortedSet<String> stepProperties = new TreeSet<String>();
      new PropertyMapper.From(step, new DescribedPropertiesMappingRule(false))
      {
         public void forEachProperty(String propName, String propValue)
         {
            stepProperties.add(propName + propValue);
         }
      };

      return hashCode(stepProperties);
   }

   public static int hashCode(Map<String, String> stepPropertyMap)
   {
      if (stepPropertyMap == null)
      {
         return 1;
      }

      final SortedSet<String> stepProperties = new TreeSet<String>();
      for (Entry<String, String> prop : stepPropertyMap.entrySet())
      {
         stepProperties.add(prop.getKey() + prop.getValue());
      }

      return hashCode(stepProperties);
   }

   // note: 0 and null values will hash the same
   private static int hashCode(SortedSet<String> stepProperties)
   {
      final int seed = 31;
      int hashCode = 1;

      for (String namePart : stepProperties)
      {
         hashCode = hashCode * seed + namePart.hashCode();
      }

      return hashCode;
   }
}
