package com.cerner.fsi.oen.model.message.payload;

import java.util.List;

import com.cerner.fsi.message.model.Message;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

public abstract class MessagePayloadBuilder
{
   public static <T extends Object> MessagePayload<T> copy(MessagePayload<T> messagePayload)
   {
      return new MessagePayloadImpl<T>(messagePayload);
   }

   public static <T> MessagePayload<T> copy(MessagePayload<T> messagePayload, T differentContent)
   {
      return new MessagePayloadImpl<T>(messagePayload, differentContent);
   }

   public static <T> MessagePayload<T> copyUnchecked(MessagePayload<T> messagePayload, Object differentContent)
   {
      return MessagePayloadBuilder.copyUnchecked(messagePayload, messagePayload.getContentType(), differentContent);
   }

   public static <T> MessagePayload<T> copy(MessagePayload<?> messagePayload, Class<T> differentContentType, T differentContent)
   {
      return new MessagePayloadImpl<T>(messagePayload, differentContentType, differentContent);
   }

   @SuppressWarnings("unchecked")
   public static <T> MessagePayload<T> copyUnchecked(MessagePayload<?> messagePayload, Class<T> differentContentType,
         Object differentContent)
   {
      verifyContentAssignableToType(differentContentType, differentContent);

      return copy(messagePayload, differentContentType, (T) differentContent);
   }

   public static <T> MessagePayload<T> create(T payload, List<MessagePayloadTypeConverter<?, ?>> typeConverters)
   {
      return create(payload, typeConverters != null ? typeConverters.toArray(new MessagePayloadTypeConverter<?, ?>[0]) : null);
   }

   @SuppressWarnings("unchecked")
   public static <T> MessagePayload<T> create(T payload, MessagePayloadTypeConverter<?, ?>... typeConverters)
   {
      if (payload == null)
      {
         return (MessagePayload<T>) createNullPayload(typeConverters);
      }

      if (payload instanceof byte[])
      {
         return (MessagePayload<T>) createBytesPayload((byte[]) payload, typeConverters);
      }
      else if (payload instanceof String)
      {
         return (MessagePayload<T>) createStringPayload((String) payload, typeConverters);
      }
      else if (payload instanceof Message)
      {
         return (MessagePayload<T>) createMessageObjectPayload((Message) payload, typeConverters);
      }
      else
      {
         return create((Class<T>) payload.getClass(), payload, typeConverters);
      }
   }

   public static MessagePayload<byte[]> createBytesPayload(byte[] payload, MessagePayloadTypeConverter<?, ?>... typeConverters)
   {
      return createBytesPayload(payload, null, typeConverters);
   }

   public static MessagePayload<byte[]> createBytesPayload(byte[] payload, String charset,
         MessagePayloadTypeConverter<?, ?>... typeConverters)
   {
      return create(byte[].class, payload, charset != null ? new BytesToStringTypeConverter(charset) : null, typeConverters);
   }

   public static MessagePayload<String> createStringPayload(String payload, MessagePayloadTypeConverter<?, ?>... typeConverters)
   {
      return create(String.class, payload, null, typeConverters);
   }

   public static MessagePayload<Message> createMessageObjectPayload(Message message,
         MessagePayloadTypeConverter<?, ?>... typeConverters)
   {
      return create(Message.class, message, new MessageObjectToStringTypeConverter(true), typeConverters);
   }

   public static <T> MessagePayload<T> create(Class<T> type, T payload, List<MessagePayloadTypeConverter<?, ?>> typeConverters)
   {
      return create(type, payload, typeConverters != null ? typeConverters.toArray(new MessagePayloadTypeConverter<?, ?>[0]) : null);
   }

   public static <T> MessagePayload<T> create(Class<T> type, T content, MessagePayloadTypeConverter<?, ?>... typeConverters)
   {
      return create(type, content, null, typeConverters);
   }

   @SuppressWarnings("unchecked")
   public static <T> MessagePayload<T> createUnchecked(Class<T> type, Object content,
         List<MessagePayloadTypeConverter<?, ?>> typeConverters)
   {
      verifyContentAssignableToType(type, content);

      return create(type, (T) content, null,
            typeConverters != null ? typeConverters.toArray(new MessagePayloadTypeConverter<?, ?>[0]) : null);
   }

   @SuppressWarnings("unchecked")
   public static <T> MessagePayload<T> createUnchecked(Class<T> type, Object content,
         MessagePayloadTypeConverter<?, ?>... typeConverters)
   {
      verifyContentAssignableToType(type, content);

      return create(type, (T) content, null, typeConverters);
   }

   private static <T> MessagePayload<T> create(Class<T> type, T content, MessagePayloadTypeConverter<?, ?> typeConverter,
         MessagePayloadTypeConverter<?, ?>... typeConverters)
   {
      MessagePayload<T> messagePayload = new MessagePayloadImpl<T>(type, content);
      if (typeConverter != null)
      {
         messagePayload.registerTypeConverter(typeConverter);
      }

      registerTypeConverters(messagePayload, typeConverters);

      return messagePayload;
   }

   public static void registerTypeConverters(MessagePayload<?> messagePayload, MessagePayloadTypeConverter<?, ?>[] typeConverters)
   {
      if (typeConverters != null)
      {
         for (MessagePayloadTypeConverter<?, ?> tc : typeConverters)
         {
            if (tc != null)
            {
               messagePayload.registerTypeConverter(tc);
            }
         }
      }
   }

   public static MessagePayload<Object> createNullPayload(MessagePayloadTypeConverter<?, ?>... typeConverters)
   {
      return create(Object.class, null, null, typeConverters);
   }

   public static void verifyContentAssignableToType(Class<?> type, Object content)
   {
      if (content != null && !type.isAssignableFrom(content.getClass()))
      {
         throw new IllegalStateException(OenModelI18n.get("oen.message.payload_builder.err.cannot_assign_content", type.getName(),
               content.getClass().getName()));
      }
   }
}
