package com.cerner.fsi.oen.http.server.jetty;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.util.thread.QueuedThreadPool;
import org.eclipse.jetty.util.thread.ThreadPool;

import com.cerner.fsi.oen.http.server.HttpServer;
import com.cerner.fsi.oen.http.server.HttpServerFactory;

public class JettyHttpServerFactory implements HttpServerFactory
{
   private int minThreads = 10;
   private int maxThreads = 40;
   
   public JettyHttpServerFactory()
   {
   }

   public synchronized HttpServer createHttpServer()
   {
      ThreadPool threadPool = new QueuedThreadPool(maxThreads, minThreads);
      return new JettyHttpServer(new Server(threadPool));
   }
}
