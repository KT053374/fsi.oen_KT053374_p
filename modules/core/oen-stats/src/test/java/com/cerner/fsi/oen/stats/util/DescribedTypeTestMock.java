package com.cerner.fsi.oen.stats.util;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.property.HasDescribedProperties;

public class DescribedTypeTestMock implements DescribedType, HasDescribedProperties
{
   private DescribedPropertiesTestMock describedProperties = new DescribedPropertiesTestMock();
   
   public DescribedTypeTestMock(Integer i)
   {
   }
   
   public DescribedProperties getDescribedProperties()
   {
      return describedProperties;
   }
}
