package com.cerner.fsi.oen.plugin.connection.http.client;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.performance.OenProfiler;
import com.cerner.fsi.oen.http.client.HttpClientRequest;
import com.cerner.fsi.oen.http.client.HttpClientResponse;
import com.cerner.fsi.oen.http.client.HttpRequestEntity;
import com.cerner.fsi.oen.http.client.HttpRequestParameters;
import com.cerner.fsi.oen.http.client.apache.ApacheHttpClient;
import com.cerner.fsi.oen.model.connection.conversation.ReadException;
import com.cerner.fsi.oen.model.connection.conversation.WriteException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.controller.MockOenContext;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadImpl;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.message.payload.BytesToStringTypeConverter;
import com.cerner.fsi.oen.model.controller.MockConnectionAdapter;
import com.cerner.fsi.oen.model.controller.MockDestinationEndpoint;
import com.cerner.fsi.oen.model.protocol.NullProtocol;
import com.cerner.fsi.oen.model.protocol.Protocol;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.LinkedList;
import java.util.HashMap;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(MockitoJUnitRunner.class)
public class HttpClientConversationTest
{
   private HttpClientConversation httpClientConversation;
   @Mock
   private HttpClientConnection mockHttpClientConnection;
   @Mock
   private WritableMessageContext writableMessageContext;
   @Mock
   private ApacheHttpClient apacheHttpClient;
   @Mock
   private MessageHeaders messageHeaders;
   @Mock
   private HttpClientRequest clientRequest;
   @Mock
   private HttpRequestEntity requestEntity;
   @Mock
   private MessagePayloadImpl messagePayload;
   @Mock
   private HttpRequestParameters requestParameters;
   @Mock
   private HttpClientResponse clientResponse;

   private final String ENCODING = "UTF-16";
   private final String INCORRECT_ENCODING = "UTF-8";
   private final String PAYLOAD_MESSAGE = "String to test the encoding used for payloads doesn't default to UTF-8.";

   @Test
   public void testDoReadNullEntity() throws WriteException, InterruptedException, UnsupportedTypeConversionException, IOException,
         ReadException, URISyntaxException
   {
      URI uri = new URI("test.string.net");
      MockDestinationEndpoint mockDestinationEndpoint = new MockDestinationEndpoint(new MockConnectionAdapter(uri), "test-endpoint", "test endpoint", 123456789L)
      {
         @Override
         public Protocol getActiveProtocol()
         {
            return new NullProtocol();
         }

         @Override
         public OenContext getOenContext()
         {
            return new MockOenContext("test", "test", 1234567L, "test")
            {
               @Override
               public OenProfiler getProfiler()
               {
                  return null;
               }
            };
         }
      };

      when(writableMessageContext.getMessageHeaders()).thenReturn(messageHeaders);
      when(apacheHttpClient.createRequest()).thenReturn(clientRequest);
      when(messageHeaders.get(any(String.class))).thenReturn(null);
      when(clientRequest.getEntity()).thenReturn(requestEntity);
      when(requestEntity.getCharset()).thenReturn(ENCODING);
      when(writableMessageContext.getMessagePayload()).thenReturn(messagePayload);
      when(messagePayload.getContent(any(), any())).thenReturn(new byte[] {});
      when(clientRequest.getParameters()).thenReturn(requestParameters);
      when(clientRequest.execute()).thenReturn(clientResponse);
      when(clientResponse.getEntity()).thenReturn(requestEntity);
      when(requestEntity.getContent()).thenReturn(IOUtils.toInputStream(PAYLOAD_MESSAGE, ENCODING));
      when(clientResponse.getHeaders()).thenReturn(new HttpClientResponse.NameValuePair[] {});

      HttpClientConnectionAdapter connectionAdapter = new HttpClientConnectionAdapter(mockDestinationEndpoint);
      mockHttpClientConnection = new HttpClientConnection(apacheHttpClient, false, false, uri, connectionAdapter);
      OenLock oenLock = new OenLock();
      httpClientConversation = new HttpClientConversation(mockHttpClientConnection, oenLock);
      httpClientConversation.doWrite(writableMessageContext);

      MessagePayloadImpl responsePayload = (MessagePayloadImpl) httpClientConversation.doRead(new HashMap<String, Object>());
      LinkedList typeConverters = (LinkedList) responsePayload.getTypeConverters(byte[].class, String.class);

      String payload = (String) responsePayload.getContent(String.class, (BytesToStringTypeConverter) typeConverters.get(0));
      String incorrectPayload = (String) responsePayload.getContent(String.class,
            new BytesToStringTypeConverter(INCORRECT_ENCODING));

      assertNotEquals(PAYLOAD_MESSAGE, incorrectPayload);
      assertEquals(PAYLOAD_MESSAGE, payload);
      assertNotNull(responsePayload);
   }
}
