package com.cerner.fsi.oen.plugin.connection.http.server;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;

import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServletInputStream;
import com.cerner.fsi.oen.model.protocol.decoder.StreamProtocolDecoder;
import com.cerner.fsi.oen.plugin.connection.http.HttpProtocol;

public class HttpProtocolDecoder extends StreamProtocolDecoder<HttpServletInputStream>
{
   public HttpProtocolDecoder()
   {
   }

   public void init(HttpProtocol protocol) throws UnsupportedEncodingException
   {
      super.init(protocol);
   }

   protected ByteBuffer doRead(HttpServletInputStream in) throws IOException
   {
      return super.doRead(in);
   }

   protected boolean isEndPayload(HttpServletInputStream in)
   {
      return in.isEndPayload();
   }
}
