package com.cerner.fsi.oen.stats.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedProperties.DescribedPropertiesUtils;
import com.cerner.fsi.oen.common.property.DirtyProperties.DirtyPropertiesUtils;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.stats.i18n.OenStatsI18n;

public class DescribedPropertiesTestMock implements DescribedProperties
{
   public static final int PROPERTIES_COUNT = 6;

   @PropertyRequired
   @PropertyDisplay(i18nClass = OenStatsI18n.class, i18nKey = "oen.test.stats.properties.boolean")
   private boolean booleanValue = true;

   @PropertyRange(low = 0)
   private int intValue = 1;

   private String stringValue = "test";

   private byte byteValue = 1;

   private int[] intArray = { 1, 2, 3 };

   private List<Boolean> booleanList = new ArrayList<Boolean>();

   public DescribedPropertiesTestMock()
   {
      booleanList.add(true);
      booleanList.add(false);
   }

   public boolean isBooleanValue()
   {
      return booleanValue;
   }

   public void setBooleanValue(boolean booleanValue)
   {
      this.booleanValue = booleanValue;
   }

   public int getIntValue()
   {
      return intValue;
   }

   public void setIntValue(int intValue)
   {
      this.intValue = intValue;
   }

   public String getStringValue()
   {
      return stringValue;
   }

   public void setStringValue(String stringValue)
   {
      this.stringValue = stringValue;
   }

   public byte getByteValue()
   {
      return byteValue;
   }

   public void setByteValue(byte byteValue)
   {
      this.byteValue = byteValue;
   }

   public int[] getIntArray()
   {
      return intArray;
   }

   public void setIntArray(int[] intArray)
   {
      this.intArray = intArray;
   }

   public List<Boolean> getBooleanList()
   {
      return booleanList;
   }

   public void setBooleanList(List<Boolean> booleanList)
   {
      this.booleanList = booleanList;
   }

   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }
}
