package com.cerner.fsi.oen.model.protocol.encoder;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

import com.cerner.fsi.oen.model.protocol.Protocol;

public class SocketChannelProtocolEncoder extends BaseProtocolEncoder<SocketChannel, ByteBuffer>
{
   private ByteBuffer startBytesByteBuffer;

   private ByteBuffer endBytesByteBuffer;

   public void init(Protocol protocol) throws UnsupportedEncodingException
   {
      super.init(protocol);

      startBytesByteBuffer = startBytes != null ? ByteBuffer.wrap(startBytes) : null;
      endBytesByteBuffer = startBytes != null ? ByteBuffer.wrap(endBytes) : null;
   }

   protected int writeStartBytes(SocketChannel out) throws IOException
   {
      final int len = out.write(startBytesByteBuffer);

      if (startBytesByteBuffer.remaining() == 0)
      {
         startBytesByteBuffer.rewind();
      }

      return len;
   }

   protected int write(SocketChannel out, ByteBuffer payload) throws IOException
   {
      return out.write(payload);
   }

   protected int writeEndBytes(SocketChannel out) throws IOException
   {
      final int len = out.write(endBytesByteBuffer);

      if (endBytesByteBuffer.remaining() == 0)
      {
         endBytesByteBuffer.rewind();
      }

      return len;
   }

   protected int getLength(ByteBuffer payload)
   {
      return payload.limit();
   }
}
