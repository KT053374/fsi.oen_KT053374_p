package com.cerner.fsi.oen.model.message.payload;

import java.io.UnsupportedEncodingException;

import com.cerner.fsi.oen.model.protocol.Protocol;

public class BytesToStringTypeConverter extends MessagePayloadTypeConverter<byte[], String>
{
   private final String charset;
   
   public BytesToStringTypeConverter()
   {
      this(Protocol.DEFAULT_CHARSET);
   }

   public BytesToStringTypeConverter(String charset)
   {
      super(byte[].class, String.class);
      this.charset = charset;
   }

   public String convert(Object content) throws UnsupportedTypeConversionException
   {
      try
      {
         return new String((byte[]) content, charset);
      }
      catch (UnsupportedEncodingException e)
      {
         throw new UnsupportedTypeConversionException(e);
      }
   }

   public String getCharset()
   {
      return charset;
   }
}
