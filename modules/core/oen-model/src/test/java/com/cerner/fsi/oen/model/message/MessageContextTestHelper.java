package com.cerner.fsi.oen.model.message;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadTypeConverter;

public class MessageContextTestHelper
{
   private static abstract class BaseMessageContextBuilder<B extends BaseMessageContextBuilder<B>>
   {
      protected Map<String, Object> headers;

      protected Object payload;

      protected Class<?> payloadType;

      protected List<MessagePayloadTypeConverter<?, ?>> typeConverters;

      public B headers(Map<String, Object> headers)
      {
         this.headers = headers;
         return self();
      }

      public B payload(Object payload)
      {
         this.payload = payload;
         this.payloadType = payloadType != null ? payloadType : payload.getClass();
         return self();
      }

      public B payloadType(Class<?> payloadType)
      {
         this.payloadType = payloadType;
         return self();
      }

      public B typeConverters(MessagePayloadTypeConverter<?, ?>... typeConverters)
      {
         this.typeConverters = typeConverters != null ? Arrays.asList(typeConverters) : null;
         return self();
      }

      protected abstract B self();

      public abstract MessageContext build();

      protected void setupChannel(ComChannel comChannel, Endpoint endpoint)
      {
         EndpointTestHelper.register(endpoint, comChannel);
      }

      protected void activateEndpoint(Endpoint endpoint)
      {
         EndpointTestHelper.activate(endpoint);
      }

      protected Conversation<?> connect(Endpoint endpoint)
      {
         return EndpointTestHelper.connect(endpoint.getConnectionAdapter());
      }
   }

   private static abstract class BaseSourceMessageContextBuilder<B extends BaseSourceMessageContextBuilder<B>> extends
         BaseMessageContextBuilder<B>
   {
      protected ComChannel comChannel;

      protected SourceEndpoint sourceEndpoint;

      protected MessageExchange messageExchange;

      public B comChannel(ComChannel comChannel)
      {
         this.comChannel = comChannel;
         return self();
      }

      public B sourceEndpoint(SourceEndpoint sourceEndpoint)
      {
         this.sourceEndpoint = sourceEndpoint;
         return self();
      }

      public B messageExchange(MessageExchange messageExchange)
      {
         this.messageExchange = messageExchange;
         return self();
      }

      @SuppressWarnings("unchecked")
      @Override
      protected B self()
      {
         return (B) this;
      }
   }

   public static class SourceMessageContextBuilder extends BaseSourceMessageContextBuilder<SourceMessageContextBuilder>
   {
      public SourceMessageContext build()
      {
         final ComChannel comChannel;
         if (this.comChannel != null)
         {
            comChannel = this.comChannel;
         }
         else
         {
            comChannel = new ComChannelTestHelper.ComChannelBuilder().build();
         }

         final SourceEndpoint sourceEndpoint;
         if (this.sourceEndpoint != null)
         {
            sourceEndpoint = this.sourceEndpoint;
         }
         else
         {
            sourceEndpoint = new EndpointTestHelper.SourceEndpointBuilder().build();
         }

         setupChannel(comChannel, sourceEndpoint);
         activateEndpoint(sourceEndpoint);

         final MessageExchange messageExchange;
         if (this.messageExchange != null)
         {
            messageExchange = this.messageExchange;
         }
         else
         {
            final Conversation<?> conversation = connect(sourceEndpoint);
            messageExchange = new MessageExchange(conversation);
         }

         final SourceMessageContext messageContext = messageExchange.createSourceMessage(headers);
         messageContext.transformMessagePayload(MessagePayloadBuilder.createUnchecked(payloadType, payload, typeConverters));
         messageContext.seal();

         return messageContext;
      }
   }

   private static abstract class BaseFlowMessageContextBuilder<B extends BaseFlowMessageContextBuilder<B>> extends
         BaseSourceMessageContextBuilder<B>
   {
      protected SourceMessageContext sourceMessage;

      public B sourceMessage(SourceMessageContext sourceMessage)
      {
         this.sourceMessage = sourceMessage;
         return self();
      }

      @SuppressWarnings("unchecked")
      @Override
      protected B self()
      {
         return (B) this;
      }
   }

   public static class FlowMessageContextBuilder extends BaseFlowMessageContextBuilder<FlowMessageContextBuilder>
   {
      @Override
      public FlowMessageContext build()
      {
         final ComChannel comChannel;
         if (this.comChannel != null)
         {
            comChannel = this.comChannel;
         }
         else
         {
            comChannel = new ComChannelTestHelper.ComChannelBuilder().build();
         }

         final SourceMessageContext sourceMessage;
         if (this.sourceMessage != null)
         {
            sourceMessage = this.sourceMessage;
         }
         else
         {
            sourceMessage = new SourceMessageContextBuilder().comChannel(comChannel)
                  .sourceEndpoint(sourceEndpoint)
                  .messageExchange(messageExchange)
                  .build();
         }

         final MessageExchange messageExchange = sourceMessage.getMessageExchange();

         final FlowMessageContext messageContext = messageExchange.createFlowMessage(sourceMessage, comChannel);
         messageContext.getMessageHeaders().setAll(headers);
         messageContext.transformMessagePayload(MessagePayloadBuilder.createUnchecked(payloadType, payload, typeConverters));
         messageContext.seal();

         return messageContext;
      }
   }

   private static abstract class BaseDestinationMessageContextBuilder<B extends BaseDestinationMessageContextBuilder<B>> extends
         BaseFlowMessageContextBuilder<B>
   {
      protected DestinationEndpoint destinationEndpoint;

      protected FlowMessageContext flowMessage;

      @SuppressWarnings("unchecked")
      @Override
      protected B self()
      {
         return (B) this;
      }

      public B destinationEndpoint(DestinationEndpoint destinationEndpoint)
      {
         this.destinationEndpoint = destinationEndpoint;
         return self();
      }

      public B flowMessage(FlowMessageContext flowMessage)
      {
         this.flowMessage = flowMessage;
         return self();
      }
   }

   public static class DestinationMessageContextBuilder extends
         BaseDestinationMessageContextBuilder<DestinationMessageContextBuilder>
   {
      @Override
      public DestinationMessageContext build()
      {
         final ComChannel comChannel;
         if (this.comChannel != null)
         {
            comChannel = this.comChannel;
         }
         else
         {
            comChannel = new ComChannelTestHelper.ComChannelBuilder().build();
         }

         final DestinationEndpoint destinationEndpoint;
         if (this.destinationEndpoint != null)
         {
            destinationEndpoint = this.destinationEndpoint;
         }
         else
         {
            destinationEndpoint = new EndpointTestHelper.DestinationEndpointBuilder().build();
         }

         setupChannel(comChannel, destinationEndpoint);
         activateEndpoint(destinationEndpoint);

         final FlowMessageContext flowMessage;
         if (this.flowMessage != null)
         {
            flowMessage = this.flowMessage;
         }
         else
         {
            flowMessage = new FlowMessageContextBuilder().comChannel(comChannel)
                  .sourceEndpoint(sourceEndpoint)
                  .messageExchange(messageExchange)
                  .sourceMessage(sourceMessage)
                  .build();
         }

         final Conversation<?> conversation = connect(destinationEndpoint);
         final MessageExchange messageExchange = flowMessage.getMessageExchange();

         final DestinationMessageContext messageContext = messageExchange.createDestinationMessage(flowMessage, conversation);
         messageContext.getMessageHeaders().setAll(headers);
         messageContext.transformMessagePayload(MessagePayloadBuilder.createUnchecked(payloadType, payload, typeConverters));
         messageContext.seal();

         return messageContext;
      }
   }

   public static class SourceAckMessageContextBuilder extends BaseSourceMessageContextBuilder<SourceAckMessageContextBuilder>
   {
      protected SourceMessageContext sourceMessage;

      public SourceAckMessageContextBuilder sourceMessage(SourceMessageContext sourceMessage)
      {
         this.sourceMessage = sourceMessage;
         return this;
      }

      @Override
      public AckMessageContext build()
      {
         final SourceMessageContext sourceMessage;
         if (this.sourceMessage != null)
         {
            sourceMessage = this.sourceMessage;
         }
         else
         {
            sourceMessage = new SourceMessageContextBuilder().sourceEndpoint(sourceEndpoint)
                  .messageExchange(messageExchange)
                  .build();
         }

         final MessageExchange messageExchange = sourceMessage.getMessageExchange();

         final AckMessageContext messageContext = messageExchange.createAckMessage(sourceMessage, headers);
         messageContext.transformMessagePayload(MessagePayloadBuilder.createUnchecked(payloadType, payload, typeConverters));
         messageContext.seal();

         return messageContext;
      }
   }

   public static class DestinationAckMessageContextBuilder extends
         BaseDestinationMessageContextBuilder<DestinationAckMessageContextBuilder>
   {
      protected DestinationMessageContext destinationMessage;

      public DestinationAckMessageContextBuilder destinationMessage(DestinationMessageContext destinationMessage)
      {
         this.destinationMessage = destinationMessage;
         return this;
      }

      @Override
      public AckMessageContext build()
      {
         final DestinationMessageContext destinationMessage;
         if (this.destinationMessage != null)
         {
            destinationMessage = this.destinationMessage;
         }
         else
         {
            destinationMessage = new DestinationMessageContextBuilder().sourceEndpoint(sourceEndpoint)
                  .messageExchange(messageExchange)
                  .sourceMessage(sourceMessage)
                  .comChannel(comChannel)
                  .flowMessage(flowMessage)
                  .build();
         }

         final MessageExchange messageExchange = destinationMessage.getMessageExchange();

         final AckMessageContext messageContext = messageExchange.createAckMessage(destinationMessage, headers);
         messageContext.transformMessagePayload(MessagePayloadBuilder.createUnchecked(payloadType, payload, typeConverters));
         messageContext.seal();

         return messageContext;
      }
   }
}
