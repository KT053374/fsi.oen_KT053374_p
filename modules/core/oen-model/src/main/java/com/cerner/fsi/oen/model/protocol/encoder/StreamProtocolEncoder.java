package com.cerner.fsi.oen.model.protocol.encoder;

import java.io.IOException;
import java.io.OutputStream;

public class StreamProtocolEncoder<O extends OutputStream> extends BaseProtocolEncoder<O, byte[]>
{
   protected int writeStartBytes(O out) throws IOException
   {
      out.write(startBytes);
      return startBytesLength;
   }

   protected int write(O out, byte[] payload) throws IOException
   {
      out.write(payload);
      return payload.length;
   }

   protected int writeEndBytes(O out) throws IOException
   {
      out.write(endBytes);
      return endBytesLength;
   }

   protected int getLength(byte[] payload)
   {
      return payload.length;
   }
}
