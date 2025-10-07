package com.cerner.fsi.oen.plugin.connection.comservice;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext;
import com.cerner.fsi.oen.connection.comservice.ComServiceListenerIdentifier;
import com.cerner.fsi.oen.connection.comservice.SubStatus;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext.ComServiceStatus;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext.ReplyContext;
import com.cerner.fsi.oen.model.connection.conversation.BasePushBasedConversation;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadTypeConverter;
import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
import com.cerner.fsi.oen.model.protocol.decoder.NullProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.NullProtocolEncoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;

public class ComServiceListenerConversation extends BasePushBasedConversation<ComServiceListenerConnectionAdapter>
{
   private final ComServiceContext serviceContext;

   private final NullProtocolDecoder protocolDecoder;

   private final NullProtocolEncoder protocolEncoder;

   private static final Logger log = LoggerFactory.getLogger(ComServiceListenerConversation.class);

   public ComServiceListenerConversation(ComServiceContext serviceContext, ComServiceListenerConnection connection,
         OenLock connectionLock)
   {
      super(connection, connectionLock);

      this.serviceContext = serviceContext;
      this.protocolDecoder = new NullProtocolDecoder();
      this.protocolEncoder = new NullProtocolEncoder();
   }

   @Override
   protected void doOpen() throws Exception
   {
      serviceContext.setReceiveCallback(getReceiveWork());
   }

   @Override
   protected Map<String, Object> doInitHeaders()
   {
      ComServiceListenerIdentifier comServiceIdentifier = serviceContext.getServiceListener().getComServiceIdentifier();

      Map<String, Object> requestMessageHeaders = serviceContext.getRequestContext().getMessageHeaders();
      
      Map<String, Object> metaData = new HashMap<String, Object>(3 + requestMessageHeaders.size());
      metaData.put("oen.message.class", comServiceIdentifier.getServiceClass());
      metaData.put("oen.message.type", comServiceIdentifier.getServiceType());
      metaData.put("oen.message.subtype", comServiceIdentifier.getServiceSubType());
      
      metaData.putAll(requestMessageHeaders);

      return metaData;
   }

   @Override
   protected MessagePayload<?> doRead(Map<String, Object> headers) throws Exception
   {
      //TODO: Check headers for overriding character encoding.
      if (protocol.getCharset() == null)
      {
         return MessagePayloadBuilder.createBytesPayload(serviceContext.getRequestContext().getPayload());
      }
      else
      {
         return MessagePayloadBuilder.createBytesPayload(serviceContext.getRequestContext().getPayload(), protocol.getCharset());
      }
   }

   @Override
   protected void doWrite(WritableMessageContext messageContext) throws Exception
   {
      log.trace("entering doWrite");
      MessagePayload<?> messagePayload = messageContext.getMessagePayload();
      MessagePayloadTypeConverter<String,byte[]> messagePayloadTypeConverter = new StringToBytesTypeConverter(this.protocol.getCharset());
      byte[] content = messagePayload.getContent(byte[].class, messagePayloadTypeConverter);
      ReplyContext replyContext = new ReplyContext(content);
      replyContext.setPayloadEncoding(this.protocol.getCharset());

      serviceContext.setReplyContext(replyContext);

      if (messageContext instanceof AckMessageContext)
      {
         //A failure occurred.
         log.trace("A failure occurred.  Is nacked '{}'", ((AckMessageContext) messageContext).isNacked());
         if (((AckMessageContext) messageContext).isNacked())
         {
            replyContext.setStatus(ComServiceStatus.FAILURE);

            SubStatus subStatus = new SubStatus();

            //Only return the first 200 characters, just in case the payload is large. The goal is
            //to capture negative responses returned as the content.
            subStatus.setSubStatuseText(StringUtils.substring(messageContext.getMessagePayload().getContent(String.class), 0, 200));
            replyContext.addSubStatus(subStatus);
            transferHeaders(messageContext, replyContext);
         }
      }
   }

   protected void transferHeaders(WritableMessageContext messageContext, ReplyContext replyContext) throws Exception
   {
      log.trace("entering transferHeaders");
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      Map<String, Object> all = messageHeaders.getAll(ComServiceListenerMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_COMSERVICE_LISTENER_RESPONSE_SUBSTATUSES);
      Set<String> keySet = all.keySet();
      for (String key : keySet)
      {
         log.trace("Adding a reply header with key '{}' and value '{}'.", key, all.get(key));
         replyContext.addMessageHeader(key, all.get(key));
      }
   }

   ///CLOVER:OFF
   @Override
   protected void doFlush() throws Exception
   {
   }

   @Override
   protected void doClose() throws Exception
   {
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
   ///CLOVER:ON

}
