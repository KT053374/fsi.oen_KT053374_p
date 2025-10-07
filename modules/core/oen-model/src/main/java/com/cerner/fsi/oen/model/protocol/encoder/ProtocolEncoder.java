
package com.cerner.fsi.oen.model.protocol.encoder;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

import com.cerner.fsi.oen.model.protocol.Protocol;

public interface ProtocolEncoder<O, P>
{
   void init(Protocol protocol) throws UnsupportedEncodingException;
   
   int encode(O out, P payload) throws IOException;
}
