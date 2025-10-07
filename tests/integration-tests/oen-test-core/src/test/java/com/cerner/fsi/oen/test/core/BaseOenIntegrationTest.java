package com.cerner.fsi.oen.test.core;

import static com.cerner.fsi.oen.common.util.OenTestUtils.printBarOut;

import org.junit.Rule;
import org.junit.rules.TestRule;
import org.junit.rules.TestWatcher;
import org.junit.runner.Description;

public class BaseOenIntegrationTest
{
   @Rule
   public TestRule watcher = new TestWatcher()
   {
      protected void starting(Description description)
      {
         printTestBegin(description);
      }

      protected void finished(Description description)
      {
         printTestEnd(description);
      }
   };

   private void printTestBegin(Description description)
   {
      printBarOut();
      printBarOut();
      System.out.println("TEST RUN BEGIN");
      printTestInfo(description);
      printBarOut();
   }

   private void printTestEnd(Description description)
   {
      printBarOut();
      System.out.println("TEST RUN END");
      printTestInfo(description);
      printBarOut();
      printBarOut();
   }

   private void printTestInfo(Description description)
   {
      System.out.println("Test Case: " + description.getClassName());
      System.out.println("Test Name: " + description.getMethodName());
   }
}
