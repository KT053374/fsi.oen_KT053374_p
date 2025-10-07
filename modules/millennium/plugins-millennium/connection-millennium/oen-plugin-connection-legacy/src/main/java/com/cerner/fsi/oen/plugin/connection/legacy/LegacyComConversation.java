package com.cerner.fsi.oen.plugin.connection.legacy;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.util.CompressionAssistant;
import com.cerner.fsi.oen.model.connection.conversation.BaseConversation;
import com.cerner.fsi.oen.model.message.MessageHeaderConstants;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;
import com.cerner.fsi.oen.plugin.connection.legacy.LegacyComCommunicator.LegacyComRequest;
import com.cerner.fsi.oen.plugin.connection.legacy.util.MessageInfo;
import com.cerner.fsi.oen.plugin.connection.legacy.util.MessageInfoGenerator;

public class LegacyComConversation extends BaseConversation<LegacyComConnectionAdapter>
{
   private final LegacyComCommunicator legacyComCommunicator;

   public LegacyComConversation(LegacyComConnection connection, OenLock connectionLock)
   {
      super(connection, connectionLock);

      this.legacyComCommunicator = connection.getLegacyComCommunicator();
   }

   @Override
   protected void doOpen() throws Exception
   {
   }

   @Override
   protected void doWrite(WritableMessageContext messageContext) throws Exception
   {
      String message = messageContext.getMessagePayload().getContent(String.class);
      String messageClass = (String) messageContext.getMessageHeaders().get(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_CLASS);

      MessageInfo messageInfo = MessageInfoGenerator.getMessageInfo(message, messageClass, messageContext.getId());

      byte[] compressedMessage = CompressionAssistant.compress(messageContext.getMessagePayload().getContent(byte[].class,
            new StringToBytesTypeConverter("US-ASCII")));

      LegacyComRequest request = new LegacyComRequest();
      request.messageInfo = messageInfo;
      request.message = compressedMessage;

      legacyComCommunicator.send(request);
   }

   @Override
   protected void doClose() throws Exception
   {
   }

   @Override
   public ProtocolDecoder<?> getProtocolDecoder()
   {
      return null;
   }

   @Override
   public ProtocolEncoder<?, ?> getProtocolEncoder()
   {
      return null;
   }

}
