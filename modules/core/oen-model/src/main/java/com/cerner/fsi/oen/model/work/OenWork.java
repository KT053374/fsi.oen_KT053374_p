package com.cerner.fsi.oen.model.work;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.step.StepFrameworkExceptionHandler;
import com.cerner.fsi.oen.subscription.SubscribableEventHandler;
import com.cerner.fsi.oen.work.ExceptionHandler;
import com.cerner.fsi.oen.work.Work;

public abstract class OenWork extends Work implements SubscribableEventHandler<OpenEngineEvent>
{
   protected final OenContext oenContext;

   public OenWork(OenContext oenContext)
   {
      this(oenContext, null);
   }

   public OenWork(OenContextual oenContextual)
   {
      this(oenContextual.getOenContext(), oenContextual);
   }

   public OenWork(OenContext oenContext, Nameable nameable)
   {
      super(nameable);
      this.oenContext = oenContext;
      exceptionHandler = new OenExceptionHandler(oenContext);
   }

   @Override
   public void handle(OpenEngineEvent event) throws InterruptedException
   {
      oenContext.getStepManager().submitEvent(event);
   }

   public static class OenExceptionHandler implements ExceptionHandler
   {
      private final StepFrameworkExceptionHandler stepFrameworkExceptionHandler;

      public OenExceptionHandler(OenContext oenContext)
      {
         this.stepFrameworkExceptionHandler = new StepFrameworkExceptionHandler(oenContext.getStepManager());
      }

      @Override
      public void handleException(Exception e)
      {
         stepFrameworkExceptionHandler.handleException(e);
      }
   }
}