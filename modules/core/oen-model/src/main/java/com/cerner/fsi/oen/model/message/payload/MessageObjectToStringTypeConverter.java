package com.cerner.fsi.oen.model.message.payload;

import com.cerner.fsi.message.model.Message;

public class MessageObjectToStringTypeConverter extends MessagePayloadTypeConverter<Message, String>
{
   private final boolean raw;

   public MessageObjectToStringTypeConverter(boolean raw)
   {
      super(Message.class, String.class);
      this.raw = raw;
   }

   public String convert(Object content) throws UnsupportedTypeConversionException
   {
      return raw ? ((Message) content).toRawMessage() : ((Message) content).toXML();
   }

   public boolean isRaw()
   {
      return raw;
   }
}
