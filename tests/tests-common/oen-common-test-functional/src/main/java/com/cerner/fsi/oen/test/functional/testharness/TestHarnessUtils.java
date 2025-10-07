package com.cerner.fsi.oen.test.functional.testharness;


public class TestHarnessUtils
{
   public static TestHarness.Support getTestHarnessSupport(Class<?> testClass)
   {
      TestHarness support = testClass.getAnnotation(TestHarness.class);
      return support != null ? support.value() : TestHarness.Support.NOT_SUPPORTED;
   }

}
