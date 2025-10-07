package com.cerner.fsi.oen.model.step;

import com.cerner.fsi.oen.model.step.test.SimpleTestStep;

public class StepTestHelper
{
   public static String DEFAULT_TEST_STEP_NAME = "simpleTestStep";

   public static int createCount = 1;

   public static SimpleTestStep createSimpleTestStep()
   {
      BaseStep step = new SimpleTestStep();

      step.setName(DEFAULT_TEST_STEP_NAME + createCount++);

      return (SimpleTestStep) step;
   }

}
