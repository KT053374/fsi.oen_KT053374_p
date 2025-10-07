package com.cerner.fsi.oen.plugin.connection.comchannel.listener;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.BasePushBasedConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ThreadPolicy;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionAdapter;
import com.cerner.fsi.oen.model.connection.PersistentConnectionAdapter;
import com.cerner.fsi.oen.model.connection.TransactionalConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.plugin.connection.comchannel.ComChannelProtocol;
import com.cerner.fsi.oen.queue.model.ManagedQueueFactory;
import com.cerner.fsi.oen.queue.model.ManagedQueueListener;
import com.cerner.fsi.oen.queue.model.ManagedQueueListenerUtil;
import com.cerner.fsi.oen.remote.RemotingManager;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@ConnectionAdapterProfile(connectType = ConnectType.ACCEPTING, threadPolicy = ThreadPolicy.MULTIPLEXED, dedicated = true, acknowledgable = true, endpointTypes = SourceEndpoint.class, protocolTypes = ComChannelProtocol.class, defaultProtocol = ComChannelProtocol.class)
public class ComChannelListenerConnectionAdapter extends BasePushBasedConnectionAdapter<ComChannelListenerConnectionProperties>
      implements MultiConnectionConnectionAdapter<ComChannelListenerConnectionProperties>,
      TransactionalConnectionAdapter<ComChannelListenerConnectionProperties>,
      PersistentConnectionAdapter<ComChannelListenerConnectionProperties>, ComChannelListenerConnectionAdapterDescriptor
{
   private volatile String listenerAlias;

   private volatile ManagedQueueListener managedQueueListener;

   private volatile ManagedQueueListenerConnectorWorker connectorWorker;

   private volatile RemotingManager remotingManager;

   public ComChannelListenerConnectionAdapter()
   {
   }

   public ComChannelListenerConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected ComChannelListenerConnectionProperties initConnectionProperties()
   {
      return new ComChannelListenerConnectionProperties();
   }

   @Override
   protected ComChannelListenerConnectionURIAssembler initConnectionURIAssembler()
   {
      return new ComChannelListenerConnectionURIAssembler(this);
   }

   @Override
   protected ComChannelListenerTransactionAdapter initTransactionAdapter(OenLock connectionAdapterLock)
   {
      return new ComChannelListenerTransactionAdapter(this, connectionAdapterLock);
   }

   @Override
   protected void doInit()
   {
      managedQueueListener = endpoint.getOenContext()
            .getObject(ManagedQueueFactory.class, ManagedQueueFactory.MANAGED_QUEUE_FACTORY_NAME)
            .createListener(endpoint);

      registerListener();

      endpoint.addPropertyChangeListener(new PropertyChangeListener()
      {
         @Override
         public void propertyChange(PropertyChangeEvent evt)
         {
            if ("registeredComChannels".equals(evt.getPropertyName()))
            {
               registerListener();
            }
         }
      });

      remotingManager = endpoint.getOenContext().getObject(RemotingManager.class, "oenRemotingManager");
   }

   private void registerListener()
   {
      if (listenerAlias == null)
      {
         listenerAlias = ManagedQueueListenerUtil.deriveListenerAlias(endpoint);

         if (listenerAlias != null)
         {
            managedQueueListener.setListenerAlias(listenerAlias);
            managedQueueListener.setForceRegistration(true);
            managedQueueListener.registerListener();
         }
      }
   }

   @Override
   protected void doActivate(ComChannelListenerConnectionProperties activeConnectionProperties) throws Exception
   {
      activeConnectionProperties.setListenerAlias(listenerAlias);

      managedQueueListener.setCompressionChunkSize(activeConnectionProperties.getCompressionChunkSize());
      managedQueueListener.setCompressionLevel(activeConnectionProperties.getCompressionLevel());

      managedQueueListener.open();

      connectorWorker = new ManagedQueueListenerConnectorWorker(this, getConnectWork());
      connectorWorker.start();
   }

   @Override
   protected Connection<?> doPrepareConnection() throws Exception
   {
      ManagedQueueListener managedQueueListener;
      ManagedQueueListenerConnectorWorker connectorWorker;
      RemotingManager remotingManager;

      connectionAdapterLock.lock();
      try
      {
         if (!isActive())
         {
            return null;
         }

         managedQueueListener = this.managedQueueListener;
         connectorWorker = this.connectorWorker;
         remotingManager = this.remotingManager;
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      return new ComChannelListenerConnection(managedQueueListener, connectorWorker, remotingManager, this);
   }

   @Override
   protected Connection<?> doAcquireConnection() throws Exception
   {
      return null;
   }

   @Override
   protected void doReleaseConnection(Connection<?> connection) throws Exception
   {
   }

   @Override
   protected void doRemoveConnection(Connection<?> connection)
   {
   }

   @Override
   protected void doInactivate() throws Exception
   {
      ManagedQueueListenerConnectorWorker connectorWorker = this.connectorWorker;
      if (connectorWorker != null)
      {
         connectorWorker.stop();
      }

      ManagedQueueListener managedQueueListener = this.managedQueueListener;
      if (managedQueueListener != null)
      {
         managedQueueListener.close();
      }
   }

   @Override
   public int getPendingMessagesCount()
   {
      ManagedQueueListener managedQueueListener = this.managedQueueListener;
      return managedQueueListener != null ? managedQueueListener.getSize() : super.getPendingMessagesCount();
   }

   @Override
   public ComChannelListenerConnectionProperties getConnectionProperties()
   {
      return super.getConnectionProperties();
   }

   @Override
   public boolean isCompressionEnabled()
   {
      return getDescriptor().isCompressionEnabled();
   }

   @Override
   public int getCompressionChunkSize()
   {
      return getDescriptor().getCompressionChunkSize();
   }

   @Override
   public int getCompressionLevel()
   {
      return getDescriptor().getCompressionLevel();
   }

   @Override
   public String getListenerAlias()
   {
      return listenerAlias != null ? listenerAlias : getDescriptor().getListenerAlias();
   }

   @Override
   public boolean isTransactionsEnabled()
   {
      return getDescriptor().isTransactionsEnabled();
   }

   @Override
   public boolean isPersistentEnabled()
   {
      return getDescriptor().isPersistentEnabled();
   }

   @Override
   protected ComChannelListenerConnectionAdapterDescriptor getDescriptor()
   {
      return (ComChannelListenerConnectionAdapterDescriptor) super.getDescriptor();
   }

   ManagedQueueListener getManagedQueueListener()
   {
      return managedQueueListener;
   }
}
