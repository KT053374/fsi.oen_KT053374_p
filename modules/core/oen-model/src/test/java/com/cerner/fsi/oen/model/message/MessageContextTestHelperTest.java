package com.cerner.fsi.oen.model.message;

import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper.DestinationAckMessageContextBuilder;

public class MessageContextTestHelperTest
{
   @Test
   public void testCreateSourceMessageContextAllDefaults()
   {
      SourceMessageContext messageContext = new MessageContextTestHelper.SourceMessageContextBuilder().build();

      assertDefaulted(messageContext, 0);
   }

   @Test
   public void testCreateSourceMessageContextAllExplicit()
   {
      ComChannel comChannel = new ComChannelTestHelper.ComChannelBuilder().build();

      SourceEndpoint sourceEndpoint = new EndpointTestHelper.SourceEndpointBuilder().build();
      EndpointTestHelper.register(sourceEndpoint, comChannel);
      EndpointTestHelper.activate(sourceEndpoint);

      Conversation<?> conversation = EndpointTestHelper.connect(sourceEndpoint.getConnectionAdapter());
      MessageExchange messageExchange = new MessageExchange(conversation);

      Map<String, Object> headers = new HashMap<String, Object>(1);
      String myHeader = "myHeader1";
      String myHeaderValue = "myHeader1Value";
      headers.put(myHeader, myHeaderValue);

      String payload = "myPayload";

      SourceMessageContext messageContext = new MessageContextTestHelper.SourceMessageContextBuilder().comChannel(comChannel)
            .messageExchange(messageExchange)
            .sourceEndpoint(sourceEndpoint)
            .headers(headers)
            .payload(payload)
            .build();

      // There are 3 message headers; 1 explicitly set and 2 defaults.
      assertMessageHeaders(messageContext, 3, messageExchange.getMessageId(), 0);
      Assert.assertEquals(myHeaderValue, messageContext.getMessageHeaders().get(myHeader));

      Assert.assertEquals(messageExchange, messageContext.getMessageExchange());
      Assert.assertEquals(sourceEndpoint, messageContext.getEndpoint());
      Assert.assertEquals(conversation, messageContext.getConversation());

      assertState(messageContext);
      assertState(sourceEndpoint, conversation.getConnection(), conversation);

      // There is payload content.
      Assert.assertEquals(payload, messageContext.getMessagePayload().getContent());
   }

   @Test
   public void testCreateFlowMessageContextAllDefaults()
   {
      FlowMessageContext messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();

      assertDefaulted(messageContext, 0);
      assertDefaulted(messageContext.getSourceMessage(), 0);

      // Same default source endpoint used for both messages.
      Assert.assertEquals(messageContext.getSourceMessage().getEndpoint(), messageContext.getEndpoint());

      // Same comchannel registered to the source endpoint and associated to the flow message.
      Assert.assertEquals(messageContext.getEndpoint().getRegisteredComChannels().iterator().next(), messageContext.getComChannel());

      // Endpoint added to the comchannel.
      Assert.assertEquals(1, messageContext.getComChannel().getEndpoints().size());
   }

   @Test
   public void testCreateFlowMessageContextAllExplicit()
   {
      ComChannel comChannel = new ComChannelTestHelper.ComChannelBuilder().build();

      SourceEndpoint sourceEndpoint = new EndpointTestHelper.SourceEndpointBuilder().build();
      EndpointTestHelper.register(sourceEndpoint, comChannel);
      EndpointTestHelper.activate(sourceEndpoint);

      Conversation<?> conversation = EndpointTestHelper.connect(sourceEndpoint.getConnectionAdapter());
      MessageExchange messageExchange = new MessageExchange(conversation);

      Map<String, Object> headers = new HashMap<String, Object>(1);
      String myHeader1 = "myHeader1";
      String myHeader1Value = "myHeader1Value";
      headers.put(myHeader1, myHeader1Value);

      String payload1 = "myPayload1";

      SourceMessageContext sourceMessage = new MessageContextTestHelper.SourceMessageContextBuilder().comChannel(comChannel)
            .messageExchange(messageExchange)
            .sourceEndpoint(sourceEndpoint)
            .headers(headers)
            .payload(payload1)
            .build();

      headers = new HashMap<String, Object>(1);
      String myHeader2 = "myHeader2";
      String myHeader2Value = "myHeader2Value";
      headers.put(myHeader2, myHeader2Value);

      String payload2 = "myPayload2";

      FlowMessageContext messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().comChannel(comChannel)
            .messageExchange(messageExchange)
            .sourceEndpoint(sourceEndpoint)
            .sourceMessage(sourceMessage)
            .headers(headers)
            .payload(payload2)
            .build();

      // There are 4 message headers; 2 explicitly set (one inherited from source) and 2 defaults.
      assertMessageHeaders(messageContext, 4, messageExchange.getMessageId(), 0);
      Assert.assertEquals(myHeader1Value, messageContext.getMessageHeaders().get(myHeader1));
      Assert.assertEquals(myHeader2Value, messageContext.getMessageHeaders().get(myHeader2));

      Assert.assertEquals(messageExchange, messageContext.getMessageExchange());
      Assert.assertEquals(sourceEndpoint, messageContext.getEndpoint());
      Assert.assertEquals(conversation, messageContext.getConversation());

      assertState(messageContext);
      assertState(sourceEndpoint, conversation.getConnection(), conversation);

      // There is payload content.
      Assert.assertEquals(payload2, messageContext.getMessagePayload().getContent());

      // Same default source endpoint used for both messages.
      Assert.assertEquals(messageContext.getSourceMessage().getEndpoint(), messageContext.getEndpoint());

      // Same comchannel registered to the source endpoint and associated to the flow message.
      Assert.assertEquals(messageContext.getEndpoint().getRegisteredComChannels().iterator().next(), messageContext.getComChannel());

      // Endpoint added to the comchannel.
      Assert.assertEquals(1, messageContext.getComChannel().getEndpoints().size());
   }

   @Test
   public void testCreateDestinationMessageContextAllDefaults()
   {
      DestinationMessageContext messageContext = new MessageContextTestHelper.DestinationMessageContextBuilder().build();

      assertDefaulted(messageContext, 1);
      assertDefaulted(messageContext.getFlowMessage(), 0);
      assertDefaulted(messageContext.getFlowMessage().getSourceMessage(), 0);

      // Same default comchannel used for both destination and flow messages.
      Assert.assertEquals(messageContext.getFlowMessage().getComChannel(), messageContext.getComChannel());

      // Two endpoints (source and destination) added to the comchannel.
      Assert.assertEquals(2, messageContext.getComChannel().getEndpoints().size());
   }

   @Test
   public void testCreateDestinationMessageContextAllExplicit()
   {
      ComChannel comChannel = new ComChannelTestHelper.ComChannelBuilder().build();

      SourceEndpoint sourceEndpoint = new EndpointTestHelper.SourceEndpointBuilder().build();
      EndpointTestHelper.register(sourceEndpoint, comChannel);
      EndpointTestHelper.activate(sourceEndpoint);

      Conversation<?> conversation = EndpointTestHelper.connect(sourceEndpoint.getConnectionAdapter());
      MessageExchange messageExchange = new MessageExchange(conversation);

      Map<String, Object> headers = new HashMap<String, Object>(1);
      String myHeader1 = "myHeader1";
      String myHeader1Value = "myHeader1Value";
      headers.put(myHeader1, myHeader1Value);

      String payload1 = "myPayload1";

      SourceMessageContext sourceMessage = new MessageContextTestHelper.SourceMessageContextBuilder().comChannel(comChannel)
            .messageExchange(messageExchange)
            .sourceEndpoint(sourceEndpoint)
            .headers(headers)
            .payload(payload1)
            .build();

      headers = new HashMap<String, Object>(1);
      String myHeader2 = "myHeader2";
      String myHeader2Value = "myHeader2Value";
      headers.put(myHeader2, myHeader2Value);

      String payload2 = "myPayload2";

      FlowMessageContext flowMessage = new MessageContextTestHelper.FlowMessageContextBuilder().comChannel(comChannel)
            .messageExchange(messageExchange)
            .sourceEndpoint(sourceEndpoint)
            .sourceMessage(sourceMessage)
            .headers(headers)
            .payload(payload2)
            .build();

      DestinationEndpoint destinationEndpoint = new EndpointTestHelper.DestinationEndpointBuilder().build();

      headers = new HashMap<String, Object>(1);
      String myHeader3 = "myHeader3";
      String myHeader3Value = "myHeader3Value";
      headers.put(myHeader3, myHeader3Value);

      String payload3 = "myPayload3";

      DestinationMessageContext messageContext = new MessageContextTestHelper.DestinationMessageContextBuilder().comChannel(
            comChannel)
            .messageExchange(messageExchange)
            .sourceEndpoint(sourceEndpoint)
            .destinationEndpoint(destinationEndpoint)
            .sourceMessage(sourceMessage)
            .flowMessage(flowMessage)
            .headers(headers)
            .payload(payload3)
            .build();

      // There are 5 message headers; 3 explicitly set (one inherited from source, one from flow)
      // and 2 defaults.
      assertMessageHeaders(messageContext, 5, messageExchange.getMessageId(), 1);
      Assert.assertEquals(myHeader1Value, messageContext.getMessageHeaders().get(myHeader1));
      Assert.assertEquals(myHeader2Value, messageContext.getMessageHeaders().get(myHeader2));
      Assert.assertEquals(myHeader3Value, messageContext.getMessageHeaders().get(myHeader3));

      Assert.assertEquals(messageExchange, messageContext.getMessageExchange());
      Assert.assertEquals(destinationEndpoint, messageContext.getEndpoint());

      assertState(messageContext);
      assertState(sourceEndpoint, conversation.getConnection(), conversation);

      // There is payload content.
      Assert.assertEquals(payload3, messageContext.getMessagePayload().getContent());

      // Same default comchannel used for both destination and flow messages.
      Assert.assertEquals(messageContext.getFlowMessage().getComChannel(), messageContext.getComChannel());

      // Two endpoints (source and destination) added to the comchannel.
      Assert.assertEquals(2, messageContext.getComChannel().getEndpoints().size());
   }

   @Test
   public void testCreateSourceAckMessageContextAllDefaults()
   {
      AckMessageContext messageContext = new MessageContextTestHelper.SourceAckMessageContextBuilder().build();

      assertDefaulted(messageContext, 1);
      assertDefaulted(messageContext.getAckSubjectMessage(), 0);

      // Ack subject is a Source Message.
      Assert.assertTrue(messageContext.getAckSubjectMessage() instanceof SourceMessageContext);

      // Endpoint is a Source.
      Assert.assertTrue(messageContext.getEndpoint() instanceof SourceEndpoint);

      // Same default source endpoint used for both messages.
      Assert.assertEquals(messageContext.getAckSubjectMessage().getEndpoint(), messageContext.getEndpoint());
   }

   @Test
   public void testCreateSourceAckMessageContextAllExplicit()
   {
      ComChannel comChannel = new ComChannelTestHelper.ComChannelBuilder().build();

      SourceEndpoint sourceEndpoint = new EndpointTestHelper.SourceEndpointBuilder().build();
      EndpointTestHelper.register(sourceEndpoint, comChannel);
      EndpointTestHelper.activate(sourceEndpoint);

      Conversation<?> conversation = EndpointTestHelper.connect(sourceEndpoint.getConnectionAdapter());
      MessageExchange messageExchange = new MessageExchange(conversation);

      Map<String, Object> headers = new HashMap<String, Object>(1);
      String myHeader = "myHeader1";
      String myHeaderValue = "myHeader1Value";
      headers.put(myHeader, myHeaderValue);

      String payload = "myPayload";

      SourceMessageContext sourceMessage = new MessageContextTestHelper.SourceMessageContextBuilder().comChannel(comChannel)
            .messageExchange(messageExchange)
            .sourceEndpoint(sourceEndpoint)
            .headers(headers)
            .payload(payload)
            .build();

      headers = new HashMap<String, Object>(1);
      String myHeader2 = "myHeader2";
      String myHeader2Value = "myHeader2Value";
      headers.put(myHeader2, myHeader2Value);

      String payload2 = "myPayload2";

      AckMessageContext messageContext = new MessageContextTestHelper.SourceAckMessageContextBuilder().comChannel(comChannel)
            .sourceEndpoint(sourceEndpoint)
            .messageExchange(messageExchange)
            .sourceMessage(sourceMessage)
            .headers(headers)
            .payload(payload2)
            .build();

      // There are 3 message headers; 1 explicitly set (from ack) and 2 defaults.
      assertMessageHeaders(messageContext, 3, messageExchange.getMessageId(), 1);
      Assert.assertNull(messageContext.getMessageHeaders().get(myHeader));
      Assert.assertEquals(myHeader2Value, messageContext.getMessageHeaders().get(myHeader2));

      Assert.assertEquals(messageExchange, messageContext.getMessageExchange());
      Assert.assertEquals(sourceEndpoint, messageContext.getEndpoint());
      Assert.assertEquals(conversation, messageContext.getConversation());

      assertState(messageContext);
      assertState(sourceEndpoint, conversation.getConnection(), conversation);

      // There is payload content.
      Assert.assertEquals(payload2, messageContext.getMessagePayload().getContent());

      // Ack subject is a Source Message.
      Assert.assertTrue(messageContext.getAckSubjectMessage() instanceof SourceMessageContext);

      // Endpoint is a Source.
      Assert.assertTrue(messageContext.getEndpoint() instanceof SourceEndpoint);

      // Same default source endpoint used for both messages.
      Assert.assertEquals(messageContext.getAckSubjectMessage().getEndpoint(), messageContext.getEndpoint());
   }

   @Test
   public void testCreateDestinationAckMessageContextAllDefaults()
   {
      System.out.println("test");
      DestinationAckMessageContextBuilder builder = new MessageContextTestHelper.DestinationAckMessageContextBuilder();
      System.out.println(builder);
      AckMessageContext messageContext = builder.build();

      assertDefaulted(messageContext, 2);
      assertDefaulted(messageContext.getAckSubjectMessage(), 1);

      // Ack subject is a Destination Message.
      Assert.assertTrue(messageContext.getAckSubjectMessage() instanceof DestinationMessageContext);

      // Endpoint is a Destination.
      Assert.assertTrue(messageContext.getEndpoint() instanceof DestinationEndpoint);

      // Two endpoints (source and destination) added to the comchannel.
      Assert.assertEquals(2, ((DestinationMessageContext) messageContext.getAckSubjectMessage()).getComChannel()
            .getEndpoints()
            .size());
   }

   @Test
   public void testCreateDestinationAckMessageContextAllExplicit()
   {
      ComChannel comChannel = new ComChannelTestHelper.ComChannelBuilder().build();

      SourceEndpoint sourceEndpoint = new EndpointTestHelper.SourceEndpointBuilder().build();
      EndpointTestHelper.register(sourceEndpoint, comChannel);
      EndpointTestHelper.activate(sourceEndpoint);

      Conversation<?> conversation = EndpointTestHelper.connect(sourceEndpoint.getConnectionAdapter());
      MessageExchange messageExchange = new MessageExchange(conversation);

      Map<String, Object> headers = new HashMap<String, Object>(1);
      String myHeader1 = "myHeader1";
      String myHeader1Value = "myHeader1Value";
      headers.put(myHeader1, myHeader1Value);

      String payload1 = "myPayload1";

      SourceMessageContext sourceMessage = new MessageContextTestHelper.SourceMessageContextBuilder().comChannel(comChannel)
            .messageExchange(messageExchange)
            .sourceEndpoint(sourceEndpoint)
            .headers(headers)
            .payload(payload1)
            .build();

      headers = new HashMap<String, Object>(1);
      String myHeader2 = "myHeader2";
      String myHeader2Value = "myHeader2Value";
      headers.put(myHeader2, myHeader2Value);

      String payload2 = "myPayload2";

      FlowMessageContext flowMessage = new MessageContextTestHelper.FlowMessageContextBuilder().comChannel(comChannel)
            .messageExchange(messageExchange)
            .sourceEndpoint(sourceEndpoint)
            .sourceMessage(sourceMessage)
            .headers(headers)
            .payload(payload2)
            .build();

      DestinationEndpoint destinationEndpoint = new EndpointTestHelper.DestinationEndpointBuilder().build();

      headers = new HashMap<String, Object>(1);
      String myHeader3 = "myHeader3";
      String myHeader3Value = "myHeader3Value";
      headers.put(myHeader3, myHeader3Value);

      String payload3 = "myPayload3";

      DestinationMessageContext destinationMessage = new MessageContextTestHelper.DestinationMessageContextBuilder().comChannel(
            comChannel)
            .messageExchange(messageExchange)
            .sourceEndpoint(sourceEndpoint)
            .destinationEndpoint(destinationEndpoint)
            .sourceMessage(sourceMessage)
            .flowMessage(flowMessage)
            .headers(headers)
            .payload(payload3)
            .build();

      headers = new HashMap<String, Object>(1);
      String myHeader4 = "myHeader4";
      String myHeader4Value = "myHeader4Value";
      headers.put(myHeader4, myHeader4Value);

      String payload4 = "myPayload4";

      AckMessageContext messageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().comChannel(comChannel)
            .messageExchange(messageExchange)
            .sourceEndpoint(sourceEndpoint)
            .destinationEndpoint(destinationEndpoint)
            .sourceMessage(sourceMessage)
            .flowMessage(flowMessage)
            .destinationMessage(destinationMessage)
            .headers(headers)
            .payload(payload4)
            .build();

      // There are 5 message headers; 3 explicitly set (one inherited from source, one from flow,
      // one from ack) and 2 defaults.
      assertMessageHeaders(messageContext, 5, messageExchange.getMessageId(), 2);
      Assert.assertEquals(myHeader1Value, messageContext.getMessageHeaders().get(myHeader1));
      Assert.assertEquals(myHeader2Value, messageContext.getMessageHeaders().get(myHeader2));
      Assert.assertNull(messageContext.getMessageHeaders().get(myHeader3));
      Assert.assertEquals(myHeader4Value, messageContext.getMessageHeaders().get(myHeader4));

      Assert.assertEquals(messageExchange, messageContext.getMessageExchange());
      Assert.assertEquals(destinationEndpoint, messageContext.getEndpoint());

      assertState(messageContext);
      assertState(sourceEndpoint, conversation.getConnection(), conversation);

      // There is payload content.
      Assert.assertEquals(payload4, messageContext.getMessagePayload().getContent());

      // Ack subject is a Destination Message.
      Assert.assertTrue(messageContext.getAckSubjectMessage() instanceof DestinationMessageContext);

      // Endpoint is a Destination.
      Assert.assertTrue(messageContext.getEndpoint() instanceof DestinationEndpoint);

      // Two endpoints (source and destination) added to the comchannel.
      Assert.assertEquals(2, ((DestinationMessageContext) messageContext.getAckSubjectMessage()).getComChannel()
            .getEndpoints()
            .size());
   }

   private static void assertDefaulted(MessageContext messageContext, int expectedSequenceHeaderValue)
   {
      assertDefaultMessageHeaders(messageContext, expectedSequenceHeaderValue);
      assertDefaultEndpointState(messageContext);

      // There is no payload content.
      Assert.assertNull(messageContext.getMessagePayload().getContent());
   }

   private static void assertDefaultMessageHeaders(MessageContext messageContext, int expectedSequenceHeaderValue)
   {
      Assert.assertNotNull(messageContext.getMessageHeaders());

      // There are only 2 default message headers; the generated id and the expected sequence.
      assertMessageHeaders(messageContext, 2, messageContext.getMessageExchange().getMessageId(), expectedSequenceHeaderValue);
   }

   private static void assertMessageHeaders(MessageContext messageContext, int expectedMessageHeaderCount,
         String expectedMessageId, int expectedSequenceHeaderValue)
   {
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      Assert.assertNotNull(messageContext.getMessageHeaders());

      Assert.assertEquals(expectedMessageHeaderCount, messageHeaders.getAll().size());
      Assert.assertEquals(expectedMessageId, messageHeaders.get(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_ID));
      Assert.assertEquals(expectedSequenceHeaderValue, messageHeaders.get(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_SEQUENCE));
   }

   private static void assertDefaultEndpointState(MessageContext messageContext)
   {
      Assert.assertEquals(1, messageContext.getEndpoint().getRegisteredComChannels().size());
      assertState(messageContext.getEndpoint(), messageContext.getConnection(), messageContext.getConversation());
   }

   private static void assertState(MessageContext messageContext)
   {
      Endpoint endpoint = messageContext.getEndpoint();
      Connection<?> connection = messageContext.getConnection();
      Conversation<?> conversation = messageContext.getConversation();

      assertState(endpoint, connection, conversation);
   }

   private static void assertState(Endpoint endpoint, Connection<?> connection, Conversation<?> conversation)
   {
      Assert.assertTrue(endpoint.isActive());
      Assert.assertTrue(endpoint.getConnectionAdapter().isInit());
      Assert.assertTrue(endpoint.getConnectionAdapter().isActive());
      Assert.assertTrue(connection.isConnected());
      Assert.assertTrue(conversation.isOpen());
   }
}
