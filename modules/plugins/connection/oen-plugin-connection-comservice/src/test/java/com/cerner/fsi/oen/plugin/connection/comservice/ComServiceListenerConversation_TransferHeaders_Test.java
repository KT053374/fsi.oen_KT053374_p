package com.cerner.fsi.oen.plugin.connection.comservice;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.Assert;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext.ReplyContext;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.protocol.BaseProtocol;
import com.cerner.fsi.oen.model.protocol.Protocol;

public class ComServiceListenerConversation_TransferHeaders_Test 
{
   ComServiceListenerConversation comServiceListenerConversation;
   MessageHeaders messageHeadersInput;
   ReplyContext replyContext;
   WritableMessageContext messageContext;

   @Before
   public void before()
   {
      ComServiceContext serviceContext = mock(ComServiceContext.class);
      ComServiceListenerConnection connection = mock(ComServiceListenerConnection.class);
      ComServiceListenerConnectionAdapter comServiceListenerConnectionAdapter = spy(new ComServiceListenerConnectionAdapter());
      when(connection.getConnectionAdapter()).thenReturn(comServiceListenerConnectionAdapter);
      Endpoint endpoint = mock(Endpoint.class);
      when(comServiceListenerConnectionAdapter.getEndpoint()).thenReturn(endpoint);
      OenContext oenContext = mock(OenContext.class);
      when(endpoint.getOenContext()).thenReturn(oenContext);
      Protocol activeProtocol = mock(Protocol.class);
      Mockito.<Class<? extends Protocol>> when(activeProtocol.getType()).thenReturn(BaseProtocol.class);
      when(endpoint.getActiveProtocol()).thenReturn(activeProtocol);
      OenLock connectionLock = mock(OenLock.class);
      comServiceListenerConversation = new ComServiceListenerConversation(serviceContext, connection, connectionLock);
      messageContext = mock(WritableMessageContext.class);
      messageHeadersInput = new MessageHeaders();
      when(messageContext.getMessageHeaders()).thenReturn(messageHeadersInput);
      replyContext = new ReplyContext("booga".getBytes());
   }

   @Test
   public void testEachMessageHeaderWithPrefixIsAddedToReplyHeader() throws Exception
   {
      messageHeadersInput.set(
            ComServiceListenerMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_COMSERVICE_LISTENER_RESPONSE_SUBSTATUSES + "booga1",
            "booga2");
      comServiceListenerConversation.transferHeaders(messageContext, replyContext);
      Map<String, Object> messageHeaders = replyContext.getMessageHeaders();
      Assert.assertEquals(
            "booga2",
            messageHeaders.get(ComServiceListenerMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_COMSERVICE_LISTENER_RESPONSE_SUBSTATUSES
                  + "booga1"));
   }

   @Test
   public void testMessageHeaderWithOutPrefixIsNotAddedToReplyHeader() throws Exception
   {
      messageHeadersInput.set("booga", "booga2");
      comServiceListenerConversation.transferHeaders(messageContext, replyContext);
      Map<String, Object> messageHeaders = replyContext.getMessageHeaders();
      Assert.assertNull(messageHeaders.get("booga"));
   }
}