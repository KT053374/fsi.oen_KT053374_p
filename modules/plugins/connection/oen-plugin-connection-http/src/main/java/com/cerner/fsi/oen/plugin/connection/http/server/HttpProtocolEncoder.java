package com.cerner.fsi.oen.plugin.connection.http.server;

import java.io.UnsupportedEncodingException;

import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServletOutputStream;
import com.cerner.fsi.oen.model.protocol.encoder.StreamProtocolEncoder;
import com.cerner.fsi.oen.plugin.connection.http.HttpProtocol;

public class HttpProtocolEncoder extends StreamProtocolEncoder<HttpServletOutputStream>
{
   public HttpProtocolEncoder()
   {
   }
   
   public void init(HttpProtocol protocol) throws UnsupportedEncodingException
   {
      super.init(protocol);
   }
}
