package com.cerner.fsi.oen.model.protocol.encoder;

import java.io.ByteArrayOutputStream;

public class ByteStreamProtocolEncoder extends StreamProtocolEncoder<ByteArrayOutputStream>
{
   public ByteArrayOutputStream createOutputStream(byte[] payload)
   {
      return new ByteArrayOutputStream(payload.length + startBytesLength + endBytesLength);
   }
}
