package com.cerner.fsi.oen.plugin.step.core.comchannel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes({ ChannelLevelEvent.class, EndpointLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.closecomchannel.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.closecomchannel.description")
public class CloseComChannelStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(CloseComChannelStep.class);

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      closeChannel(event.getComChannel());
   }

   @Override
   protected void handleEvent(ChannelLevelEvent event) throws OpenEngineException, InterruptedException
   {
      closeChannel(event.getComChannel());
   }

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      MessageContext messageContext = event.getMessageContext();

      FlowMessageContext flowMessage = MessageContextUtils.getFlowMessage(messageContext);
      if (flowMessage != null)
      {
         ComChannel channel = flowMessage.getComChannel();
         if (channel != null)
         {
            channel.close();
            return;
         }
      }

      closeEndpointChannels(messageContext.getEndpoint());
   }

   @Override
   protected void handleEvent(EndpointLevelEvent event) throws OpenEngineException, InterruptedException
   {
      closeEndpointChannels(event.getEndpoint());
   }

   private void closeChannel(ComChannel channel) throws InterruptedException
   {
      if (channel != null)
      {
         channel.close();
      }
   }

   private void closeEndpointChannels(Endpoint endpoint) throws InterruptedException
   {
      if (endpoint != null)
      {
         for (ComChannel channel : endpoint.getRegisteredComChannels())
         {
            channel.close();
         }
      }
   }
}
