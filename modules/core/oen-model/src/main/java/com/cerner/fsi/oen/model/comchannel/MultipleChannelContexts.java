package com.cerner.fsi.oen.model.comchannel;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.model.endpoint.EndpointReference;

/**
 * Identifies an endpoint level object that belongs to a non-dedicated endpoint and as a result must deal with contextual data
 * across many different channels.
 */
public interface MultipleChannelContexts
{
   void openChannelContexts();

   void closeChannelContexts();

   ChannelContext getContext(String channelName);

   boolean isChannelContextOpen(String channelName);

   Collection<String> getChannelContextNames();

   Collection<? extends ChannelContext> getChannelContexts();

   abstract class MultipleChannelContextsSupport<C extends ChannelContext> implements MultipleChannelContexts
   {
      private static final Logger log = LoggerFactory.getLogger(MultipleChannelContextsSupport.class);

      private final EndpointReference endpoint;

      private final Map<String, C> channelContexts = new HashMap<String, C>();

      private boolean open;

      public MultipleChannelContextsSupport(EndpointReference endpoint)
      {
         this.endpoint = endpoint;
      }

      public synchronized void openChannelContexts()
      {
         if (open)
         {
            return;
         }

         for (ComChannelReference channel : endpoint.getRegisteredComChannels())
         {
            openChannelContext(channel.getName());
         }

         open = true;
      }

      private void openChannelContext(String channelName)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.comchannel.open_channel_context", endpoint, channelName));
         }

         C channelContext = channelContexts.get(channelName);

         if (channelContext == null)
         {
            channelContext = createChannelContext();
            channelContexts.put(channelName, channelContext);
         }

         channelContext.open = true;

         if (log.isDebugEnabled())
         {
            log.debug(OenCommonI18n.get("oen.comchannel.open_channel_context.complete", endpoint, channelName));
         }
      }

      protected abstract C createChannelContext();

      public synchronized C getContext(String channelName)
      {
         if (!open)
         {
            throw new IllegalStateException();
         }

         C channelContext = channelContexts.get(channelName);
         if (!isChannelContextOpen(channelContext))
         {
            throw new IllegalArgumentException(OenCommonI18n.get("oen.comchannel.err.channel_context_not_open", endpoint,
                  channelName));
         }

         return channelContext;
      }

      public synchronized boolean isChannelContextOpen(String channelName)
      {
         if (!open)
         {
            throw new IllegalStateException();
         }

         return isChannelContextOpen(channelContexts.get(channelName));
      }

      private boolean isChannelContextOpen(ChannelContext channelContext)
      {
         return channelContext != null && channelContext.open;
      }

      public synchronized Collection<String> getChannelContextNames()
      {
         if (!open)
         {
            throw new IllegalStateException();
         }

         return channelContexts.keySet();
      }

      public synchronized Collection<C> getChannelContexts()
      {
         if (!open)
         {
            throw new IllegalStateException();
         }

         return channelContexts.values();
      }

      public synchronized void closeChannelContexts()
      {
         if (!open)
         {
            return;
         }

         for (ChannelContext channelContext : channelContexts.values())
         {
            channelContext.open = false;
            channelContext.closeData();
         }

         open = false;
      }

      public boolean isOpen()
      {
         return open;
      }
   }

   class ChannelContext
   {
      boolean open;

      protected void closeData()
      {
      }
   }
}
