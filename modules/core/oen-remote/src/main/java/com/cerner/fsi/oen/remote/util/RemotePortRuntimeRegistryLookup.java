package com.cerner.fsi.oen.remote.util;

import java.net.ServerSocket;
import java.rmi.server.RMISocketFactory;
import java.util.Collection;
import java.util.Collections;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.rmi.CustomizableRMISocketFactory;
import com.cerner.fsi.oen.common.rmi.RMISocketFactoryListener;
import com.cerner.fsi.oen.common.state.Initializable;
import com.cerner.fsi.oen.remote.RegistryInfoDirectory;
import com.cerner.fsi.oen.remote.RegistryInfoLookup;
import com.cerner.fsi.oen.remote.RegistryInfoLookupRegistrar;
import com.cerner.fsi.oen.remote.RemoteRegistryReference;
import com.cerner.fsi.oen.remote.util.RemotePortRuntimeContainer.RemoteInfo;

public abstract class RemotePortRuntimeRegistryLookup implements RegistryInfoLookup<RemoteRegistryReference>, Initializable
{
   private static final Logger log = LoggerFactory.getLogger(RemotePortRuntimeRegistryLookup.class);

   public static final long DEFAULT_WAIT_TIMEOUT = 360000; // 6 minutes to determine a port

   private final RegistryInfoDirectory registryInfoDirectory;

   private final RemotePortRuntimeContainer runtimeContainer = RemotePortRuntimeContainer.getInstance();

   private volatile boolean init;

   private volatile long waitTimeout = DEFAULT_WAIT_TIMEOUT;

   public RemotePortRuntimeRegistryLookup(final RegistryInfoDirectory registryInfoDirectory)
   {
      this.registryInfoDirectory = registryInfoDirectory;
   }

   @Override
   public synchronized void init() throws Exception
   {
      if (isInit())
      {
         return;
      }

      RegistryInfoLookupRegistrar registrar = new RegistryInfoLookupRegistrar();
      registrar.setRegistryInfoDirectory(registryInfoDirectory);
      registrar.setRegistryInfoLookup(this);
      registrar.init();

      RMISocketFactory socketFactory = RMISocketFactory.getSocketFactory();
      if (socketFactory instanceof CustomizableRMISocketFactory)
      {
         if (log.isTraceEnabled())
         {
            log.trace("Registering listener.");
         }

         ((CustomizableRMISocketFactory) socketFactory).registerListener(new RMISocketFactoryListener()
         {
            @Override
            public void notifyServerSocketBindSuccess(RMISocketFactory socketFactory, int port, ServerSocket serverSocket)
            {
               String newRemoteHost = serverSocket.getInetAddress().getCanonicalHostName();
               int newRemotePort = serverSocket.getLocalPort();

               runtimeContainer.setRemoteInfo(newRemoteHost, newRemotePort);
            }
         });
      }
      else
      {
         log.warn("Cannot register listener.");
      }

      init = true;
   }

   @Override
   public boolean isInit()
   {
      return init;
   }

   public void setWaitTimeout(long waitTimeout)
   {
      this.waitTimeout = waitTimeout;
   }

   @Override
   public Collection<RegistryInfo> lookupRegistryInfo()
   {
      RegistryInfo registryInfo;
      try
      {
         registryInfo = getRegistryInfo();
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         throw new RuntimeException(e);
      }
      return registryInfo != null ? Collections.singletonList(registryInfo) //
            : Collections.<RegistryInfo> emptyList();
   }

   public RegistryInfo getRegistryInfo() throws InterruptedException
   {
      RemoteInfo remoteInfo = runtimeContainer.getRemoteInfo(waitTimeout);
      return remoteInfo != null ? new RegistryInfo(remoteInfo.host, remoteInfo.port) : null;
   }

}
