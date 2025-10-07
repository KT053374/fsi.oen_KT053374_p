package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.performance.OenProfiler;
import com.cerner.fsi.oen.common.performance.OenTimer;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent.EventCompletionListener;
import com.cerner.fsi.oen.model.step.StepFrameworkExceptionHandler;
import com.cerner.fsi.oen.model.step.StepManager;

public class StepFrameworkMessageProcessor extends BaseMessageProcessor
{
   private final StepManager stepManager;

   private final OenProfiler profiler;

   private final StepFrameworkExceptionHandler exceptionHandler;

   private final EventCompletionListener eventCompletionListener = new EventCompletionListener()
   {
      @Override
      public void notifyEventCompletion(OpenEngineEvent event)
      {
         try
         {
            finishHandling(((MessageFlowEvent) event).getMessageContext());
         }
         catch (InterruptedException e)
         {
            Thread.currentThread().interrupt();
            return;
         }
      }
   };

   public StepFrameworkMessageProcessor(ComChannel channel, StepManager stepManager)
   {
      super(channel);
      this.stepManager = stepManager;
      this.profiler = stepManager.getOenContext().getProfiler();
      this.exceptionHandler = new StepFrameworkExceptionHandler(channel.getOenContext().getStepManager());
   }

   @Override
   protected void doStart()
   {
   }

   @Override
   protected void doStop()
   {
   }

   @Override
   protected void doSubmit(FlowMessageContext messageContext) throws InterruptedException
   {
      stepManager.submitEvent(new MessageSubmittedEvent(messageContext));
   }

   @Override
   protected void doProcessMessage(FlowMessageContext messageContext) throws InterruptedException
   {
      OenTimer timer = profiler.createTimer("com.cerner.fsi.oen.model:MessageProcessor.doProcessMessage:" + channel.getName());
      timer.start();
      try
      {
         final MessageFlowEvent event = new MessageFlowEvent(messageContext);
         event.addEventCompletionListener(eventCompletionListener);

         stepManager.submitEvent(event);
      }
      finally
      {
         timer.stop();
      }
   }

   @Override
   public void handleException(Exception e)
   {
      exceptionHandler.handleException(e);
   }

   private void finishHandling(FlowMessageContext messageContext) throws InterruptedException
   {
      super.doProcessMessage(messageContext);

      OenTimer timer = profiler.createTimer("com.cerner.fsi.oen.model:MessageProcessor.finishHandling:" + channel.getName());
      timer.start();
      try
      {
         stepManager.submitEvent(new MessageProcessedEvent(messageContext));
      }
      finally
      {
         timer.stop();
      }
   }
}
