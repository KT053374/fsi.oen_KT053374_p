package com.cerner.fsi.oen.test.xds;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.hl7.v3.PRPAIN201309UV02;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;

import com.cerner.fsi.oen.millennium.common.OenMillenniumRoutingMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.connection.comchannel.ComChannelMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.ComChannelContributorAcknowledgmentBroker;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.ComChannelContributorAcknowledgmentManager;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.RemoteComChannelContributorAcknowledgmentBroker;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.RemoteComChannelContributorAcknowledgmentBroker.ListenerAcknowledgment;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3MessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.remote.RemoteObjectKey;
import com.cerner.fsi.oen.remote.RemotingManager;
import com.cerner.fsi.oen.test.xds.service.PIXManagerServiceImpl;
import com.cerner.fsi.oen.test.xds.util.XdsTestUtils;

@ContextConfiguration(locations = { "/spring/oen-test-xds.xml", "/spring/oen-test-xds-cxf-pix-manager.xml" })
public class XdsPixManagerQueryTest extends BaseXdsTest
{
   private static final String TEMPLATE_INPUT_FILE_NAME = "oen-test-xds-pix-query-template-input.xml";

   private RemotingManager remotingManager;

   private ComChannelContributorAcknowledgmentBroker ackBroker;

   private ListenerAcknowledgment ack;

   private CountDownLatch ackLatch;

   private UUID correlationId;

   @Override
   protected String[] getTemplateInputFileNames()
   {
      return new String[] { TEMPLATE_INPUT_FILE_NAME };
   }

   @Override
   protected String getPrimaryTestChannelName()
   {
      return TEST_CHANNEL_NAME_PIX;
   }

   @Override
   protected String[] getInvolvedChannelNames()
   {
      return new String[] { TEST_CHANNEL_NAME_PIX };
   }

   @Before
   @Override
   public void setUp() throws Exception
   {
      super.setUp();

      remotingManager.connect();

      ackBroker = new ComChannelContributorAcknowledgmentBroker();

      RemoteObjectKey key = new RemoteObjectKey(ComChannelContributorAcknowledgmentManager.buildRemoteObjectKeyName(
            TEST_CHANNEL_NAME_PIX, TEST_CONTRIBUTOR_NAME), RemoteComChannelContributorAcknowledgmentBroker.class);

      remotingManager.registerObject(key, ackBroker);

      correlationId = UUID.randomUUID();
   }

   @After
   @Override
   public void tearDown() throws Exception
   {
      remotingManager.disconnect();

      super.tearDown();
   }

   @Test
   public void testSuccessfulQuery() throws Exception
   {
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());

      Map<String, Serializable> headers = new HashMap<String, Serializable>();

      // Millennium headers
      headers.put(OenMillenniumRoutingMessageHeaderConstants.MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE, 12345L);

      final String[] TEST_RECEIVER_DEVICE_ROOTS = new String[] { "testReceiverDeviceRoot1", "testReceiverDeviceRoot2",
            "testReceiverDeviceRoot3" };

      // HL7V3 Transmission headers
      headers.put(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_TRANSMISSION_RECEIVER_DEVICE_ROOTS, TEST_RECEIVER_DEVICE_ROOTS);
      headers.put(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_TRANSMISSION_RECEIVER_DEVICE_AGENT_ROOTS, new String[] { null,
            "testReceiverDeviceAgentRoot2" });
      headers.put(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_TRANSMISSION_RECEIVER_DEVICE_TELECOMS, new String[] {
            "http://example1.com", null, "http://example3.com" });

      // XDS headers
      headers.put("oen.xds.si_xdoc_query_person_reltn_id", TEST_SI_XDOC_METADATA_ID);

      // Ack correlation id
      headers.put(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_ACK_CORRELATION_ID, correlationId.toString());

      enqueueMessage(headers, createXDSPIXV3QueryRequest());

      receiveAcknowledgment();
      countDownMessages();

      assertAcknowledgment();

      ArgumentCaptor<PRPAIN201309UV02> argPixV3Query = ArgumentCaptor.forClass(PRPAIN201309UV02.class);
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(argPixV3Query.capture());

      Assert.assertEquals(argPixV3Query.getValue().getSender().getDevice().getId().get(0).getRoot(), TEST_LOCAL_SENDER_OID
            + ".999338");

      Assert.assertEquals(argPixV3Query.getValue()
            .getSender()
            .getDevice()
            .getAsAgent()
            .getValue()
            .getRepresentedOrganization()
            .getValue()
            .getId()
            .get(0)
            .getRoot(), TEST_LOCAL_SENDER_OID);

      for (int i = 0; i < TEST_RECEIVER_DEVICE_ROOTS.length; i++)
      {
         Assert.assertEquals(argPixV3Query.getValue().getReceiver().get(i).getDevice().getId().get(0).getRoot(),
               TEST_RECEIVER_DEVICE_ROOTS[i]);
      }

      Assert.assertNull(argPixV3Query.getValue().getReceiver().get(0).getDevice().getAsAgent());
      Assert.assertEquals(argPixV3Query.getValue()
            .getReceiver()
            .get(1)
            .getDevice()
            .getAsAgent()
            .getValue()
            .getRepresentedOrganization()
            .getValue()
            .getId()
            .get(0)
            .getRoot(), "testReceiverDeviceAgentRoot2");
      Assert.assertNull(argPixV3Query.getValue().getReceiver().get(2).getDevice().getAsAgent());
   }

   // @Test
   // public void testRerouteOnWriteException() throws Exception
   // {
   // ComChannel pixChannel =
   // oenConfig.getComChannelConfig().get(oenContext.getName()).get(TEST_CHANNEL_NAME_PIX);
   // Endpoint webserviceEndpoint = pixChannel.getDestinationEndpoints().iterator().next();
   // oenCoreTestUtils.mockWriteException(webserviceEndpoint.getName());
   //
   // testSuccessfulQuery();
   // }

   /*
    * @Test public void testResendAckOnWriteException() throws Exception { ComChannel pixChannel =
    * oenConfig.getComChannelConfig().get(oenContext.getName()).get(TEST_CHANNEL_NAME_PIX); Endpoint
    * channelEndpoint = pixChannel.getSourceEndpoints().iterator().next();
    * oenCoreTestUtils.mockWriteException(channelEndpoint.getName());
    * 
    * testSuccessfulQuery(); }
    */

   private void receiveAcknowledgment()
   {
      ackBroker.prepareReceive(correlationId.toString());

      ackLatch = new CountDownLatch(1);

      new Thread(new Runnable()
      {
         @Override
         public void run()
         {
            try
            {
               ack = ackBroker.receive(correlationId.toString(), TIMEOUT_MS);

               ackLatch.countDown();
            }
            catch (Exception e)
            {
               e.printStackTrace();
            }
         }
      }).start();
   }

   private void assertAcknowledgment() throws InterruptedException
   {
      ackLatch.await(TIMEOUT_MS, TimeUnit.MILLISECONDS);

      Assert.assertNotNull(ack);
      Assert.assertNotNull(ack.getHeaders());

      Assert.assertEquals(
            XdsTestUtils.PIX_RESPONSE_PATIENT_ROOT,
            ((String[]) ack.getHeaders()
                  .get(XdsMessageHeaderConstants.XdsPixManagerQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_PIX_MANAGER_QUERY_RESPONSE_PATIENT_IDENTIFIER_ROOTS))[0]);
      Assert.assertEquals(
            XdsTestUtils.PIX_RESPONSE_PATIENT_EXTENSION,
            ((String[]) ack.getHeaders()
                  .get(XdsMessageHeaderConstants.XdsPixManagerQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_PIX_MANAGER_QUERY_RESPONSE_PATIENT_IDENTIFIER_EXTENSIONS))[0]);
   }

   @Autowired
   public void setRemotingManager(RemotingManager remotingManager)
   {
      this.remotingManager = remotingManager;
   }
}