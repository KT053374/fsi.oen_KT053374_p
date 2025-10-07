
package com.cerner.fsi.oen.model.protocol.decoder;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

import com.cerner.fsi.oen.model.protocol.Protocol;


public interface ProtocolDecoder<I>
{
   int DEFAULT_READ_BUFFER_SIZE = 1024;

   int DEFAULT_DECODE_BUFFER_SIZE = 1024;
   
   void init(Protocol protocol) throws UnsupportedEncodingException;
   
   boolean isEof();
   
   Object decode(I in) throws IOException;
   
   int getLastReadLength();
   
   long getTotalReadLength();
}
