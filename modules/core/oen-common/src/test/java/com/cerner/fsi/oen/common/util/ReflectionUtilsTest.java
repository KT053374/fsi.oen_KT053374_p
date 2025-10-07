package com.cerner.fsi.oen.common.util;

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import static org.junit.Assert.assertNull;

public class ReflectionUtilsTest
{
   @Rule
   public ExpectedException expectedException = ExpectedException.none();

   @Test
   public void testCopyArray()
   {
      byte[] bytes = new byte[] { 1, 2, 3 };

      byte[] copy = ReflectionUtils.copyArray(bytes);

      Assert.assertArrayEquals(bytes, copy);
   }

   @Test
   public void testNullObjectReflection()
   {
      expectedException.expect(IllegalArgumentException.class);
      expectedException.expectMessage("object class = null");

      ReflectionUtils.getDeclaredField(null, null);
   }

   @Test
   public void testNullObjectSuperclassReflection()
   {
      assertNull(ReflectionUtils.getDeclaredField(getClass(), "getTest"));
   }

   @Test
   public void testEmptyNameReflection()
   {
      expectedException.expect(IllegalArgumentException.class);
      expectedException.expectMessage("name = ");

      ReflectionUtils.getDeclaredField(getClass(), "");
   }

   @Test
   public void testNullNameReflection()
   {
      expectedException.expect(IllegalArgumentException.class);
      expectedException.expectMessage("name = null");

      ReflectionUtils.getDeclaredField(getClass(), null);
   }

}
