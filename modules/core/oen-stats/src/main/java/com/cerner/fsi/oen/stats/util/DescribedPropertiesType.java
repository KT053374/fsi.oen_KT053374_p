/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.stats.util;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.property.HasDescribedProperties;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class DescribedPropertiesType implements DescribedType, HasDescribedProperties
{
   private DescribedProperties properties;

   public DescribedPropertiesType()
   {
   }

   public DescribedPropertiesType(DescribedProperties properties)
   {
      this.properties = properties;
   }

   /**
    * @return the properties
    */
   public DescribedProperties getProperties()
   {
      return properties;
   }

   /**
    * @param properties
    *           the properties to set
    */
   public void setProperties(DescribedProperties properties)
   {
      this.properties = properties;
   }

   /**
    * @see com.cerner.fsi.oen.common.property.HasDescribedProperties#getDescribedProperties()
    */
   public DescribedProperties getDescribedProperties()
   {
      return properties;
   }
}
