package com.cerner.fsi.oen.model.protocol;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Collection;
import java.util.LinkedList;

public class ProtocolTestHelper
{
   private static final Collection<Object[]> protocolTestParameters;

   static
   {
      protocolTestParameters = new LinkedList<Object[]>();

      // the null protocol
      protocolTestParameters.add(new Object[] { new NullProtocol() });

      // the eof protocol
      protocolTestParameters.add(new Object[] { new EofProtocol() });

      // vanilla mllp protocol
      protocolTestParameters.add(new Object[] { new MllpProtocol() });

      // mllp protocol with stripping/wrapping of delimiters
      protocolTestParameters.add(new Object[] { new MllpProtocol(false, false) });
   }

   public static Collection<Object[]> getProtocolTestParameters()
   {
      return protocolTestParameters;
   }

   public static int calculateExpectedDecodedPayloadLength(int payloadSize, int numPayloads, Protocol protocol)
         throws UnsupportedEncodingException
   {
      final int startBytesLength = protocol.getStartByteSequence() != null ? protocol.getStartByteSequence().length : 0;
      final int endBytesLength = protocol.getEndByteSequence() != null ? protocol.getEndByteSequence().length : 0;
      final boolean isStripDelimiters = protocol.isStripDelimiters();

      return payloadSize * (protocol.isPayloadWellDefined() ? 1 : numPayloads)
            + (isStripDelimiters ? 0 : startBytesLength + endBytesLength);
   }

   public static int calculateExpectedNumberOfDecodedPayloads(int payloadSize, int numPayloads, Protocol protocol)
         throws UnsupportedEncodingException
   {
      return protocol.isPayloadWellDefined() ? numPayloads : 1;
   }

   public static int calculateExpectedEncodedPayloadLength(int payloadSize, Protocol protocol) throws UnsupportedEncodingException
   {
      final int startBytesLength = protocol.getStartByteSequence() != null ? protocol.getStartByteSequence().length : 0;
      final int endBytesLength = protocol.getEndByteSequence() != null ? protocol.getEndByteSequence().length : 0;

      return payloadSize + startBytesLength + endBytesLength;
   }
   
   public static byte[] calculateExpectedDecodedPayload(byte[] payload, Protocol protocol, int numPayloads) throws IOException
   { 
	   int count = 1;
	   
	   if (!protocol.isPayloadWellDefined())
	   {
		   count = numPayloads;
	   }
	   
	   ByteArrayOutputStream newPayloadStream = new ByteArrayOutputStream();
	   for (int i = 0; i < count; i++ )
	   {
		   
	       if (!protocol.isStripDelimiters())
	       {
		       if (protocol.getStartByteSequence() != null && protocol.getStartByteSequence().length >  0)
		       {
			       newPayloadStream.write(protocol.getStartByteSequence());			   
		       }
	       }
	   
	       newPayloadStream.write(payload);
		   
	       if (!protocol.isStripDelimiters())
	       {
		       if (protocol.getEndByteSequence() != null && protocol.getEndByteSequence().length > 0)
		       {
			       newPayloadStream.write(protocol.getEndByteSequence());
		       }
	       }
	   }
	   
	   return newPayloadStream.toByteArray();
   }
}
