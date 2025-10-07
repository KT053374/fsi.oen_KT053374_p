package com.cerner.fsi.oen.model.message.payload;

import java.util.Collection;

public interface MessagePayload<C>
{
   <T> boolean isContentAvailable(Class<T> type, MessagePayloadTypeConverter<?, ?>... typeConverters);

   Class<C> getContentType();

   C getContent();

   <T> T getContent(Class<T> type, MessagePayloadTypeConverter<?, ?>... typeConverters) throws UnsupportedTypeConversionException;

   void registerTypeConverter(MessagePayloadTypeConverter<?, ?> typeConverter);

   Collection<MessagePayloadTypeConverter<?, ?>> getTypeConverters(Class<?> fromType, Class<?> toType);
}
