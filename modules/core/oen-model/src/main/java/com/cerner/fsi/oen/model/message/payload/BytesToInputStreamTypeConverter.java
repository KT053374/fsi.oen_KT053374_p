package com.cerner.fsi.oen.model.message.payload;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

public class BytesToInputStreamTypeConverter extends MessagePayloadTypeConverter<byte[], InputStream>
{
   public BytesToInputStreamTypeConverter()
   {
      super(byte[].class, InputStream.class);
   }

   public InputStream convert(Object content) throws UnsupportedTypeConversionException
   {
      return new ByteArrayInputStream((byte[]) content);
   }
}
