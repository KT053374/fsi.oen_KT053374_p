package com.cerner.fsi.oen.model.protocol.decoder;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collection;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import com.cerner.fsi.oen.model.protocol.PayloadGenerator;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.protocol.ProtocolTestHelper;

@RunWith(Parameterized.class)
public class StreamProtocolDecoderTest extends TestCase
{
   private StreamProtocolDecoder<InputStream> protocolDecoder;

   private Protocol protocol;

   public StreamProtocolDecoderTest(Protocol protocol)
   {
      this.protocol = protocol;
   }

   @Parameters
   public static Collection<Object[]> getTestParameters()
   {
      return ProtocolTestHelper.getProtocolTestParameters();
   }

   @Before
   public void setUp() throws Exception
   {
      protocolDecoder = new StreamProtocolDecoder<InputStream>();
      protocolDecoder.init(protocol);
   }

   @Test
   public void testDecode() throws IOException
   {
      final int payloadSize = 100;
      PayloadGenerator payloadGenerator = new PayloadGenerator(protocol);

      InputStream input = new ByteArrayInputStream(payloadGenerator.generatePayload(payloadSize, 1, true));
      
      byte[] payload;
      do
      {
         payload = protocolDecoder.decode(input);         
      }
      while (payload == null);

      
      assertTrue(Arrays.equals(ProtocolTestHelper.calculateExpectedDecodedPayload(payloadGenerator.getGeneratedPayload(), protocol, 1), payload));
      assertEquals(ProtocolTestHelper.calculateExpectedDecodedPayloadLength(payloadSize, 1, protocol), payload.length);
      
      payload = protocolDecoder.decode(input);
      assertNull(payload);
   }

   @Test
   public void testDecodeMultiple() throws IOException
   {
      final int payloadSize = 100;
      final int numPayloads = 3;

      PayloadGenerator payloadGenerator = new PayloadGenerator(protocol);
      InputStream input = new ByteArrayInputStream(payloadGenerator.generatePayload(payloadSize, numPayloads, true));
      byte[] expectedPayload = ProtocolTestHelper.calculateExpectedDecodedPayload(payloadGenerator.getGeneratedPayload(), protocol,numPayloads);

      byte[] payload;

      for (int i = 0; i < ProtocolTestHelper.calculateExpectedNumberOfDecodedPayloads(payloadSize, numPayloads, protocol); ++i)
      {
         do
         {
            payload = protocolDecoder.decode(input);
         }
         while (payload == null);
         
         assertTrue(Arrays.equals(expectedPayload, payload));
         assertEquals(ProtocolTestHelper.calculateExpectedDecodedPayloadLength(payloadSize, numPayloads, protocol), payload.length);
      }

      payload = protocolDecoder.decode(input);
      assertNull(payload);
   }

   @Test
   public void testDecodeEmpty() throws IOException
   {
      final int payloadSize = 0;

      InputStream input = new ByteArrayInputStream(new PayloadGenerator(protocol).generatePayload(payloadSize, 1, true));

      byte[] payload = protocolDecoder.decode(input);

      // A protocol with well-defined payloads will return an empty payload or one with delimiters only
      if (protocol.isPayloadWellDefined())
      {
         assertNotNull(payload);
         assertEquals(ProtocolTestHelper.calculateExpectedDecodedPayloadLength(payloadSize, 1, protocol), payload.length);
      }
      else
      {
         assertNull(payload);
      }
   }
}
