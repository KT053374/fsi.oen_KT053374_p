package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.model.ChannelLevelObject;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;

public class DestinationMessageContext extends BaseAcknowledgableMessageContext implements WritableMessageContext,
      AcknowledgableMessageContext, ChannelLevelObject
{
   private final FlowMessageContext flowMessage;

   private final Conversation<?> conversation;

   private final String name;

   private volatile MessagePayload<?> writtenMessagePayload;

   DestinationMessageContext(FlowMessageContext flowMessage, MessageHeaders messageHeaders, Conversation<?> conversation)
   {
      super(MessageRole.DESTINATION, MessageDirection.SENDING, flowMessage.getMessageExchange(), messageHeaders);

      if (!(conversation.getEndpoint() instanceof DestinationEndpoint))
      {
         throw new IllegalArgumentException();
      }

      this.flowMessage = flowMessage;
      this.conversation = conversation;

      name = initName();
   }

   @Override
   protected String initName()
   {
      return "{MsgCtx-" + abrev(messageRole) + "-" + abrev(messageDirection) + "-SEQ-" + getMessageSequence() + ":"
            + getEndpoint().getName() + "<" + getMessageExchange().getName() + ">}";
   }

   @Override
   public String getName()
   {
      return name;
   }

   public FlowMessageContext getFlowMessage()
   {
      return flowMessage;
   }

   @Override
   public ComChannel getComChannel()
   {
      return flowMessage.getComChannel();
   }

   @Override
   public Conversation<?> getConversation()
   {
      return conversation;
   }

   @Override
   public Connection<?> getConnection()
   {
      return conversation.getConnection();
   }

   @Override
   public DestinationEndpoint getEndpoint()
   {
      return (DestinationEndpoint) conversation.getEndpoint();
   }

   @Override
   protected void doSeal()
   {
      messageHeaders.set(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_SEQUENCE, messageExchange.getAndIncrementSequence());
   }

   @Override
   public MessagePayload<?> getWrittenMessagePayload()
   {
      messageLock.lock();
      try
      {
         return writtenMessagePayload != null ? writtenMessagePayload : getMessagePayload();
      }
      finally
      {
         messageLock.unlock();
      }
   }

   @Override
   public void setWrittenMessagePayload(MessagePayload<?> sentMessagePayload)
   {
      messageLock.lock();
      try
      {
         this.writtenMessagePayload = sentMessagePayload;
      }
      finally
      {
         messageLock.unlock();
      }
   }
}
