package com.cerner.fsi.oen.plugin.step.core.resetconnection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelException;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes(EndpointLevelEvent.class)
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.resetconnection.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.resetconnection.description")
public class ResetConnectionStep extends BaseStep
{
   @Property
   @PropertyRequired(false)
   private volatile boolean force;

   public ResetConnectionStep()
   {
   }

   @Override
   protected void handleEvent(EndpointLevelEvent event) throws OpenEngineException, InterruptedException
   {
      Endpoint endpoint = event.getEndpoint();
      ConnectionAdapter<?> connectionAdapter = endpoint.getConnectionAdapter();

      try
      {
         connectionAdapter.inactivate(force);
         connectionAdapter.activate();
      }
      catch (BaseEndpointLevelException e)
      {
         throw new ResetConnectionException(e, endpoint);
      }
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