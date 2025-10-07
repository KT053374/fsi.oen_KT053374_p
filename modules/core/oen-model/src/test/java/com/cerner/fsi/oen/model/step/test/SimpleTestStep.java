package com.cerner.fsi.oen.model.step.test;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;

@HandledEventTypes(OpenEngineEvent.class)
public class SimpleTestStep extends BaseStep
{
   public static final String DEFAULT_PROP = "default";

   @Property
   private String prop = DEFAULT_PROP;

   public SimpleTestStep()
   {
   }

   public SimpleTestStep(String prop)
   {
      this.prop = prop;
   }

   protected void handleEvent(OpenEngineEvent event) throws OpenEngineException
   {
      System.out.println("StepTestMock::handleEvent [" + prop + "]");
   }

   public String getProp()
   {
      return prop;
   }

   public void setProp(String prop)
   {
      this.prop = prop;
   }
}
