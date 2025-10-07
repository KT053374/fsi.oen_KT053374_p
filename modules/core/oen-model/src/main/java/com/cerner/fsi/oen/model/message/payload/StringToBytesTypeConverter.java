package com.cerner.fsi.oen.model.message.payload;

import java.io.UnsupportedEncodingException;

public class StringToBytesTypeConverter extends MessagePayloadTypeConverter<String, byte[]>
{
   private final String charset;

   public StringToBytesTypeConverter(String charset)
   {
      super(String.class, byte[].class);
      this.charset = charset;
   }

   public byte[] convert(Object content) throws UnsupportedTypeConversionException
   {
      try
      {
         return ((String) content).getBytes(charset);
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
