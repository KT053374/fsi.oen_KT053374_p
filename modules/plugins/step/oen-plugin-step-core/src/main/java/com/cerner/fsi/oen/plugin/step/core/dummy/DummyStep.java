package com.cerner.fsi.oen.plugin.step.core.dummy;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;

@HandledEventTypes(OpenEngineEvent.class)
public class DummyStep extends BaseStep
{
   public DummyStep()
   {
   }
}
