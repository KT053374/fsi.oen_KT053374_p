package com.cerner.fsi.oen.model.connection.conversation.async;

import com.cerner.fsi.oen.model.connection.AsynchronousConnectionAdapter;
import com.cerner.fsi.oen.model.connection.conversation.PushBasedConversation;

public interface AsynchronousConversation<C extends AsynchronousConnectionAdapter<?>> extends PushBasedConversation<C>
{
}
