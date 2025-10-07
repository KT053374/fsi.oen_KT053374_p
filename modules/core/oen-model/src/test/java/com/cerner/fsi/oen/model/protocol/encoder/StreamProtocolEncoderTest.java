package com.cerner.fsi.oen.model.protocol.encoder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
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
public class StreamProtocolEncoderTest extends TestCase
{
   private StreamProtocolEncoder<OutputStream> protocolEncoder;

   private Protocol protocol;

   public StreamProtocolEncoderTest(Protocol protocol)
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
      protocolEncoder = new StreamProtocolEncoder<OutputStream>();
      protocolEncoder.init(protocol);
   }

   @Test
   public void testEncode() throws IOException
   {
      final int payloadSize = 100;

      byte[] payload = new PayloadGenerator(protocol).generatePayload(payloadSize, 1, !protocol.isWrapDelimiters());
      ByteArrayOutputStream baos = new ByteArrayOutputStream(payload.length);

      protocolEncoder.encode(baos, payload);
      byte[] encodedPayload = baos.toByteArray();

      assertEquals(ProtocolTestHelper.calculateExpectedEncodedPayloadLength(payloadSize, protocol), encodedPayload.length);
   }
}
