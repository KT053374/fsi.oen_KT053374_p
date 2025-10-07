package com.cerner.fsi.oen.model.protocol.decoder;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;

import com.cerner.fsi.oen.model.protocol.Protocol;


public class StreamProtocolDecoder<I extends InputStream> extends BaseProtocolDecoder<I>
{
   private byte[] readBuffer;

   private ByteBuffer tempBuffer;
   
   public StreamProtocolDecoder()
   {
   }

   public void init(Protocol protocol) throws UnsupportedEncodingException
   {
      super.init(protocol);

      readBuffer = new byte[readBufferSize];
   }

   protected ByteBuffer doRead(I in) throws IOException
   {
      if (tempBuffer == null || !tempBuffer.hasRemaining())
      {
         int len = in.read(readBuffer, 0, readBufferSize);
         
         setLastReadLength(len);

         if (len == -1)
         {
            setEof(true);
            return null;
         }

         if (len == 0)
         {
            return null;
         }
         
         tempBuffer = ByteBuffer.wrap(readBuffer, 0, len);
      }
      
      return tempBuffer;
   }
}
