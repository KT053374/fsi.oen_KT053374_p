package com.cerner.fsi.oen.queue.model;

import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.comchannel.ComChannelReference;
import com.cerner.fsi.oen.model.endpoint.EndpointReference;

public class ManagedQueueListenerUtil
{
   private static final Logger log = LoggerFactory.getLogger(ManagedQueueListenerUtil.class);

   public static String deriveListenerAlias(EndpointReference endpoint)
   {
      Set<? extends ComChannelReference> comChannelSet = endpoint.getRegisteredComChannels();

      final boolean endpointIsDedicated = endpoint.isDedicated();
      final boolean endpointIsSource = endpoint.isSource();
      final int channelCount = comChannelSet == null ? 0 : comChannelSet.size();

      if (log.isTraceEnabled())
      {
         log.trace("[endpoint.isDedicated() = " + endpointIsDedicated + "], [endpoint instanceof SourceEndpoint = "
               + endpointIsSource + "], [endpoint.getAllRegisteredComChannels().size() = " + channelCount + "]");
      }

      if (!(endpointIsDedicated && endpointIsSource && channelCount == 1))
      {
         return null;
      }

      return comChannelSet == null ? null : comChannelSet.iterator().next().getName();
   }
}
