package com.cerner.fsi.oen.plugin.connection.comchannel.listener;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.BaseConnection;
import com.cerner.fsi.oen.queue.model.ManagedQueueListener;
import com.cerner.fsi.oen.remote.RemotingManager;

public class ComChannelListenerConnection extends BaseConnection<ComChannelListenerConnectionAdapter>
{
   private final ManagedQueueListener managedQueueListener;

   private final ManagedQueueListenerConnectorWorker connectorWorker;

   private final RemotingManager remotingManager;

   public ComChannelListenerConnection(ManagedQueueListener managedQueueListener,
         ManagedQueueListenerConnectorWorker connectorWorker, RemotingManager remotingManager,
         ComChannelListenerConnectionAdapter connectionAdapter)
   {
      super(connectionAdapter);

      this.managedQueueListener = managedQueueListener;
      this.connectorWorker = connectorWorker;
      this.remotingManager = remotingManager;
   }

   @Override
   protected ComChannelListenerConversation initConversation(OenLock connectionLock)
   {
      return new ComChannelListenerConversation(managedQueueListener, connectorWorker, remotingManager, this, connectionLock);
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
