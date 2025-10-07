package com.cerner.fsi.oen.common.property;

import java.util.HashSet;
import java.util.Set;

import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;

public interface DirtyProperties extends DescribedProperties
{
   Set<String> getDirtyProperties(MappingRule... mappingRules);

   class DirtyPropertiesUtils
   {
      public static Set<String> map(DirtyProperties dirtyProperties, MappingRule... mappingRules)
      {
         final Set<String> propNames = new HashSet<String>();
         new PropertyMapper.From(dirtyProperties, mappingRules, new DescribedPropertiesMappingRule(false),
               new DirtyPropertiesMappingRule(dirtyProperties.getClass()))
         {
            public void forEachProperty(String propName, String propValue)
            {
               propNames.add(propName);
            }
         };
         return propNames;
      }
   }
}
