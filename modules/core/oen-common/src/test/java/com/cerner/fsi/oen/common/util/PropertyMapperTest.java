package com.cerner.fsi.oen.common.util;

import java.util.Arrays;

import org.junit.Assert;

import org.apache.commons.collections.BeanMap;
import org.junit.Ignore;
import org.junit.Test;

public class PropertyMapperTest
{
   @Test
   public void testArrayToString()
   {
      final int[] array = { 1, 2, 3 };
      final String expected = "1,2,3";

      String arrayString = PropertyMapper.convertToString(array);

      Assert.assertEquals(expected, arrayString);
   }

   @Test
   @Ignore
   public void testSetPropertyArray()
   {
      final String arrayString = "1,2,3";
      final int[] expected = { 1, 2, 3 };
      
      TestObject testObject = new TestObject();
      
      PropertyMapper.setProperty(new BeanMap(testObject), "array", arrayString);
      
      Assert.assertTrue(Arrays.equals(expected, testObject.getArray()));
   }
   
   public static class TestObject
   {
      int[] array;
      
      public int[] getArray()
      {
         return array;
      }
      
      public void setArray(int[] array)
      {
         this.array = array;
      }
   };
}
