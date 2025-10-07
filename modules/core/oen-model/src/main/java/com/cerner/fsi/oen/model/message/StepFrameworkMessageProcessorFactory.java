package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.step.StepManager;

public class StepFrameworkMessageProcessorFactory implements MessageProcessorFactory
{
   private StepManager stepManager;

   public MessageProcessor create(ComChannel channel)
   {
      return new StepFrameworkMessageProcessor(channel, stepManager);
   }

   public void setStepManager(StepManager stepManager)
   {
      this.stepManager = stepManager;
   }
}
