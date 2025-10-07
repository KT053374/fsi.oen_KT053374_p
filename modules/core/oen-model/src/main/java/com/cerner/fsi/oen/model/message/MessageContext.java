package com.cerner.fsi.oen.model.message;

import java.util.List;
import java.util.UUID;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;

public interface MessageContext extends Nameable, OenContextual
{
   public enum MessageRole
   {
      SOURCE,
      ACK,
      FLOW,
      DESTINATION;

      public MessageDirection direction()
      {
         switch (this)
         {
            case SOURCE:
               return MessageDirection.RECEIVING;
            case DESTINATION:
               return MessageDirection.SENDING;
            default:
               return null;
         }
      }

      public MessageDirection ackDirection()
      {
         MessageDirection direction = direction();
         return direction != null ? direction.inverse() : null;
      }
   }

   public enum MessageDirection
   {
      SENDING,
      RECEIVING;

      public MessageDirection inverse()
      {
         return MessageDirection.RECEIVING.equals(this) ? MessageDirection.SENDING : MessageDirection.RECEIVING;
      }
   }

   void seal();

   boolean isSealed();

   MessageRole getMessageRole();

   MessageDirection getMessageDirection();

   MessageExchange getMessageExchange();

   MessageHeaders getMessageHeaders();

   MessagePayload<?> getMessagePayload();

   List<MessagePayload<?>> getMessagePayloadHistory();

   MessagePayload<?> getOriginalMessagePayload();

   void transformMessagePayload(MessagePayload<?> messagePayload);

   UUID getId();

   Conversation<?> getConversation();

   Connection<?> getConnection();

   Endpoint getEndpoint();

   boolean pauseUntilSealed(long timeout) throws InterruptedException;

   void addMessageContextCallback(MessageContextCallback callback);

   void removeMessageContextCallback(MessageContextCallback callback);

}