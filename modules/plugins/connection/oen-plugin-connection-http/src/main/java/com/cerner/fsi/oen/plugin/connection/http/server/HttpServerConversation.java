package com.cerner.fsi.oen.plugin.connection.http.server;

import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServletInputStream;
import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServletOutputStream;
import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServletParameters;
import com.cerner.fsi.oen.model.connection.conversation.BasePushBasedConversation;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.connection.conversation.OpenConversationException;
import com.cerner.fsi.oen.model.connection.conversation.ReadException;
import com.cerner.fsi.oen.model.connection.conversation.WriteException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;

public class HttpServerConversation extends BasePushBasedConversation<HttpServerConnectionAdapter>
{
   private final HttpProtocolDecoder protocolDecoder;

   private final HttpProtocolEncoder protocolEncoder;

   private final com.cerner.fsi.oen.http.server.HttpServerConnection modelHttpServerConnection;

   private volatile HttpServletInputStream in;

   private volatile HttpServletOutputStream out;

   public HttpServerConversation(HttpServerConnection connection, OenLock connectionLock)
   {
      super(connection, connectionLock);

      this.modelHttpServerConnection = connection.getModelHttpServerConnection();
      this.protocolDecoder = new HttpProtocolDecoder();
      this.protocolEncoder = new HttpProtocolEncoder();
   }

   @Override
   protected void doOpen() throws IOException, OpenConversationException
   {
      in = modelHttpServerConnection.getHttpServletInputStream();
      out = modelHttpServerConnection.getHttpServletOutputStream();

      modelHttpServerConnection.setReceiveWork(getReceiveWork());
   }

   @Override
   protected Map<String, Object> doInitHeaders()
   {
      HttpServletRequest request = modelHttpServerConnection.getHttpServletParameters().getRequest();

      Map<String, Object> headers = new HashMap<String, Object>();

      @SuppressWarnings("unchecked")
      Enumeration<String> headerNames = request.getHeaderNames();
      while (headerNames.hasMoreElements())
      {
         String headerName = headerNames.nextElement();
         String headerValue = request.getHeader(headerName);
         headers.put(HttpServerMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_HTTP_SERVER_REQUEST_HEADER + headerName, headerValue);
      }

      @SuppressWarnings("unchecked")
      Map<String, String> oenParameterMap = (Map<String, String>) request.getAttribute(HttpServletParameters.OEN_PARAMETER_MAP);
      for (Entry<String, String> entry : oenParameterMap.entrySet())
      {
         String headerName = entry.getKey();
         String headerValue = entry.getValue();
         headers.put(headerName, headerValue);
      }

      return headers;
   }

   @Override
   protected MessagePayload<?> doRead(Map<String, Object> headers) throws IOException, ReadException
   {
      return MessagePayloadBuilder.createBytesPayload(protocolDecoder.decode(in), protocol.getCharset());
   }

   @Override
   protected void doWrite(WritableMessageContext messageContext) throws IOException, UnsupportedTypeConversionException,
         WriteException, InterruptedException
   {
      if (messageContext instanceof AckMessageContext && ((AckMessageContext) messageContext).isNacked())
      {
         HttpServletResponse response = modelHttpServerConnection.getHttpServletParameters().getResponse();
         response.setStatus(connectionAdapter.getNackHttpStatusCode());
      }

      byte[] payload = messageContext.getMessagePayload().getContent(byte[].class,
            new StringToBytesTypeConverter(protocol.getCharset()));

      if (payload == null)
      {
         // Send blank rather than null payload if only the response status code should be sent.
         payload = new byte[0];
      }

      protocolEncoder.encode(out, payload);
   }

   @Override
   protected void doFlush() throws Exception
   {
      out.flush();
   }

   @Override
   protected void doClose() throws IOException, CloseConversationException, InterruptedException
   {
      HttpServletInputStream in = this.in;
      if (in != null)
      {
         in.close();
         this.in = null;
      }

      HttpServletOutputStream out = this.out;
      if (out != null)
      {
         out.close();
         this.out = null;
      }
   }

   @Override
   public ProtocolDecoder<?> getProtocolDecoder()
   {
      return protocolDecoder;
   }

   @Override
   public ProtocolEncoder<?, ?> getProtocolEncoder()
   {
      return protocolEncoder;
   }

}
