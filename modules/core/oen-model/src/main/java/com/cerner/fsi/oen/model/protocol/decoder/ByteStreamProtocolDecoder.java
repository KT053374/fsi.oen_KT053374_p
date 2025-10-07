package com.cerner.fsi.oen.model.protocol.decoder;

import java.io.ByteArrayInputStream;

public class ByteStreamProtocolDecoder extends StreamProtocolDecoder<ByteArrayInputStream>
{
   public ByteArrayInputStream createInputStream(byte[] payload)
   {
      return new ByteArrayInputStream(payload);
   }
}
