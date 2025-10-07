package com.cerner.fsi.oen.plugin.connection.socket;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Map;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.conversation.BaseConversation;
import com.cerner.fsi.oen.model.connection.conversation.FlushException;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.protocol.decoder.StreamProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.StreamProtocolEncoder;

public class SocketConversation<C extends BaseSocketConnectionAdapter<?, ?>> extends BaseConversation<C>
{
   // This is the accepted Jumbo frame size, so this should work best.
   private static final int DEFAULT_OUT_BUFFER_SIZE = 9000;

   private InputStream in;

   private OutputStream out;

   private final Socket socket;

   private final StreamProtocolDecoder<InputStream> protocolDecoder;

   private final StreamProtocolEncoder<OutputStream> protocolEncoder;

   public SocketConversation(Socket socket, BaseSocketConnection<C> connection, OenLock connectionLock)
   {
      super(connection, connectionLock);
      this.socket = socket;
      protocolDecoder = new StreamProtocolDecoder<InputStream>();
      protocolEncoder = new StreamProtocolEncoder<OutputStream>();
   }

   @Override
   protected void doOpen() throws IOException
   {
      in = socket.getInputStream();
      out = new BufferedOutputStream(socket.getOutputStream(), DEFAULT_OUT_BUFFER_SIZE);
   }

   @Override
   protected MessagePayload<byte[]> doRead(Map<String, Object> headers) throws IOException
   {
      return MessagePayloadBuilder.createBytesPayload(protocolDecoder.decode(in), protocol.getCharset());
   }

   @Override
   protected void doWrite(WritableMessageContext messageContext) throws IOException, UnsupportedTypeConversionException
   {
      protocolEncoder.encode(out,
            messageContext.getMessagePayload().getContent(byte[].class, new StringToBytesTypeConverter(protocol.getCharset())));
   }

   @Override
   protected void doFlush() throws IOException, FlushException
   {
      out.flush();
   }

   @Override
   protected void doClose() throws IOException
   {
      in.close();
      out.close();

      in = null;
      out = null;
   }

   @Override
   public StreamProtocolDecoder<InputStream> getProtocolDecoder()
   {
      return protocolDecoder;
   }

   @Override
   public StreamProtocolEncoder<OutputStream> getProtocolEncoder()
   {
      return protocolEncoder;
   }
}
