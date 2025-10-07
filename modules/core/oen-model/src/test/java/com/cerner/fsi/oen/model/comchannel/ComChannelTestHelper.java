package com.cerner.fsi.oen.model.comchannel;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.context.TestOenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;

public class ComChannelTestHelper
{
   public static String DEFAULT_TEST_CHANNEL_NAME = "testChannel";

   public static int createCount = 1;

   public static class ComChannelBuilder
   {
      protected OenContext oenContext;

      protected String contextName;

      protected String channelName;

      protected String channelType;

      protected int sourceEndpointCount;

      protected int destinationEndpointCount;

      public ComChannelBuilder oenContext(OenContext oenContext)
      {
         this.oenContext = oenContext;
         return this;
      }

      public ComChannelBuilder contextName(String contextName)
      {
         this.contextName = contextName;
         return this;
      }

      public ComChannelBuilder channelName(String channelName)
      {
         this.channelName = channelName;
         return this;
      }

      public ComChannelBuilder channelType(String channelType)
      {
         this.channelType = channelType;
         return this;
      }

      public ComChannelBuilder sourceEndpointCount(int sourceEndpointCount)
      {
         this.sourceEndpointCount = sourceEndpointCount;
         return this;
      }

      public ComChannelBuilder destinationEndpointCount(int destinationEndpointCount)
      {
         this.destinationEndpointCount = destinationEndpointCount;
         return this;
      }

      public ComChannel build()
      {
         if (oenContext == null)
         {
            final String contextName = this.contextName != null ? this.contextName : TestOenContext.DEFAULT_TEST_CONTEXT_NAME;
            oenContext = OenContextTestHelper.getOenContext(contextName);
         }

         ComChannelImpl channel = new ComChannelImpl(oenContext);

         final String channelName = this.channelName != null ? this.channelName : DEFAULT_TEST_CHANNEL_NAME + createCount;
         channel.setName(channelName);

         for (int i = 0; i < sourceEndpointCount; i++)
         {
            SourceEndpoint sourceEndpoint = new EndpointTestHelper.SourceEndpointBuilder().build();
            channel.addEndpoint(sourceEndpoint);
            sourceEndpoint.register(channel);
         }

         for (int i = 0; i < destinationEndpointCount; i++)
         {
            DestinationEndpoint destinationEndpoint = new EndpointTestHelper.DestinationEndpointBuilder().build();
            channel.addEndpoint(destinationEndpoint);
            destinationEndpoint.register(channel);
         }

         createCount++;

         return channel;
      }
   }
}
