package com.cerner.fsi.oen.model.event.util;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.ConnectionLevelEvent;
import com.cerner.fsi.oen.model.event.ConversationLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;

public abstract class EventContextBuilder
{
   public static String buildContext(OpenEngineEvent event)
   {
      StringBuilder context = new StringBuilder();

      context.append("[key = ");
      context.append(event.getSubscriptionKey());

      if (event instanceof ProcessLevelEvent)
      {
         MessageContext messageContext = ((ProcessLevelEvent) event).getMessageContext();

         context.append(", msg = ");
         context.append(messageContext != null ? messageContext.getName() : null);
      }
      else if (event instanceof MessageLevelEvent)
      {
         MessageContext messageContext = ((MessageLevelEvent) event).getMessageContext();

         context.append(", msg = ");
         context.append(messageContext != null ? messageContext.getName() : null);
      }
      else if (event instanceof ConversationLevelEvent)
      {
         Conversation<?> conversation = ((ConversationLevelEvent) event).getConversation();

         context.append(", conv = ");
         context.append(conversation != null ? conversation.getName() : null);
      }
      else if (event instanceof ConnectionLevelEvent)
      {
         Connection<?> connection = ((ConnectionLevelEvent) event).getConnection();

         context.append(", conn = ");
         context.append(connection != null ? connection.getName() : null);
      }
      else if (event instanceof EndpointLevelEvent)
      {
         Endpoint endpoint = ((EndpointLevelEvent) event).getEndpoint();

         context.append(", endpt = ");
         context.append(endpoint != null ? endpoint.getName() : null);
      }
      else if (event instanceof ChannelLevelEvent)
      {
         ComChannel channel = ((ChannelLevelEvent) event).getComChannel();

         context.append(", chann = ");
         context.append(channel != null ? channel.getName() : null);
      }
      else
      {
         OenContext oenContext = event.getOenContext();

         context.append(", oen = ");
         context.append(oenContext.getName());
      }

      context.append("]");

      return context.toString();
   }
}
