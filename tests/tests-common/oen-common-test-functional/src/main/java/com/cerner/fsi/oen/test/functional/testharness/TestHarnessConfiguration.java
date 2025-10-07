//package com.cerner.fsi.oen.test.functional.testharness;
//
//import static com.cerner.fsi.oen.test.functional.testharness.TestHarnessUtils.getTestHarnessSupport;
//
//import com.cerner.fsi.oen.test.functional.BaseOenTestingEnvironment;
//
//public class TestHarnessConfiguration
//{
//   protected boolean testHarnessEnabled;
//
//   protected boolean testHarnessEnabledWhenRequiredOnly;
//
//   public void setupTestHarness(Class<?> testClass, BaseOenTestingEnvironment testingEnvironment) throws Exception
//   {
//      testHarnessEnabled &= (!isTestHarnessEnabledWhenRequiredOnly() || TestHarness.Support.REQUIRED == getTestHarnessSupport(testClass))
//            && testingEnvironment.isTestHarnessEnabled();
//
//      if (getTestHarnessSupport(testClass) == TestHarness.Support.REQUIRED && !isTestHarnessEnabled())
//      {
//         throw new IllegalStateException("Test harness is required by test. Cannot disable "
//               + "(property si.testing.xds.test_harness_enabled = " + isTestHarnessEnabled() + ")!");
//      }
//      else if (getTestHarnessSupport(testClass) == TestHarness.Support.NOT_SUPPORTED && isTestHarnessEnabled())
//      {
//         throw new IllegalStateException("Test harness is not supported by test. Cannot enable "
//               + "(property si.testing.xds.test_harness_enabled = " + isTestHarnessEnabled() + ")!");
//      }
//
//      if (testingEnvironment.isJmxEnabled())
//      {
//         testingEnvironment.ensureComChannelConnections();
//         testingEnvironment.closeComChannels();
//
//         if (isTestHarnessEnabled())
//         {
//            testingEnvironment.setupMockServices();
//            testingEnvironment.setupTestConfiguration();
//         }
//      }
//   }
//
//   public boolean isTestHarnessEnabled()
//   {
//      return testHarnessEnabled;
//   }
//
//   public void setTestHarnessEnabled(boolean testHarnessEnabled)
//   {
//      this.testHarnessEnabled = testHarnessEnabled;
//   }
//
//   public boolean isTestHarnessEnabledWhenRequiredOnly()
//   {
//      return testHarnessEnabledWhenRequiredOnly;
//   }
//
//   public void setTestHarnessEnabledWhenRequiredOnly(boolean testHarnessEnabledWhenRequiredOnly)
//   {
//      this.testHarnessEnabledWhenRequiredOnly = testHarnessEnabledWhenRequiredOnly;
//   }
//}
