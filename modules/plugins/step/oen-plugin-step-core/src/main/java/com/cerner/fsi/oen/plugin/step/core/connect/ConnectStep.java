package com.cerner.fsi.oen.plugin.step.core.connect;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.ConnectEvent;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes(ConnectEvent.class)
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.connectstep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.connectstep.description")
public class ConnectStep extends BaseStep
{
   public ConnectStep()
   {
   }

   @Override
   protected void handleEvent(EndpointLevelEvent event) throws OpenEngineException, InterruptedException
   {
      Endpoint endpoint = event.getEndpoint();
      ConnectionAdapter<?> connectionAdapter = endpoint.getConnectionAdapter();

      connectionAdapter.activate();
   }
}
