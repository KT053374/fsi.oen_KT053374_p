package com.cerner.fsi.oen.model.context;

import org.mockito.Mockito;

import com.cerner.fsi.oen.model.context.spring.SpringOenContext;
import com.cerner.fsi.oen.model.step.StepManager;

public class TestOenContext extends SpringOenContext
{
   public static final String DEFAULT_TEST_CONTEXT_NAME = "testContext";

   public TestOenContext()
   {
      super(DEFAULT_TEST_CONTEXT_NAME);
      init();
   }

   public TestOenContext(String name)
   {
      super(name);
      init();
   }

   private void init()
   {
      this.stepManager = Mockito.mock(StepManager.class);
   }
}
