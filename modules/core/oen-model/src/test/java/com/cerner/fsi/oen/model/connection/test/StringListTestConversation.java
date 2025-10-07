package com.cerner.fsi.oen.model.connection.test;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.conversation.BaseConversation;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.connection.conversation.FlushException;
import com.cerner.fsi.oen.model.connection.conversation.ReadException;
import com.cerner.fsi.oen.model.connection.test.StringListTestService.StringListTestPipe;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.decoder.StreamProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;
import com.cerner.fsi.oen.model.protocol.encoder.StreamProtocolEncoder;

public class StringListTestConversation extends BaseConversation<StringListTestConnectionAdapter>
{
   private final StringListTestPipe stringListTestPipe;

   private final StreamProtocolDecoder<InputStream> protocolDecoder = new StreamProtocolDecoder<InputStream>();

   private final StreamProtocolEncoder<OutputStream> protocolEncoder = new StreamProtocolEncoder<OutputStream>();

   public StringListTestConversation(StringListTestConnection connection, OenLock connectionLock)
   {
      super(connection, connectionLock);

      stringListTestPipe = connection.getStringListTestPipe();
   }

   @Override
   protected void doOpen() throws Exception
   {
   }

   @Override
   protected MessagePayload<?> doRead(Map<String, Object> headers) throws Exception
   {
      byte[] message = protocolDecoder.decode(stringListTestPipe.readerPipe.sink);

      MessagePayload<?> payload = MessagePayloadBuilder.createBytesPayload(message, endpoint.getActiveProtocol().getCharset());
      return payload;
   }

   @Override
   protected boolean doNacked() throws ReadException
   {
      return false;
   }

   @Override
   protected void doWrite(WritableMessageContext messageContext) throws Exception
   {
      final byte[] payload = messageContext.getMessagePayload().getContent(byte[].class,
            new StringToBytesTypeConverter(endpoint.getActiveProtocol().getCharset()));

      protocolEncoder.encode(stringListTestPipe.writerPipe.source, payload);
   }

   @Override
   protected void doFlush() throws IOException, FlushException
   {
      stringListTestPipe.writerPipe.source.flush();
   }

   @Override
   protected void doClose() throws IOException, CloseConversationException
   {
      stringListTestPipe.close();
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
