package com.cerner.fsi.oen.model.connection.test;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.BaseConnection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.test.StringListTestService.StringListTestPipe;

public class StringListTestConnection extends BaseConnection<StringListTestConnectionAdapter>
{
   private final StringListTestPipe stringListTestPipe;

   public StringListTestConnection(StringListTestPipe stringListTestPipe, StringListTestConnectionAdapter connectionAdapter)
   {
      super(connectionAdapter);
      this.stringListTestPipe = stringListTestPipe;
   }

   @Override
   protected Conversation<StringListTestConnectionAdapter> initConversation(OenLock connectionLock)
   {
      return new StringListTestConversation(this, connectionLock);
   }

   @Override
   protected boolean doConnect() throws Exception
   {
      stringListTestPipe.connect();
      return true;
   }

   @Override
   protected void doDisconnect() throws Exception
   {
   }

   public StringListTestPipe getStringListTestPipe()
   {
      return stringListTestPipe;
   }

}
