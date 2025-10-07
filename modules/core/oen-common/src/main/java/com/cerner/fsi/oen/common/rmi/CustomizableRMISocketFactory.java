package com.cerner.fsi.oen.common.rmi;

import java.io.IOException;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.server.RMIClientSocketFactory;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.RMISocketFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;

/**
 * RMISocketFactory that allows customization of the ServerSocket's SO_TIMEOUT (default 0) and
 * REUSE_ADDRESS (default true) TCP properties, as well as customization of retrying server socket
 * creation.
 * 
 * @author [System Integration]
 */
public class CustomizableRMISocketFactory extends RMISocketFactory
{
   private static final Logger log = LoggerFactory.getLogger(CustomizableRMISocketFactory.class);

   private static final String I18N_PREFIX = "oen.common.rmi.CustomizableRMISocketFactory.";

   public static final int DEFAULT_SO_TIMEOUT = 0;

   public static final boolean DEFAULT_REUSE_ADDRESS = true;

   public static final int DEFAULT_BIND_MAX_ATTEMPTS = 6;

   public static final int DEFAULT_BASE_TIMEOUT = 1000;

   public static final int DEFAULT_TIMEOUT_MULTIPLIER = 3;

   private volatile boolean init = false;

   protected volatile int soTimeout = DEFAULT_SO_TIMEOUT;
   protected volatile boolean reuseAddress = DEFAULT_REUSE_ADDRESS;

   protected volatile int bindMaxAttempts = DEFAULT_BIND_MAX_ATTEMPTS;
   protected volatile int baseTimeout = DEFAULT_BASE_TIMEOUT;
   protected volatile int timeoutMultiplier = DEFAULT_TIMEOUT_MULTIPLIER;

   protected final List<RMISocketFactoryListener> listeners = new CopyOnWriteArrayList<RMISocketFactoryListener>();

   private volatile RMIServerSocketFactory serverSocketFactory;

   private volatile RMIClientSocketFactory clientSocketFactory;

   private static volatile RMISocketFactory socketFactory;

   /**
    * Sets the RMISocketFactory to this instance
    */
   public synchronized void init()
   {
      if (isInit())
      {
         if (log.isTraceEnabled())
         {
            log.trace("Already initialized.");
         }

         return;
      }

      try
      {
         if (RMISocketFactory.getSocketFactory() != this)
         {
            RMISocketFactory.setSocketFactory(this);
         }

         init = true;
      }
      catch (IOException e)
      {
         throw new RuntimeException(e);
      }
   }

   /**
    * Creates a server socket given a port and retries if cannot bind.
    * 
    * @param port
    *           The port on which to create the server socket
    * @return A new server socket with the reuseAddress and soTimeout members set to the requested
    *         values
    * @throws IOException
    *            if socket creation failed
    */
   @Override
   public ServerSocket createServerSocket(int port) throws IOException
   {
      ServerSocket serverSocket = createServerSocket(port, true);

      notifyListeners(port, serverSocket);

      return serverSocket;
   }

   /**
    * Creates a server socket given a port. Inner call for implementations to use.
    * 
    * @param port
    *           The port on which to create the server socket
    * @param retryBind
    *           Whether retrying the bind should be attempted. If false,
    *           <strong>maxBindAttempts</strong> is ignored and considered to be valued 1.
    * @return A new server socket with the reuseAddress and soTimeout members set to the requested
    *         values
    * @throws IOException
    *            if socket creation failed
    */
   protected ServerSocket createServerSocket(int port, boolean retryBind) throws IOException
   {
      final int bindMaxAttempts = this.bindMaxAttempts >= 1 && retryBind ? this.bindMaxAttempts : 1;
      final int baseTimeout = this.baseTimeout > 0 ? this.baseTimeout : 0;
      final int timeoutMultiplier = this.timeoutMultiplier > 0 ? this.timeoutMultiplier : 1;

      ServerSocket serverSocket = null;

      if (log.isTraceEnabled())
      {
         log.trace("[bindMaxAttempts = " + bindMaxAttempts + "], [baseTimeout = " + baseTimeout + "], [timeoutMultiplier = "
               + timeoutMultiplier + "], [reuseAddress = " + reuseAddress + "], [soTimeout = " + soTimeout + "]");
      }

      int bindAttempt = 0;

      while (serverSocket == null && (bindAttempt++ < bindMaxAttempts))
      {
         try
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenCommonI18n.get(i18nKey("bindAttempt"), bindAttempt, bindMaxAttempts, port));
            }

            serverSocket = createAndSetSocket(port);

            if (log.isInfoEnabled())
            {
               log.info(OenCommonI18n.get(i18nKey("bindSuccess"), bindAttempt, bindMaxAttempts, port));
            }
         }
         // Potentially retry on BindException.
         catch (BindException socketFailure)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenCommonI18n.get(i18nKey("bindFailed"), bindAttempt, bindMaxAttempts, port), socketFailure);
            }

            if (!retryBind)
            {
               throw socketFailure;
            }

            localSleep(bindAttempt - 1);
         }
      }

      if (serverSocket == null)
      {
         throw new BindException(OenCommonI18n.get(i18nKey("bindFailed"), (bindAttempt - 1), bindMaxAttempts, port));
      }

      return serverSocket;
   }

   protected ServerSocket createAndSetSocket(int port) throws IOException
   {
      ServerSocket socket = getServerSocketFactory().createServerSocket(port);
      socket.setReuseAddress(reuseAddress);
      socket.setSoTimeout(soTimeout);
      return socket;
   }

   protected void localSleep(int timeoutMultiple)
   {
      final long timeout = (long) (baseTimeout * Math.pow(timeoutMultiplier, timeoutMultiple));

      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get(i18nKey("sleep"), timeout));
      }

      try
      {
         Thread.sleep(timeout);
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         throw new RuntimeException(e);
      }
   }

   protected void notifyListeners(int port, ServerSocket serverSocket)
   {
      final List<RMISocketFactoryListener> listeners = new ArrayList<RMISocketFactoryListener>(this.listeners);

      if (log.isTraceEnabled())
      {
         log.trace("Notifying listeners: " + listeners);
      }

      // Notify all registered listeners the server socket was bound.
      for (RMISocketFactoryListener listener : listeners)
      {
         listener.notifyServerSocketBindSuccess(this, port, serverSocket);
      }
   }

   public int getSoTimeout()
   {
      return soTimeout;
   }

   public void setSoTimeout(int soTimeout)
   {
      this.soTimeout = soTimeout;
   }

   public boolean isReuseAddress()
   {
      return reuseAddress;
   }

   public void setReuseAddress(boolean reuseAddress)
   {
      this.reuseAddress = reuseAddress;
   }

   public int getBindMaxAttempts()
   {
      return bindMaxAttempts;
   }

   public void setBindMaxAttempts(int bindMaxAttempts)
   {
      this.bindMaxAttempts = bindMaxAttempts;
   }

   public int getBaseTimeout()
   {
      return baseTimeout;
   }

   public void setBaseTimeout(int baseTimeout)
   {
      this.baseTimeout = baseTimeout;
   }

   public int getTimeoutMultiplier()
   {
      return timeoutMultiplier;
   }

   public void setTimeoutMultiplier(int timeoutMultiplier)
   {
      this.timeoutMultiplier = timeoutMultiplier;
   }

   @Override
   public Socket createSocket(String host, int port) throws IOException
   {
      return getClientSocketFactory().createSocket(host, port);
   }

   @Override
   public int hashCode()
   {
      return 17;
   }

   @Override
   public boolean equals(Object o)
   {
      return this.getClass() == o.getClass();
   }

   public boolean isInit()
   {
      return init;
   }

   public synchronized void registerListener(RMISocketFactoryListener listener)
   {
      if (!listeners.contains(listener))
      {
         listeners.add(listener);
      }
   }

   public void unregisterListener(RMISocketFactoryListener listener)
   {
      listeners.remove(listener);
   }

   public synchronized RMIClientSocketFactory getClientSocketFactory()
   {
      RMIClientSocketFactory clientSocketFactory = this.clientSocketFactory;
      if (clientSocketFactory == null)
      {
         clientSocketFactory = getSocketFactory();
         this.clientSocketFactory = clientSocketFactory;
      }

      if (log.isTraceEnabled())
      {
         log.trace("[clientSocketFactory = " + clientSocketFactory + "]");
      }

      return clientSocketFactory;
   }

   public synchronized RMIServerSocketFactory getServerSocketFactory()
   {
      RMIServerSocketFactory serverSocketFactory = this.serverSocketFactory;
      if (serverSocketFactory == null)
      {
         serverSocketFactory = getSocketFactory();
         this.serverSocketFactory = serverSocketFactory;
      }

      if (log.isTraceEnabled())
      {
         log.trace("[serverSocketFactory = " + serverSocketFactory + "]");
      }

      return serverSocketFactory;
   }

   public synchronized static RMISocketFactory getSocketFactory()
   {
      RMISocketFactory socketFactory = CustomizableRMISocketFactory.socketFactory;
      if (socketFactory == null)
      {
         socketFactory = getDefaultSocketFactory();
         CustomizableRMISocketFactory.socketFactory = socketFactory;
      }

      if (log.isTraceEnabled())
      {
         log.trace("[socketFactory = " + socketFactory + "]");
      }

      return socketFactory;
   }

   public void setClientSocketFactory(RMIClientSocketFactory clientSocketFactory)
   {
      if (log.isTraceEnabled())
      {
         log.trace("[clientSocketFactory = " + clientSocketFactory + "]");
      }

      this.clientSocketFactory = clientSocketFactory;
   }

   public void setServerSocketFactory(RMIServerSocketFactory serverSocketFactory)
   {
      if (log.isTraceEnabled())
      {
         log.trace("[serverSocketFactory = " + serverSocketFactory + "]");
      }

      this.serverSocketFactory = serverSocketFactory;
   }

   public static void setSocketFactory(RMISocketFactory socketFactory)
   {
      if (log.isTraceEnabled())
      {
         log.trace("[socketFactory = " + socketFactory + "]");
      }

      CustomizableRMISocketFactory.socketFactory = socketFactory;
   }

   private static String i18nKey(String part)
   {
      return I18N_PREFIX + part;
   }
}
