package com.cerner.fsi.oen.model.router;

import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.model.comchannel.ComChannelTypeAwareConnectionAdapterDescriptor;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageNotSentException;
import com.cerner.fsi.oen.model.message.SendException;

public class Route
{
   public static final int DEFAULT_SEND_COUNT = 1;

   private final FlowMessageContext messageContext;

   private final DestinationEndpoint destinationEndpoint;

   private int sendCount;

   private SendException sendException;

   public Route(FlowMessageContext messageContext, DestinationEndpoint destinationEndpoint)
   {
      this(messageContext, destinationEndpoint, DEFAULT_SEND_COUNT);
   }

   public Route(FlowMessageContext messageContext, DestinationEndpoint destinationEndpoint, int sendCount)
   {
      this.messageContext = messageContext;
      this.destinationEndpoint = destinationEndpoint;
      this.sendCount = sendCount;
   }

   public String getDestinationName()
   {
      return destinationEndpoint.getName();
   }

   public int getSendCount()
   {
      return sendCount;
   }

   public void setSendCount(int sendCount)
   {
      this.sendCount = sendCount;
   }

   @Override
   public int hashCode()
   {
      return destinationEndpoint.getName().hashCode();
   }

   public Map<String, String> getEndpointProperties()
   {
      return destinationEndpoint.getEndpointProperties().getDescribedPropertiesStringMap();
   }

   public Map<String, String> getEndpointMetadata()
   {
      return new HashMap<String, String>(destinationEndpoint.getEndpointMetadata());
   }

   public Map<String, String> getConnectionProperties()
   {
      return destinationEndpoint.getConnectionAdapter().getConnectionProperties().getDescribedPropertiesStringMap();
   }

   public Map<String, String> getProtocolProperties()
   {
      return destinationEndpoint.getActiveProtocol().getDescribedPropertiesStringMap();
   }

   public String getConnectionType()
   {
      return messageContext.getOenContext().getClassMappings().get(destinationEndpoint.getConnectionAdapter().getType());
   }

   public String getChannelType()
   {
      ConnectionAdapter<?> connectionAdapter = destinationEndpoint.getConnectionAdapter();
      return connectionAdapter instanceof ComChannelTypeAwareConnectionAdapterDescriptor ? ((ComChannelTypeAwareConnectionAdapterDescriptor) connectionAdapter).getChannelType()
            : null;
   }

   public void sendMessage() throws SendException, MessageNotSentException, InterruptedException
   {
      try
      {
         destinationEndpoint.send(messageContext);
      }
      catch (SendException e)
      {
         if (isAllowPartialRouting())
         {
            sendException = e;
         }
         else
         {
            throw e;
         }
      }
   }

   private boolean isAllowPartialRouting()
   {
      Router<?> router = messageContext.getComChannel().getRouter();
      return router != null ? router.isAllowPartialRouting() : false;
   }

   SendException getSendException()
   {
      return sendException;
   }

   DestinationEndpoint getDestinationEndpoint()
   {
      return destinationEndpoint;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof Route)
      {
         Route that = (Route) obj;
         return this.destinationEndpoint.equals(that.destinationEndpoint);
      }

      return false;
   }

   @Override
   public String toString()
   {
      return destinationEndpoint.toString();
   }
}