package com.cerner.fsi.oen.model.event.framework.notification;

import java.io.Serializable;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.stats.util.ComChannelStatsStateConverter;
import com.cerner.fsi.oen.model.stats.util.EndpointStatsStateConverter;
import com.cerner.fsi.oen.stats.ComChannelStats;
import com.cerner.fsi.oen.stats.EndpointStats;
import com.cerner.fsi.oen.stats.OenNotification;
import com.cerner.fsi.oen.stats.ProcessStats;

public class NotificationBuilder
{
   private ClassMappings classMappings;

   public NotificationBuilder(ClassMappings classMappings)
   {
      this.classMappings = classMappings;
   }

   public OenNotification create(OpenEngineEvent event)
   {
      final Serializable attachment;

      if (event instanceof ProcessLevelEvent)
      {
         attachment = createProcessStats((ProcessLevelEvent) event);
      }
      else if (event instanceof EndpointLevelEvent)
      {
         attachment = createEndpointStats((EndpointLevelEvent) event);
      }
      else if (event instanceof ChannelLevelEvent)
      {
         attachment = createComChannelStats((ChannelLevelEvent) event);
      }
      else
      {
         attachment = null;
      }

      return new OenNotification(attachment, classMappings.get(event.getClass()));
   }

   private ProcessStats createProcessStats(ProcessLevelEvent event)
   {
      ProcessStats processStats = new ProcessStats();
      processStats.setEndpointStats(createEndpointStats(event.getSourceEndpoint()));
      processStats.setComChannelStats(createComChannelStats(event.getComChannel()));

      return processStats;
   }

   private EndpointStats createEndpointStats(EndpointLevelEvent event)
   {
      return createEndpointStats(event.getEndpoint());
   }

   private EndpointStats createEndpointStats(Endpoint endpoint)
   {
      EndpointStats endpointStats = new EndpointStats();
      endpointStats.setName(endpoint.getName());
      endpointStats.setActiveState(endpoint.isActive());
      endpointStats.setState(EndpointStatsStateConverter.convertConnectionState(endpoint));
      endpointStats.setPendingMessagesCount(endpoint.getConnectionAdapter().getPendingMessagesCount());
      endpointStats.setLastReceivedTime(endpoint.isSource() ? ((SourceEndpoint) endpoint).getLastReceivedTimestamp()
            : Endpoint.INT_VALUE_NOT_SET);
      endpointStats.setLastSentTime(endpoint.isDestination() ? ((DestinationEndpoint) endpoint).getLastSentTimestamp()
            : Endpoint.INT_VALUE_NOT_SET);
      endpointStats.setError(endpoint.isError());

      return endpointStats;
   }

   private ComChannelStats createComChannelStats(ChannelLevelEvent event)
   {
      return createComChannelStats(event.getComChannel());
   }

   private ComChannelStats createComChannelStats(ComChannel channel)
   {
      ComChannelStats comChannelStats = new ComChannelStats();
      comChannelStats.setName(channel.getName());
      comChannelStats.setState(ComChannelStatsStateConverter.convertComChannelState(channel));
      comChannelStats.setNumMessageProcessed(channel.getProcessedMessagesCount());
      comChannelStats.setError(channel.isError());
      comChannelStats.setLastSubmittedTime(channel.getLastSubmittedMessageTime());
      comChannelStats.setLastCompletedTime(channel.getLastProcessedMessageTime());

      return comChannelStats;
   }
}
