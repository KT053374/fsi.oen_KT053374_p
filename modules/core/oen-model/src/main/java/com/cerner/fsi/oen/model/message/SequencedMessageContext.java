package com.cerner.fsi.oen.model.message;

public interface SequencedMessageContext extends MessageContext
{
   Integer getMessageSequence();
}
