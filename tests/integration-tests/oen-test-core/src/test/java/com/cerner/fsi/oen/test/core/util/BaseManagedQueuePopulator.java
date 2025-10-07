package com.cerner.fsi.oen.test.core.util;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.NullArgumentException;

import com.cerner.fsi.oen.common.util.SerializationUtils;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
import com.cerner.fsi.oen.queue.model.ManagedQueueContributor;
import com.cerner.fsi.oen.queue.model.ManagedQueueFactory;
import com.cerner.fsi.oen.queue.model.QueueEntry;
import com.cerner.fsi.oen.queue.model.QueueException;

public abstract class BaseManagedQueuePopulator
{
   protected final ManagedQueueFactory<?, ?, ?, ?> managedQueueFactory;

   protected final String contributorName;

   protected final String listenerAlias;

   protected final boolean broadcastEnabled;

   protected ManagedQueueContributor managedQueueContributor;

   protected boolean init;

   public BaseManagedQueuePopulator(ManagedQueueFactory<?, ?, ?, ?> managedQueueFactory, String contributorName,
         String listenerAlias)
   {
      this(managedQueueFactory, contributorName, listenerAlias, false);
   }

   public BaseManagedQueuePopulator(ManagedQueueFactory<?, ?, ?, ?> managedQueueFactory, String contributorName,
         String listenerAlias, boolean broadcastEnabled)
   {
      if (managedQueueFactory == null)
      {
         throw new NullPointerException("managedQueueFactory");
      }
      if (contributorName == null)
      {
         throw new NullArgumentException("contributorName");
      }
      if (listenerAlias == null)
      {
         throw new NullPointerException("listenerAlias");
      }

      this.managedQueueFactory = managedQueueFactory;
      this.contributorName = contributorName;
      this.listenerAlias = listenerAlias;
      this.broadcastEnabled = broadcastEnabled;
   }

   public void init()
   {
      ComChannel channel = new ComChannelTestHelper.ComChannelBuilder().channelName(contributorName).build();
      DestinationEndpoint endpoint = new EndpointTestHelper.DestinationEndpointBuilder().build();
      endpoint.register(channel);
      channel.addEndpoint(endpoint);

      managedQueueContributor = managedQueueFactory.createContributor(endpoint);
      managedQueueContributor.setListenerAlias(listenerAlias);
      managedQueueContributor.setForceRegistration(true);
      managedQueueContributor.setBroadcastEnabled(broadcastEnabled);
      managedQueueContributor.setQuota(-1);

      init = true;
   }

   public void destroy()
   {
      if (managedQueueContributor != null)
      {
         try
         {
            managedQueueContributor.close();
         }
         catch (QueueException e)
         {
            e.printStackTrace();
         }

         managedQueueContributor.closeChannelContexts();
         managedQueueContributor = null;
      }

      init = false;
   }

   protected void enqueueMessage(Serializable payload) throws QueueException, IOException
   {
      enqueueMessage(new HashMap<String, Serializable>(), payload);
   }

   protected void enqueueMessage(Map<String, Serializable> headers, Serializable payload) throws QueueException, IOException
   {
      if (!init)
      {
         init();
      }

      managedQueueContributor.openChannelContexts();
      managedQueueContributor.open();

      QueueEntry queueEntry = managedQueueContributor.createQueueEntry(contributorName);
      queueEntry.setHeaders(headers);

      queueEntry.setPayload(SerializationUtils.serialize(payload));

      managedQueueContributor.enqueue(queueEntry);
      managedQueueContributor.commitEnqueued();
      managedQueueContributor.broadcastNotification();
   }
}
