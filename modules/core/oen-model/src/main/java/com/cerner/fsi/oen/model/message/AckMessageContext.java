package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;

public class AckMessageContext extends BaseMessageContext implements WritableMessageContext
{
   private final AcknowledgableMessageContext ackSubjectMessage;

   private final String name;

   private volatile MessagePayload<?> writtenMessagePayload;

   AckMessageContext(AcknowledgableMessageContext ackSubjectMessage, MessageHeaders messageHeaders)
   {
      super(MessageRole.ACK, ackSubjectMessage.getMessageDirection().inverse(), ackSubjectMessage.getMessageExchange(),
            messageHeaders);

      this.ackSubjectMessage = ackSubjectMessage;

      if (ackSubjectMessage instanceof DestinationMessageContext)
      {
         messageHeaders.merge(((DestinationMessageContext) ackSubjectMessage).getFlowMessage().getMessageHeaders());
      }

      ((BaseAcknowledgableMessageContext) ackSubjectMessage).setAckMessageContext(this);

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

   public AcknowledgableMessageContext getAckSubjectMessage()
   {
      return ackSubjectMessage;
   }

   @Override
   public Conversation<?> getConversation()
   {
      return ackSubjectMessage.getConversation();
   }

   @Override
   public Connection<?> getConnection()
   {
      return ackSubjectMessage.getConnection();
   }

   @Override
   public Endpoint getEndpoint()
   {
      return ackSubjectMessage.getEndpoint();
   }

   @Override
   protected void doSeal()
   {
      messageHeaders.set(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_SEQUENCE, messageExchange.getAndIncrementSequence());
   }

   public void nack()
   {
      messageLock.lock();
      try
      {
         if (isNacked())
         {
            return;
         }

         messageState |= MESSAGE_STATE_FLAG_NACKED;
      }
      finally
      {
         messageLock.unlock();
      }
   }

   public boolean isNacked()
   {
      return (messageState & MESSAGE_STATE_FLAG_NACKED) > 0;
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
         if (sentMessagePayload != null || MessageDirection.RECEIVING.equals(messageDirection))
         {
            throw new IllegalStateException();
         }
         this.writtenMessagePayload = sentMessagePayload;
      }
      finally
      {
         messageLock.unlock();
      }
   }
}
