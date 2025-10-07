package com.cerner.fsi.oen.model.protocol;

import java.io.ByteArrayOutputStream;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.Random;

public class PayloadGenerator
{
   private final byte[] startBytes;

   private final byte[] endBytes;

   private byte[] validGarbage = new byte[0];

   public PayloadGenerator(Protocol protocol) throws UnsupportedEncodingException
   {
      this(protocol.getStartByteSequence(), protocol.getEndByteSequence());
   }

   public PayloadGenerator(byte[] startBytes, byte[] endBytes)
   {
      this.startBytes = startBytes != null ? startBytes : new byte[0];
      this.endBytes = endBytes != null ? endBytes : new byte[0];
   }

   public byte[] generatePayload(int payloadSize, int numPayloads, boolean wrapBytes)
   {
      if (numPayloads < 1)
      {
         throw new IllegalArgumentException("numPayloads < 1");
      }

      if (payloadSize > validGarbage.length)
      {
         final byte[] prevValidGarbage = validGarbage;
         validGarbage = new byte[payloadSize];
         System.arraycopy(prevValidGarbage, 0, validGarbage, 0, prevValidGarbage.length);

         fillWithValidGarbage(validGarbage, prevValidGarbage.length, validGarbage.length - 1);
      }

      ByteArrayOutputStream baos = new ByteArrayOutputStream((startBytes.length + payloadSize + endBytes.length) * numPayloads);

      for (int i = 0; i < numPayloads; ++i)
      {
         // Do not write the start bytes if the encoder is going to wrap them
         if (wrapBytes)
            baos.write(startBytes, 0, startBytes.length);

         baos.write(validGarbage, 0, payloadSize);

         // Do not write the end bytes if the encoder is going to wrap them
         if (wrapBytes)
            baos.write(endBytes, 0, endBytes.length);
      }

      return baos.toByteArray();
   }

   private void fillWithValidGarbage(byte[] bytes, int startPos, int endPos)
   {
      final Random rand = new Random();

      final byte[] randBytes = new byte[endPos - startPos];
      rand.nextBytes(randBytes);
      scrubRandBytes(randBytes);

      // Forces part of end bytes sequence into array if the end byte sequence is greater than 1
      if (randBytes.length > 10 && endBytes.length > 1)
      {
    	int insertPos = randBytes.length / 2;  
    	
    	// if the start of end bytes is already there, don't bother modifying it.
    	if (randBytes[insertPos-1] != endBytes[0])
    	{
    		randBytes[insertPos] = endBytes[0];
    		
    		// ensure that the next byte does not match the end byte sequence.
    		if (randBytes[insertPos+1] == endBytes[1])
    		{
    			randBytes[insertPos+1] = (byte) (randBytes[insertPos+1] + 1);
    		}
    	}
      }
      
      System.arraycopy(randBytes, 0, bytes, startPos, randBytes.length);
   }

   private void scrubRandBytes(byte[] randBytes)
   {
      final Random rand = new Random();

      for (int i = 0; i < randBytes.length; ++i)
      {
         byte b = randBytes[i];

         // Replace any end byte sequences that are found (rare unless the sequence is short)
         if (endBytes.length > 0 && b == endBytes[0] && randBytes.length >= i + endBytes.length)
         {
            boolean endByteSequenceFound = true;
            while (endByteSequenceFound)
            {
               // Potential end byte sequence found but must check for the entire sequence
               for (int j = 1; j < endBytes.length; ++j)
               {
                  if (randBytes[i + j] != endBytes[j])
                  {
                     endByteSequenceFound = false;
                     break;
                  }
               }

               if (endByteSequenceFound)
               {
                  // get alternate bytes for the length of the sequence and replace
                  final byte[] altBytes = new byte[endBytes.length];
                  rand.nextBytes(altBytes);
                  System.arraycopy(altBytes, 0, randBytes, i, endBytes.length);
               }
            }
         }
      }
   }
   
   public byte[] getGeneratedPayload()
   {
	   final byte[] payload = new byte[validGarbage.length];
	   System.arraycopy(validGarbage, 0, payload, 0, payload.length);
	   return payload;
   }
}
