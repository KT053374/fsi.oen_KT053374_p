package com.cerner.fsi.oen.model.message.payload;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.util.Arrays;

import org.junit.Assert;

import org.junit.Test;


public class MessagePayloadTest
{
   private static final String TEST_CHARSET_UTF8 = "UTF-8";

   private static final String TEST_CHARSET_UTF16 = "UTF-16";

   private static final String TEST_STRING = "This is a test.";

   private static final byte[] TEST_BYTES_UTF8;

   private static final byte[] TEST_BYTES_UTF16;
   static
   {
      try
      {
         TEST_BYTES_UTF8 = TEST_STRING.getBytes(TEST_CHARSET_UTF8);
         TEST_BYTES_UTF16 = TEST_STRING.getBytes(TEST_CHARSET_UTF16);
      }
      catch (UnsupportedEncodingException e)
      {
         throw new RuntimeException(e);
      }
   }

   @Test
   public void testGetByteContentAsString() throws UnsupportedTypeConversionException
   {
      final MessagePayload<?> messagePayload = new MessagePayloadImpl<byte[]>(byte[].class, TEST_BYTES_UTF8);

      messagePayload.registerTypeConverter(new BytesToStringTypeConverter(TEST_CHARSET_UTF8));

      final String content = messagePayload.getContent(String.class);

      Assert.assertEquals(TEST_STRING, content);
   }

   @Test
   public void testGetByteContentAsBytesWithSameCharset() throws UnsupportedTypeConversionException
   {
      final MessagePayload<?> messagePayload = new MessagePayloadImpl<byte[]>(byte[].class, TEST_BYTES_UTF8);

      messagePayload.registerTypeConverter(new BytesToStringTypeConverter(TEST_CHARSET_UTF8));

      final byte[] content = messagePayload.getContent(byte[].class, new StringToBytesTypeConverter(TEST_CHARSET_UTF8));

      Assert.assertTrue(Arrays.equals(TEST_BYTES_UTF8, content));
   }

   @Test
   public void testGetByteContentAsBytesWithDifferentCharset() throws UnsupportedTypeConversionException
   {
      final MessagePayload<?> messagePayload = new MessagePayloadImpl<byte[]>(byte[].class, TEST_BYTES_UTF8);

      messagePayload.registerTypeConverter(new BytesToStringTypeConverter(TEST_CHARSET_UTF8));

      final byte[] content = messagePayload.getContent(byte[].class, new StringToBytesTypeConverter(TEST_CHARSET_UTF16));

      Assert.assertTrue(Arrays.equals(TEST_BYTES_UTF16, content));
   }

   @Test
   public void testGetByteContentAsByteBufferWithSameCharset() throws UnsupportedTypeConversionException
   {
      final MessagePayload<?> messagePayload = new MessagePayloadImpl<byte[]>(byte[].class, TEST_BYTES_UTF8);

      messagePayload.registerTypeConverter(new BytesToStringTypeConverter(TEST_CHARSET_UTF8));
      messagePayload.registerTypeConverter(new BytesToByteBufferTypeConverter());

      final ByteBuffer content = messagePayload.getContent(ByteBuffer.class, new StringToBytesTypeConverter(TEST_CHARSET_UTF8));

      Assert.assertTrue(Arrays.equals(TEST_BYTES_UTF8, content.array()));
   }

   @Test
   public void testGetByteContentAsByteBufferWithDifferentCharset() throws UnsupportedTypeConversionException
   {
      final MessagePayload<?> messagePayload = new MessagePayloadImpl<byte[]>(byte[].class, TEST_BYTES_UTF8);

      messagePayload.registerTypeConverter(new BytesToStringTypeConverter(TEST_CHARSET_UTF8));
      messagePayload.registerTypeConverter(new BytesToByteBufferTypeConverter());

      final ByteBuffer content = messagePayload.getContent(ByteBuffer.class, new StringToBytesTypeConverter(TEST_CHARSET_UTF16));

      Assert.assertTrue(Arrays.equals(TEST_BYTES_UTF16, content.array()));
   }
}
