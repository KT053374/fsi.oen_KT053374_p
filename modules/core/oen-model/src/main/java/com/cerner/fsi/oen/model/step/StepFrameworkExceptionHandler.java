package com.cerner.fsi.oen.model.step;

import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.work.ExceptionHandler;

public final class StepFrameworkExceptionHandler implements ExceptionHandler
{
   private final StepManager stepManager;

   public StepFrameworkExceptionHandler(StepManager stepManager)
   {
      this.stepManager = stepManager;
   }

   @Override
   public void handleException(Exception e)
   {
      try
      {
         if (e instanceof OpenEngineException)
         {
            stepManager.submitEventAsync((OpenEngineException) e);
         }
         else
         {
            stepManager.submitEventAsync(new OpenEngineException(e, stepManager.getOenContext()));
         }
      }
      catch (InterruptedException ie)
      {
         Thread.currentThread().interrupt();
         return;
      }
   }
}