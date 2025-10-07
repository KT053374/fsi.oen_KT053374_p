package com.cerner.fsi.oen.model;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.message.MessageContext;

public interface MessageLevelObject extends Nameable
{
   MessageContext getMessageContext();
}
