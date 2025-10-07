package com.cerner.fsi.oen.common.util;

import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.PropertyAssertionsFailedException;

import org.junit.Assert;

public class JUnit4AssertionUtils extends AssertionUtils
{
   public static void assertProperties(PropertyAssertor assertor)
   {
      try
      {
         assertor.assertionSucceeds();
      }
      catch (PropertyAssertionsFailedException e)
      {
         Assert.fail(e.getMessage());
         e.printStackTrace();
      }
   }
}
