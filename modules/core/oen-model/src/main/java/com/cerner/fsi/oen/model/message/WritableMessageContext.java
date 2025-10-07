package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.model.message.payload.MessagePayload;

public interface WritableMessageContext extends MessageContext, SequencedMessageContext
{
   MessagePayload<?> getWrittenMessagePayload();

   void setWrittenMessagePayload(MessagePayload<?> sentMessagePayload);
}
