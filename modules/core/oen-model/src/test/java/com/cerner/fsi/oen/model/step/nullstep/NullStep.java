package com.cerner.fsi.oen.model.step.nullstep;

import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.ConnectionLevelEvent;
import com.cerner.fsi.oen.model.event.ConversationLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;

@HandledEventTypes(OpenEngineEvent.class)
public class NullStep extends BaseStep
{
   protected void handleEvent(OpenEngineEvent event) throws OpenEngineException, InterruptedException
   {
   }

   protected void handleEvent(OpenEngineException event) throws OpenEngineException, InterruptedException
   {
   }

   protected void handleEvent(ChannelLevelEvent event) throws OpenEngineException, InterruptedException
   {
   }

   protected void handleEvent(ConnectionLevelEvent event) throws OpenEngineException, InterruptedException
   {
   }

   protected void handleEvent(ConversationLevelEvent event) throws OpenEngineException, InterruptedException
   {
   }

   protected void handleEvent(EndpointLevelEvent event) throws OpenEngineException, InterruptedException
   {
   }

   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
   }

   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
   }

   @Override
   public String getName()
   {
      return getClass().getSimpleName();
   }
}
