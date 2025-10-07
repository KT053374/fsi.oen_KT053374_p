package com.cerner.fsi.oen.config.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedPropertiesMappingRule;
import com.cerner.fsi.oen.common.property.DirtyProperties;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.config.dao.data.property.PropertyEntryDo;
import com.cerner.fsi.oen.config.dao.data.property.PropertySetDo;

public class PropertyUtils
{
   public static void mapPropertySetDo(final PropertySetDo propertySetDo, final DirtyProperties dirtyProperties)
   {
      final Map<String, PropertyEntryDo> propertyEntryDos = new HashMap<String, PropertyEntryDo>();

      final Set<String> dirtyPropertiesSet = dirtyProperties.getDirtyProperties();

      new PropertyMapper.From(dirtyProperties, new DescribedPropertiesMappingRule(false))
      {
         public void forEachProperty(String propName, String propValue)
         {
            PropertyEntryDo propertyEntryDo = propertySetDo.getProperties() != null ? propertySetDo.getProperties().get(propName)
                  : null;

            // Create a new property entry if dirty (non-default value).
            if (propertyEntryDo == null && dirtyPropertiesSet.contains(propName))
            {
               propertyEntryDo = new PropertyEntryDo(propName, propValue);
               propertyEntryDo.setPropertySet(propertySetDo);
            }
            // Update an existing property entry.
            else if (propertyEntryDo != null)
            {
               propertyEntryDo.setValue(propValue);
            }
            else
            {
               throw new IllegalArgumentException("Dirty property set does not contain [" + propName + "]");
            }

            propertyEntryDos.put(propName, propertyEntryDo);
         }
      };

      if (propertySetDo.getProperties() == null)
      {
         propertySetDo.setProperties(propertyEntryDos);
      }
      else
      {
         // Retain only properties that are defined on the properties object.
         propertySetDo.getProperties()
               .keySet()
               .retainAll(DescribedProperties.DescribedPropertiesUtils.map(dirtyProperties).keySet());

         // Update all dirtied (non-default value) properties. Properties that were dirty
         // in
         // previous saves will be preserved, even if they are now non-dirty (set back to
         // default
         // value).
         propertySetDo.getProperties().putAll(propertyEntryDos);
      }
   }
}