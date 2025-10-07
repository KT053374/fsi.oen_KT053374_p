package com.cerner.fsi.oen.model.message;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;

public class MessageExchange implements OenContextual, Nameable
{
   private static final Logger log = LoggerFactory.getLogger(MessageExchange.class);

   private final UUID exchangeId;

   private final String name;

   private final Conversation<?> sourceConversation;

   private final AtomicInteger nextSequence = new AtomicInteger(0);

   private final MessageHeaders messageHeaders;

   private final UUID linkedId;

   public MessageExchange(Conversation<?> sourceConversation)
   {
      this(sourceConversation, null, new HashMap<String, Object>());
   }

   public MessageExchange(Conversation<?> sourceConversation, String messageClass, Map<String, Object> headers)
   {
      this.sourceConversation = sourceConversation;
      this.messageHeaders = new MessageHeaders(headers);

      // Message class is not carried between message exchanges.
      messageHeaders.clear(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_CLASS);
      if (messageClass != null)
      {
         messageHeaders.set(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_CLASS, messageClass);
      }

      final String messageId = (String) messageHeaders.get(MessageHeaders.MESSAGE_HEADER_MESSAGE_ID);
      final Integer messageSequence = (Integer) messageHeaders.get(MessageHeaders.MESSAGE_HEADER_MESSAGE_SEQUENCE);

      // Message sequence is not carried between message exchanges.
      messageHeaders.clear(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_SEQUENCE);

      UUID identifier = null;
      UUID linked = null;

      if (messageId != null)
      {
         UUID existingIdentifier = null;
         try
         {
            existingIdentifier = UUID.fromString(messageId);
         }
         catch (IllegalArgumentException e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }
         }

         if (existingIdentifier != null)
         {
            // If the message sequence is nonexistant or just pre-initialized to 0, then the
            // existing identifier is assumed to be pre-initialized and not yet consumed.
            // (Note: pre-initialized identifiers may be passed in by applications that call
            // OpenEngine in order to link to the transaction.)
            if (messageSequence == null || messageSequence == 0)
            {
               identifier = existingIdentifier;
            }
            // The existing identifier has been consumed by a previous message, but it should be
            // linked to the current one.
            else
            {
               linked = existingIdentifier;
               messageHeaders.set(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_ID_LINKED, existingIdentifier.toString());
            }
         }
      }

      // Generate a new identifier if a pre-initialized existing identifier was not found.
      if (identifier == null)
      {
         identifier = UUID.randomUUID();
      }

      messageHeaders.set(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_ID, identifier.toString());
      exchangeId = identifier;
      linkedId = linked;

      name = "{MsgExchg-" + exchangeId + ":" + sourceConversation.getEndpoint().getName() + "}";
   }

   public synchronized SourceMessageContext createSourceMessage(Map<String, Object> headers)
   {
      MessageHeaders messageHeaders = new MessageHeaders(headers);
      initMessageHeaders(messageHeaders);

      SourceMessageContext sourceMessageContext = new SourceMessageContext(this, messageHeaders);

      return sourceMessageContext;
   }

   public synchronized FlowMessageContext createFlowMessage(SourceMessageContext sourceMessage, ComChannel comChannel)
   {
      MessageHeaders messageHeaders = new MessageHeaders(sourceMessage.getMessageHeaders().getAll(false));
      initMessageHeaders(messageHeaders);

      FlowMessageContext flowMessageContext = new FlowMessageContext(sourceMessage, messageHeaders, comChannel);

      return flowMessageContext;
   }

   public synchronized FlowMessageContext createFlowMessage(FlowMessageContext splitParentMessage)
   {
      return createFlowMessage(splitParentMessage, null, null);
   }

   public synchronized FlowMessageContext createFlowMessage(FlowMessageContext splitParentMessage, Map<String, Object> headers,
         MessagePayload<?> messagePayload)
   {
      return createFlowMessage(splitParentMessage, headers, messagePayload, null);
   }

   public synchronized FlowMessageContext createFlowMessage(FlowMessageContext splitParentMessage, Map<String, Object> headers,
         MessagePayload<?> messagePayload, String label)
   {
      MessageHeaders messageHeaders = new MessageHeaders(splitParentMessage.getMessageHeaders().getAll(false));
      initMessageHeaders(messageHeaders);

      messageHeaders.setAll(headers);

      FlowMessageContext flowMessageContext = new FlowMessageContext(splitParentMessage, messageHeaders, messagePayload, label);

      return flowMessageContext;
   }

   public synchronized DestinationMessageContext createDestinationMessage(FlowMessageContext flowMessage,
         Conversation<?> conversation)
   {
      MessageHeaders messageHeaders = new MessageHeaders(flowMessage.getMessageHeaders().getAll(false));
      initMessageHeaders(messageHeaders);

      DestinationMessageContext destinationMessageContext = new DestinationMessageContext(flowMessage, messageHeaders, conversation);

      return destinationMessageContext;
   }

   public synchronized AckMessageContext createAckMessage(AcknowledgableMessageContext ackSubjectMessage,
         Map<String, Object> headers)
   {
      MessageHeaders messageHeaders = new MessageHeaders(headers);
      initMessageHeaders(messageHeaders);

      AckMessageContext ackMessageContext = new AckMessageContext(ackSubjectMessage, messageHeaders);

      return ackMessageContext;
   }

   private void initMessageHeaders(MessageHeaders messageHeaders)
   {
      messageHeaders.setParent(this.messageHeaders);
   }

   int getAndIncrementSequence()
   {
      return nextSequence.getAndIncrement();
   }

   public MessageHeaders getMessageHeaders()
   {
      return messageHeaders;
   }

   public Conversation<?> getSourceConversation()
   {
      return sourceConversation;
   }

   public Connection<?> getSourceConnection()
   {
      return sourceConversation.getConnection();
   }

   public SourceEndpoint getSourceEndpoint()
   {
      return (SourceEndpoint) sourceConversation.getEndpoint();
   }

   public UUID getId()
   {
      return exchangeId;
   }

   public UUID getLinkedId()
   {
      return linkedId;
   }

   @Override
   public String getName()
   {
      return name;
   }

   public String getMessageId()
   {
      return (String) messageHeaders.get(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_ID);
   }

   public String getLinkedMessageId()
   {
      return (String) messageHeaders.get(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_ID_LINKED);
   }

   public int getNextSequence()
   {
      return nextSequence.get();
   }

   @Override
   public OenContext getOenContext()
   {
      return sourceConversation.getOenContext();
   }

   @Override
   public String toString()
   {
      return "MessageExchange [exchangeId=" + exchangeId + ", name=" + name + ", sourceConversation="
            + sourceConversation.getName() + ", nextSequence=" + nextSequence + ", messageHeaders=" + messageHeaders
            + ", linkedId=" + linkedId + "]";
   }

}
