package com.cerner.fsi.oen.model.connection;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.TestOenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageProcessor;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.protocol.decoder.StreamProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.StreamProtocolEncoder;

public abstract class BaseSimpleSourceEndpointConnectionAdapterTest<C extends ConnectionAdapter<?>, P extends Protocol> extends
      BaseConnectionAdapterTest<C, P>
{
   @Test
   public void testConnectAndReceive_SingleSession_SingleMessage() throws Exception
   {
      ExternalTestSender tester = createExternalTestConnection();

      byte[] testMessage = tester.createTestMessage();

      tester.openConnection();
      tester.sendMessage(testMessage);

      byte[] echo = tester.receiveAck();
      tester.closeConnection();

      Assert.assertArrayEquals(testMessage, echo);
   }

   protected Endpoint createEndpoint(C connectionAdapter, P protocol, TestOenContext oenContext)
   {
      SourceEndpoint sourceEndpoint = new EndpointTestHelper.SourceEndpointBuilder()//
      .connectionAdapter(connectionAdapter)
            .protocol(protocol)
            .oenContext(oenContext)
            .mockConnector(false)
            .build();
      return sourceEndpoint;
   }

   @Override
   protected abstract ExternalTestSender createExternalTestConnection();

   protected abstract class ExternalTestSender extends ExternalTestConnection
   {
      public ExternalTestSender()
      {
      }

      protected void sendMessage(byte[] message) throws Exception
      {
         sendMessages(Collections.singletonList(message));
      }

      protected void sendMessages(List<byte[]> messages) throws Exception
      {
         StreamProtocolEncoder<OutputStream> encoder = new StreamProtocolEncoder<OutputStream>();
         encoder.init(protocol);

         for (byte[] message : messages)
         {
            getOutputStream().write(encoder.encode(getOutputStream(), message));
         }

         getOutputStream().flush();
      }

      protected byte[] receiveAck() throws Exception
      {
         return receiveAcks().get(0);
      }

      protected List<byte[]> receiveAcks() throws Exception
      {
         List<byte[]> acksReceived = new LinkedList<byte[]>();

         StreamProtocolDecoder<InputStream> decoder = new StreamProtocolDecoder<InputStream>();
         decoder.init(protocol);

         while (!decoder.isEof())
         {
            byte[] ack = decoder.decode(getInputStream());
            if (ack != null)
               acksReceived.add(ack);
         }

         return acksReceived;
      }
   }

   @Override
   protected MessageProcessor createMessageProcessor(ComChannel comChannel)
   {
      return new WriteAckTestMessageProcessor(comChannel)
      {
      };
   }

   protected abstract class WriteAckTestMessageProcessor extends TestMessageProcessor
   {
      public WriteAckTestMessageProcessor(ComChannel channel)
      {
         super(channel);
      }

      @Override
      protected void doProcessMessage(FlowMessageContext messageContext) throws InterruptedException
      {
         SourceMessageContext sourceMessage = messageContext.getSourceMessage();

         Conversation<?> conversation = sourceMessage.getConversation();

         AckMessageContext ackMessage = sourceMessage.getMessageExchange().createAckMessage(sourceMessage,
               new HashMap<String, Object>());

         try
         {
            MessagePayload<?> ackMessagePayload = MessagePayloadBuilder.createStringPayload(createAckMessage(
                  sourceMessage.getMessageHeaders().getAll(), sourceMessage.getMessagePayload().getContent(String.class)));

            ackMessage.transformMessagePayload(ackMessagePayload);

            conversation.write(ackMessage);
            conversation.flush();
            conversation.pauseUntilFlushed(WAIT_TIME);
            conversation.confirmAcknowledgment();
         }
         catch (Exception e)
         {
            throw new RuntimeException(e);
         }
      }

      protected String createAckMessage(Map<String, Object> headers, String content)
      {
         return content;
      }
   }
}
