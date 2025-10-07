package com.cerner.fsi.oen.http.client.apache;

import java.util.concurrent.TimeUnit;

import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.PoolingClientConnectionManager;
import org.apache.http.params.CoreConnectionPNames;
import org.apache.http.params.HttpParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.http.client.HttpClient;
import com.cerner.fsi.oen.http.client.HttpClientConfig;
import com.cerner.fsi.oen.http.client.HttpClientInitException;
import com.cerner.fsi.oen.http.client.HttpClientRequest;

public class ApacheHttpClient implements HttpClient
{
   private static final Logger log = LoggerFactory.getLogger(HttpClient.class);

   private static final long EXPIRED_CONNECTION_MONITOR_TIME = 5000;

   private final HttpClientConfig config = new HttpClientConfig();

   private SchemeRegistry schemeRegistry;

   private PoolingClientConnectionManager connectionManager;

   private HttpParams defaultHttpParams;

   private DefaultHttpClient clientImpl;

   private boolean init;

   private volatile boolean disposed;

   private ExpiredConnectionMonitorThread expiredConnectionMonitorThread;

   public ApacheHttpClient()
   {
   }

   public void init() throws HttpClientInitException
   {
      if (isInit())
      {
         return;
      }
      if (isDisposed())
      {
         throw new IllegalStateException("disposed");
      }

      if (log.isTraceEnabled())
      {
         log.trace("[config = " + config + "], [defaultHttpParams = " + defaultHttpParams + "]");
      }

      schemeRegistry = ApacheHttpClientUtils.createSchemeRegistry(config);

      connectionManager = new PoolingClientConnectionManager(schemeRegistry, config.getConnectionTimeToLive(),
            TimeUnit.MILLISECONDS);

      connectionManager.setMaxTotal(config.getMaxConnections());
      connectionManager.setDefaultMaxPerRoute(config.getMaxConnections());

      defaultHttpParams = ApacheHttpClientUtils.createHttpParams(config);

      // Disable stale connection check, as recommended by Apache Http Client documentation for performance-critical applications.
      defaultHttpParams.setParameter(CoreConnectionPNames.STALE_CONNECTION_CHECK, false);

      clientImpl = new DefaultHttpClient(connectionManager, defaultHttpParams);

      expiredConnectionMonitorThread = new ExpiredConnectionMonitorThread();
      expiredConnectionMonitorThread.start();

      init = true;
   }

   public boolean isInit()
   {
      return init;
   }

   public HttpClientRequest createRequest()
   {
      if (!isInit())
      {
         throw new IllegalStateException("not init");
      }
      if (isDisposed())
      {
         throw new IllegalStateException("disposed");
      }

      return new ApacheHttpClientRequest(config, clientImpl);
   }

   public HttpClientConfig getConfig()
   {
      return config;
   }

   public void dispose()
   {
      if (isDisposed())
      {
         return;
      }

      ClientConnectionManager connectionManager = this.connectionManager;
      if (connectionManager != null)
      {
         connectionManager.shutdown();
         this.connectionManager = null;
      }

      ExpiredConnectionMonitorThread expiredConnectionMonitorThread = this.expiredConnectionMonitorThread;
      this.expiredConnectionMonitorThread = null;

      clientImpl = null;
      schemeRegistry = null;

      disposed = true;

      if (expiredConnectionMonitorThread != null)
      {
         synchronized (expiredConnectionMonitorThread)
         {
            expiredConnectionMonitorThread.notifyAll();
         }
      }
   }

   public boolean isDisposed()
   {
      return disposed;
   }

   private class ExpiredConnectionMonitorThread extends Thread
   {
      public void run()
      {
         try
         {
            while (!disposed)
            {
               synchronized (this)
               {
                  connectionManager.closeExpiredConnections();
                  wait(EXPIRED_CONNECTION_MONITOR_TIME);
               }
            }
         }
         catch (InterruptedException e)
         {
         }
      }
   }

}
