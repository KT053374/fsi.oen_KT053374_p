package com.cerner.fsi.oen.plugin.connection.http.client;

import java.io.InputStream;
import java.io.UnsupportedEncodingException;

import com.cerner.fsi.oen.model.protocol.decoder.StreamProtocolDecoder;
import com.cerner.fsi.oen.plugin.connection.http.HttpProtocol;

public class HttpProtocolDecoder extends StreamProtocolDecoder<InputStream>
{
   public HttpProtocolDecoder()
   {
   }

   public void init(HttpProtocol protocol) throws UnsupportedEncodingException
   {
      super.init(protocol);
   }

   protected boolean isSuppressEof()
   {
      return true;
   }
}
