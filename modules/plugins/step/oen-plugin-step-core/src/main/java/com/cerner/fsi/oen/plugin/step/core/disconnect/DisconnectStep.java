package com.cerner.fsi.oen.plugin.step.core.disconnect;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.ConnectionLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes({ ConnectionLevelEvent.class, EndpointLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.disconnect.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.disconnect.description")
public class DisconnectStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(DisconnectStep.class);

   @Property
   @PropertyRequired(false)
   private volatile boolean force;

   public DisconnectStep()
   {
   }

   @Override
   protected void handleEvent(ConnectionLevelEvent event) throws OpenEngineException, InterruptedException
   {
      Connection<?> connection = event.getConnection();

      connection.disconnect(force);
   }

   @Override
   protected void handleEvent(EndpointLevelEvent event) throws OpenEngineException, InterruptedException
   {
      Endpoint endpoint = event.getEndpoint();
      ConnectionAdapter<?> connectionAdapter = endpoint.getConnectionAdapter();

      connectionAdapter.inactivate(force);
   }

   public boolean isForce()
   {
      return force;
   }

   public void setForce(boolean force)
   {
      this.force = force;
   }
}
