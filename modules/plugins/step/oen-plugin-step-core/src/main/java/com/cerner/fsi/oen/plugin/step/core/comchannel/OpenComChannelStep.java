package com.cerner.fsi.oen.plugin.step.core.comchannel;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes({ ChannelLevelEvent.class, EndpointLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.opencomchannel.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.opencomchannel.description")
public class OpenComChannelStep extends BaseStep
{
   @Override
   protected void handleEvent(ChannelLevelEvent event) throws OpenEngineException, InterruptedException
   {
      ComChannel channel = event.getComChannel();

      channel.open();
   }

   @Override
   protected void handleEvent(EndpointLevelEvent event) throws OpenEngineException, InterruptedException
   {
      Endpoint endpoint = event.getEndpoint();

      for (ComChannel channel : endpoint.getRegisteredComChannels())
      {
         channel.open();
      }
   }
}
