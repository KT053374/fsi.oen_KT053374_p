package com.cerner.fsi.oen.model.protocol.decoder;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

import com.cerner.fsi.oen.model.protocol.Protocol;


public class SocketChannelProtocolDecoder extends BaseProtocolDecoder<SocketChannel>
{
   private ByteBuffer readBuffer;

   public SocketChannelProtocolDecoder()
   {
   }

   public void init(Protocol protocol) throws UnsupportedEncodingException
   {
      super.init(protocol);
      readBuffer = ByteBuffer.allocate(readBufferSize);
   }

   protected ByteBuffer doRead(SocketChannel in) throws IOException
   {
      if (!readBuffer.hasRemaining())
      {
         readBuffer.clear();
      }
      
      if (readBuffer.position() == 0)
      {
         int len = in.read(readBuffer);
         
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

         readBuffer.flip();
      }

      return readBuffer;
   }
}
