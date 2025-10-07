//package com.cerner.fsi.oen.plugin.connection.comchannel;
//
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//
//import com.cerner.fsi.oen.model.comchannel.ComChannel;
//import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;
//import com.cerner.fsi.oen.model.context.OenContext;
//import com.cerner.fsi.oen.model.conversation.ConversationAdapter;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
//import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
//import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
//import com.cerner.fsi.oen.model.endpoint.SourceEndpointImpl;
//import com.cerner.fsi.oen.model.message.FlowMessageContext;
//import com.cerner.fsi.oen.model.message.MessageContext.MessageDirection;
//import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
//import com.cerner.fsi.oen.model.work.OenWorkManager;
//import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ComChannelContributorConnectionAdapter;
//import com.cerner.fsi.oen.plugin.connection.comchannel.listener.ComChannelListenerConnectionAdapter;
//import com.cerner.fsi.oen.work.WorkPoolDescriptorImpl;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(locations = "/spring/oen-plugin-connection-comchannel-test.xml")
//public class ComChannelContributorListenerConnectionAdapterTest
//{
//   protected static final String TEST_CONTRIBUTOR_NAME = "testContributor";
//
//   protected static final String TEST_LISTENER_NAME = "testListener";
//
//   protected static final String TEST_MESSAGE = "test message";
//
//   protected ComChannelContributorConnectionAdapter destinationConnection;
//
//   protected ComChannelListenerConnectionAdapter sourceConnection;
//
//   protected OenContext testContext;
//
//   protected OenWorkManager oenWorkManager;
//
//   @Before
//   public void setUp()
//   {
//      oenWorkManager.createWorkPool(new WorkPoolDescriptorImpl(OenWorkManager.CONNECTOR_POOL));
//      oenWorkManager.startup();
//
//      destinationConnection = new ComChannelContributorConnectionAdapter();
//      DestinationEndpoint destinationEndpoint = EndpointTestHelper.createEndpoint(DestinationEndpointImpl.class,
//            new ComChannelProtocol(), destinationConnection);
//      destinationConnection.getConnectionProperties().setChannelName(TEST_LISTENER_NAME);
//      destinationConnection.getEndpoint().getEndpointProperties().setAcknowledgmentDriven(true);
//
//      ComChannel contributorChannel = ComChannelTestHelper.createComChannel(null, TEST_CONTRIBUTOR_NAME);
//      contributorChannel.addDestinationEndpoint(destinationEndpoint);
//
//      sourceConnection = new ComChannelListenerConnectionAdapter();
//      SourceEndpoint sourceEndpoint = EndpointTestHelper.createEndpoint(SourceEndpointImpl.class, new ComChannelProtocol(),
//            sourceConnection);
//      sourceConnection.getEndpoint().getEndpointProperties().setAcknowledgmentDriven(true);
//
//      ComChannel listenerChannel = ComChannelTestHelper.createComChannel(null, TEST_LISTENER_NAME);
//      listenerChannel.addSourceEndpoint(sourceEndpoint);
//   }
//
//   @Test
//   public void testConnectAndDisconnect() throws Exception
//   {
//      sourceConnection.prepareConnection();
//      destinationConnection.prepareConnection();
//
//      ConversationAdapter destinationConversation = destinationConnection.connect();
//
//      FlowMessageContext sendMessage = (FlowMessageContext) MessageContextTestHelper.createMessageContext(TEST_MESSAGE,
//            MessageDirection.SENDING);
//
//      destinationConversation.open();
//      destinationConversation.write(sendMessage.dispatch(destinationConversation));
//   }
//}
