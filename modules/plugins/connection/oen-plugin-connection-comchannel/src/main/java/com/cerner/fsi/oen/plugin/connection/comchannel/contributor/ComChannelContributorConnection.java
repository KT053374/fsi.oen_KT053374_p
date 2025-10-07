package com.cerner.fsi.oen.plugin.connection.comchannel.contributor;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.BaseConnection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.ComChannelContributorAcknowledgmentManager;
import com.cerner.fsi.oen.queue.model.ManagedQueueContributor;

public class ComChannelContributorConnection extends BaseConnection<ComChannelContributorConnectionAdapter>
{
   private final ManagedQueueContributor managedQueueContributor;

   private final ComChannelContributorAcknowledgmentManager acknowledgmentManager;

   public ComChannelContributorConnection(ManagedQueueContributor managedQueueContributor,
         ComChannelContributorAcknowledgmentManager acknowledgmentManager, ComChannelContributorConnectionAdapter connectionAdapter)
   {
      super(connectionAdapter);

      this.managedQueueContributor = managedQueueContributor;
      this.acknowledgmentManager = acknowledgmentManager;
   }

   @Override
   protected Conversation<ComChannelContributorConnectionAdapter> initConversation(OenLock connectionLock)
   {
      return new ComChannelContributorConversation(managedQueueContributor, acknowledgmentManager, this, connectionLock);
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
