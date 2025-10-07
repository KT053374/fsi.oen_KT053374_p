package com.cerner.fsi.oen.model.connection.conversation;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.PushBasedConnectionAdapter;
import com.cerner.fsi.oen.model.work.OenWork;

public abstract class BasePushBasedConversation<C extends PushBasedConnectionAdapter<?>> extends BaseConversation<C> implements
      PushBasedConversation<C>
{
   protected volatile OenWork receiveWork;

   public BasePushBasedConversation(Connection<C> connection, OenLock connectionLock)
   {
      super(connection, connectionLock);
   }

   public void setReceiveWork(OenWork receiveWork)
   {
      this.receiveWork = receiveWork;
   }

   public OenWork getReceiveWork()
   {
      return receiveWork;
   }
}
