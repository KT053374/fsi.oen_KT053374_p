package com.cerner.fsi.oen.model.message.payload;

import java.nio.ByteBuffer;

public class BytesToByteBufferTypeConverter extends MessagePayloadTypeConverter<byte[], ByteBuffer>
{
   public BytesToByteBufferTypeConverter()
   {
      super(byte[].class, ByteBuffer.class);
   }

   public ByteBuffer convert(Object content) throws UnsupportedTypeConversionException
   {
      return ByteBuffer.wrap((byte[]) content);
   }
}
