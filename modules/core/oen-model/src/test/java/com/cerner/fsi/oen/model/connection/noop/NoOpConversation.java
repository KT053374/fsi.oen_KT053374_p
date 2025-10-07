package com.cerner.fsi.oen.model.connection.noop;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.BaseConversation;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;

public class NoOpConversation extends BaseConversation<NoOpConnectionAdapter>
{
   public NoOpConversation(Connection<NoOpConnectionAdapter> connection, OenLock connectionLock)
   {
      super(connection, connectionLock);
   }

   @Override
   protected void doOpen() throws Exception
   {
   }

   @Override
   protected void doClose() throws Exception
   {
   }

   @Override
   public ProtocolDecoder<?> getProtocolDecoder()
   {
      return null;
   }

   @Override
   public ProtocolEncoder<?, ?> getProtocolEncoder()
   {
      return null;
   }

}
