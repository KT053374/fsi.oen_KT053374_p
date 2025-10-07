package com.cerner.fsi.oen.model.message;

import java.util.List;

import com.cerner.fsi.oen.model.message.payload.MessagePayload;

public interface AcknowledgableMessageContext extends MessageContext, SequencedMessageContext
{
   MessagePayload<?> getAckMessagePayload();

   List<MessagePayload<?>> getAckMessagePayloadHistory();

   MessagePayload<?> getOriginalAckMessagePayload();

   void transformAckMessagePayload(MessagePayload<?> ackMessagePayload);

   AckMessageContext getAckMessageContext();
}