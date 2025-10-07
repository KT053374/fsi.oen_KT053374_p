package com.cerner.fsi.oen.plugin.connection.legacy;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.BaseConnection;

public class LegacyComConnection extends BaseConnection<LegacyComConnectionAdapter>
{
   private final LegacyComCommunicator legacyComCommunicator;

   public LegacyComConnection(LegacyComCommunicator legacyComCommunicator, LegacyComConnectionAdapter connectionAdapter)
   {
      super(connectionAdapter);

      this.legacyComCommunicator = legacyComCommunicator;
   }

   @Override
   protected LegacyComConversation initConversation(OenLock connectionLock)
   {
      return new LegacyComConversation(this, connectionLock);
   }

   @Override
   protected boolean doConnect()
   {
      return true;
   }

   @Override
   protected void doDisconnect()
   {
   }

   public LegacyComCommunicator getLegacyComCommunicator()
   {
      return legacyComCommunicator;
   }
}
