//package com.cerner.fsi.oen.plugin.connection.comchannel.listener;
//
//import java.io.InputStream;
//import java.io.OutputStream;
//
//import org.junit.Before;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import com.cerner.fsi.oen.model.comchannel.ComChannel;
//import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;
//import com.cerner.fsi.oen.model.connection.BaseSimpleSourceEndpointConnectionAdapterTest;
//import com.cerner.fsi.oen.model.context.OenContext;
//import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
//import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
//import com.cerner.fsi.oen.model.protocol.Protocol;
//import com.cerner.fsi.oen.model.work.OenWorkManager;
//import com.cerner.fsi.oen.plugin.connection.comchannel.ComChannelProtocol;
//import com.cerner.fsi.oen.queue.model.ManagedQueueContributor;
//import com.cerner.fsi.oen.queue.model.ManagedQueueFactory;
//import com.cerner.fsi.oen.queue.model.QueueEntry;
//
//public class ComChannelListenerConnectionAdapterTest extends
//      BaseSimpleSourceEndpointConnectionAdapterTest<ComChannelListenerConnectionAdapter, ComChannelProtocol>
//{
//   protected static final String TEST_CONTRIBUTOR_NAME = "testContributor";
//
//   protected ManagedQueueFactory<?, ?, ?, ?> managedQueueFactory;
//
//   protected ManagedQueueContributor managedQueueContributor;
//
//   @Override
//   @Before
//   public void setUp() throws Exception
//   {
//      super.setUp();
//
//      // Associate a contributor endpoint with a contributor channel for each potential conversation
//      // that could be connected on the managed queue listener.
//      DestinationEndpoint contributorEndpoint = new EndpointTestHelper.DestinationEndpointBuilder().build();
//      ((BaseEndpoint) contributorEndpoint).setDedicated(false);
//      for (int contributorCount = 0; contributorCount < getTotalConversations(); contributorCount++)
//      {
//         ComChannel contributorChannel = new ComChannelTestHelper.ComChannelBuilder().channelName(
//               TEST_CONTRIBUTOR_NAME + contributorCount).build();
//         contributorChannel.addEndpoint(contributorEndpoint);
//      }
//
//      managedQueueContributor = managedQueueFactory.createContributor(contributorEndpoint);
//      managedQueueContributor.setListenerAlias(comChannel.getName());
//      managedQueueContributor.setForceRegistration(true);
//      managedQueueContributor.setQuota(-1);
//   }
//
//   @Override
//   protected ComChannelListenerConnectionAdapter createConnectionAdapter()
//   {
//      ComChannelListenerConnectionAdapter connectionAdapter = new ComChannelListenerConnectionAdapter();
//      connectionAdapter.getConnectionProperties().setTransactionsEnabled(false);
//
//      return connectionAdapter;
//   }
//
//   @Override
//   protected ComChannelProtocol createProtocol()
//   {
//      return new ComChannelProtocol();
//   }
//
//   @Override
//   protected ExternalTestSender createExternalTestConnection()
//   {
//      return new ExternalTestSender()
//      {
//         @Override
//         protected void openConnection() throws Exception
//         {
//            managedQueueContributor.openChannelContexts();
//            managedQueueContributor.open();
//
//            String contributorName = TEST_CONTRIBUTOR_NAME + connectionCount;
//
//            for (String testMessage : testMessages)
//            {
//               QueueEntry queueEntry = managedQueueContributor.createQueueEntry(contributorName);
//               queueEntry.setPayload(testMessage.getBytes(Protocol.DEFAULT_CHARSET));
//
//               managedQueueContributor.enqueue(queueEntry);
//               managedQueueContributor.commitEnqueued(contributorName);
//               managedQueueContributor.broadcastNotification(contributorName);
//            }
//         }
//
//         @Override
//         protected void closeConnection() throws Exception
//         {
//            // TODO Auto-generated method stub
//
//         }
//
//         @Override
//         protected InputStream getInputStream()
//         {
//            // TODO Auto-generated method stub
//            return null;
//         }
//
//         @Override
//         protected OutputStream getOutputStream()
//         {
//            // TODO Auto-generated method stub
//            return null;
//         }
//      };
//   }
//
//   @Override
//   protected void doOpenExternalConnection(int connectionCount, String[] testMessages) throws Exception
//   {
//
//   }
//
//   @Override
//   protected void doOpenExternalConnectionNoMessages(int connectionCount) throws Exception
//   {
//      managedQueueContributor.openChannelContexts();
//      managedQueueContributor.open();
//
//      String contributorName = TEST_CONTRIBUTOR_NAME + connectionCount;
//
//      QueueEntry queueEntry = managedQueueContributor.createQueueEntry(contributorName);
//      queueEntry.setPayload(null);
//
//      managedQueueContributor.enqueue(queueEntry);
//      managedQueueContributor.commitEnqueued(contributorName);
//      managedQueueContributor.broadcastNotification(contributorName);
//   }
//
//   @Override
//   protected void doCloseExternalConnection(int connectionCount) throws Exception
//   {
//      managedQueueContributor.close();
//      managedQueueContributor.closeChannelContexts();
//   }
//
//   @Override
//   protected void doTearDown() throws Exception
//   {
//      oenWorkManager.shutdown();
//      oenWorkManager.clear();
//   }
//
//   @Autowired
//   public void setManagedQueueFactory(ManagedQueueFactory<?, ?, ?, ?> managedQueueFactory)
//   {
//      this.managedQueueFactory = managedQueueFactory;
//   }
//
//   @Autowired
//   public void setTestContext(OenContext testContext)
//   {
//      this.testContext = testContext;
//   }
//
//   @Autowired
//   public void setOenWorkManager(OenWorkManager oenWorkManager)
//   {
//      this.oenWorkManager = oenWorkManager;
//   }
//}
