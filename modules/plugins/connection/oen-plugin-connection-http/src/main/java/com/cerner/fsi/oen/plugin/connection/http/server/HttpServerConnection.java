package com.cerner.fsi.oen.plugin.connection.http.server;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.BaseConnection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;

public class HttpServerConnection extends BaseConnection<HttpServerConnectionAdapter>
{
   private final com.cerner.fsi.oen.http.server.HttpServerConnection modelHttpServerConnection;

   public HttpServerConnection(com.cerner.fsi.oen.http.server.HttpServerConnection modelHttpServerConnection,
         HttpServerConnectionAdapter connectionAdapter)
   {
      super(connectionAdapter);

      this.modelHttpServerConnection = modelHttpServerConnection;
   }

   @Override
   protected Conversation<HttpServerConnectionAdapter> initConversation(OenLock connectionLock)
   {
      return new HttpServerConversation(this, connectionLock);
   }

   @Override
   protected boolean doConnect() throws Exception
   {
      return true;
   }

   @Override
   protected void doDisconnect() throws Exception
   {
      com.cerner.fsi.oen.http.server.HttpServerConnection modelHttpServerConnection = this.modelHttpServerConnection;
      if (modelHttpServerConnection != null)
      {
         modelHttpServerConnection.close();
      }
   }

   public com.cerner.fsi.oen.http.server.HttpServerConnection getModelHttpServerConnection()
   {
      return modelHttpServerConnection;
   }

}
