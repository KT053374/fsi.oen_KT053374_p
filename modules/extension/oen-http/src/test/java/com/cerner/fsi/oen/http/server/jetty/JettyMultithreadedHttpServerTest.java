package com.cerner.fsi.oen.http.server.jetty;

import com.cerner.fsi.oen.http.server.HttpServerFactory;
import com.cerner.fsi.oen.http.server.MultithreadedHttpServerTest;

public class JettyMultithreadedHttpServerTest extends MultithreadedHttpServerTest
{
   @Override
   protected HttpServerFactory getHttpServerFactory()
   {
      return new JettyHttpServerFactory();
   }

}
