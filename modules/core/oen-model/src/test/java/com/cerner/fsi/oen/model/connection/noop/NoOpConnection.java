package com.cerner.fsi.oen.model.connection.noop;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.BaseConnection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;

public class NoOpConnection extends BaseConnection<NoOpConnectionAdapter>
{

   public NoOpConnection(NoOpConnectionAdapter connectionAdapter)
   {
      super(connectionAdapter);
   }

   @Override
   protected Conversation<NoOpConnectionAdapter> initConversation(OenLock connectionLock)
   {
      return new NoOpConversation(this, connectionLock);
   }

   @Override
   protected boolean doConnect() throws Exception
   {
      return true;
   }

   @Override
   protected void doDisconnect() throws Exception
   {
   }

}
