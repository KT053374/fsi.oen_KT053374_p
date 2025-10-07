package com.cerner.fsi.oen.model.connection.conversation;

import com.cerner.fsi.oen.model.connection.PushBasedConnectionAdapter;
import com.cerner.fsi.oen.model.work.OenWork;

public interface PushBasedConversation<C extends PushBasedConnectionAdapter<?>> extends Conversation<C>
{
   void setReceiveWork(OenWork receiveWork);

   OenWork getReceiveWork();
}
