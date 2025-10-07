package com.cerner.fsi.oen.plugin.connection.comchannel.contributor;

import java.rmi.RemoteException;

import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.config.dao.comchannel.ComChannelDao;
import com.cerner.fsi.oen.config.dao.data.comchannel.ComChannelDo;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelTypeAwareConnectionAdapterDescriptor;
import com.cerner.fsi.oen.model.connection.BaseConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.comchannel.ComChannelProtocol;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.ComChannelContributorAcknowledgmentManager;
import com.cerner.fsi.oen.plugin.connection.comchannel.i18n.OenComChannelConnI18n;
import com.cerner.fsi.oen.queue.model.ManagedQueueContributor;
import com.cerner.fsi.oen.queue.model.ManagedQueueFactory;
import com.cerner.fsi.oen.queue.model.QueueException;
import com.cerner.fsi.oen.remote.RemotingManager;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@ConnectionAdapterProfile(connectType = ConnectType.INITIATING, endpointTypes = DestinationEndpoint.class, protocolTypes = ComChannelProtocol.class, defaultProtocol = ComChannelProtocol.class, acknowledgable = true)
public class ComChannelContributorConnectionAdapter extends BaseConnectionAdapter<ComChannelContributorConnectionProperties>
      implements ComChannelContributorConnectionAdapterDescriptor, ComChannelTypeAwareConnectionAdapterDescriptor
{
   private volatile ManagedQueueFactory<?, ?, ?, ?> managedQueueFactory;

   private volatile ManagedQueueContributor managedQueueContributor;

   private volatile ComChannelContributorAcknowledgmentManager acknowledgmentManager;

   private RemotingManager remotingManager;

   private OenConfig oenConfig;

   private ComChannelDao comChannelDao;

   public ComChannelContributorConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   public ComChannelContributorConnectionAdapter()
   {
   }

   @Override
   protected ComChannelContributorConnectionProperties initConnectionProperties()
   {
      return new ComChannelContributorConnectionProperties();
   }

   @Override
   protected ComChannelContributorConnectionURIAssembler initConnectionURIAssembler()
   {
      return new ComChannelContributorConnectionURIAssembler(this);
   }

   @Override
   protected void doInit()
   {
      managedQueueFactory = endpoint.getOenContext().getObject(ManagedQueueFactory.class,
            ManagedQueueFactory.MANAGED_QUEUE_FACTORY_NAME);

      remotingManager = endpoint.getOenContext().getObject(RemotingManager.class, "oenRemotingManager");
      if (remotingManager == null)
      {
         throw new NullPointerException("remotingManager");
      }

      oenConfig = endpoint.getOenContext().getObject(OenConfig.class, "oenConfig");
      if (oenConfig == null)
      {
         throw new NullPointerException("oenConfig");
      }

      comChannelDao = endpoint.getOenContext().getObject(ComChannelDao.class, "comChannelDao");
      if (comChannelDao == null)
      {
         throw new NullPointerException("comChannelDao");
      }
   }

   @Override
   protected void doActivate(ComChannelContributorConnectionProperties activeConnectionProperties) throws Exception
   {
      String channelName = activeConnectionProperties.getChannelName();
      if (channelName == null)
      {
         throw new NullPointerException(OenComChannelConnI18n.get(
               "oen.connection.comchannel_contributor.err.channel_name_required", name));
      }

      String targetChannelType = determineTargetComChannelType(channelName);

      String channelType = activeConnectionProperties.getChannelType();
      if (channelType != null)
      {
         // Error if the target channel's type is not the same as the channel type scoped by the contributor.
         if (!channelType.equals(targetChannelType))
         {
            throw new IllegalStateException(OenComChannelConnI18n.get(
                  "oen.connection.comchannel_contributor.err.mismatched_channel_types", name));
         }
      }
      else
      {
         channelType = targetChannelType;
      }
      activeConnectionProperties.setChannelType(channelType);

      openManagedQueueContributor();

      if (endpoint.isAcknowledgmentDriven())
      {
         acknowledgmentManager = new ComChannelContributorAcknowledgmentManager(remotingManager,
               managedQueueContributor.getListenerAlias(), managedQueueContributor.getChannelContextNames());

         acknowledgmentManager.init();
      }
   }

   private String determineTargetComChannelType(String channelName)
   {
      String channelType = null;

      // First try getting a channel in the same context that may or may not have been persisted.
      ComChannel comChannel = oenConfig.getComChannelConfig().get(endpoint.getOenContext()).get(channelName);
      if (comChannel != null)
      {
         channelType = comChannel.getType();
      }
      else
      {
         // It may be that the channel is in a different context; if that's the case, it will need to have been persisted to be
         // accessed.
         ComChannelDo comChannelDo = comChannelDao.findByName(channelName);
         if (comChannelDo == null)
         {
            throw new IllegalStateException(OenComChannelConnI18n.get(
                  "oen.connection.comchannel_contributor.err.target_comchannel_not_found", name, channelName));
         }

         channelType = comChannelDo.getType();
      }

      return channelType;
   }

   private void openManagedQueueContributor() throws QueueException, RemoteException
   {
      managedQueueContributor = managedQueueFactory.createContributor(endpoint);

      managedQueueContributor.setForceRegistration(true);
      managedQueueContributor.setListenerAlias(getChannelName());

      managedQueueContributor.openChannelContexts();
      managedQueueContributor.open();
   }

   @Override
   protected Connection<?> doPrepareConnection() throws Exception
   {
      return new ComChannelContributorConnection(managedQueueContributor, acknowledgmentManager, this);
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
      ManagedQueueContributor managedQueueContributor = this.managedQueueContributor;

      if (managedQueueContributor != null)
      {
         managedQueueContributor.close();
         managedQueueContributor.closeChannelContexts();
         this.managedQueueContributor = null;
      }

      ComChannelContributorAcknowledgmentManager acknowledgmentManager = this.acknowledgmentManager;
      if (acknowledgmentManager != null)
      {
         acknowledgmentManager.destroy();
         this.acknowledgmentManager = null;
      }
   }

   @Override
   public ComChannelContributorConnectionProperties getConnectionProperties()
   {
      return super.getConnectionProperties();
   }

   @Override
   public String getChannelName()
   {
      return getDescriptor().getChannelName();
   }

   @Override
   public String getChannelType()
   {
      return getDescriptor().getChannelType();
   }

   @Override
   public int getQuota()
   {
      return getDescriptor().getQuota();
   }

   @Override
   public boolean isPersistentEnabled()
   {
      return getDescriptor().isPersistentEnabled();
   }

   @Override
   protected ComChannelContributorConnectionAdapterDescriptor getDescriptor()
   {
      return (ComChannelContributorConnectionAdapterDescriptor) super.getDescriptor();
   }
}
