package com.cerner.fsi.oen.remote;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.RMIClientSocketFactory;
import java.util.Collection;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.net.NetUtils;
import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;
import com.cerner.fsi.oen.remote.i18n.OenRemoteI18n;

public abstract class RegistryUtils
{
   private static final Logger log = LoggerFactory.getLogger(RegistryUtils.class);

   private static final String BIND_NAME_PREFIX = "oen_";

   public static Registry locateDiscoveryRegistry(String discoveryRemoteHost, int discoveryRemotePort) throws RemoteException
   {
      Registry registry;
      try
      {
         registry = locateRegistry(discoveryRemoteHost, discoveryRemotePort);
      }
      catch (RemoteException e)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.err.locate_discovery_registry",
                  DiscoveryRegistryFactory.DISCOVERY_REGISTRY_BIND_NAME, discoveryRemoteHost, discoveryRemotePort), e);
         }

         throw e;
      }

      return registry;
   }

   public static Registry locateRegistry(String remoteHost, int remotePort) throws RemoteException
   {
      return locateRegistry(remoteHost, remotePort, null);
   }

   public static Registry locateRegistry(String remoteHost, int remotePort, RMIClientSocketFactory clientSocketFactory)
         throws RemoteException
   {
      Registry registry;
      try
      {
         registry = LocateRegistry.getRegistry(remoteHost, remotePort);
         registry.list();
      }
      catch (RemoteException e)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.err.registry_utils.cannot_locate", remoteHost, remotePort), e);
         }

         throw e;
      }

      return registry;
   }

   public static DiscoveredRemotingManager discoverRemotingManager(String remoteHost, int remotePort) throws RemoteException
   {
      return discoverRemotingManager(remoteHost, remotePort, null);
   }

   public static DiscoveredRemotingManager discoverRemotingManager(String remoteHost, int remotePort,
         RMIClientSocketFactory clientSocketFactory) throws RemoteException
   {
      if (remotePort <= 0)
      {
         return null;
      }

      final Registry registry = locateRegistry(remoteHost, remotePort, clientSocketFactory);

      final String[] bindNames;
      try
      {
         bindNames = registry.list();
      }
      catch (RemoteException e)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenRemoteI18n.get("oen.remote.err.registry_utils.cannot_locate", remoteHost, remotePort), e);
         }

         // Return null to indicate simply that no registry is running at this address.
         return null;
      }

      DiscoveredRemotingManager discovered = null;

      for (String bindName : bindNames)
      {
         String type = deriveTypeFromBindName(bindName);

         if (DiscoveredRemotingManager.class.getName().equals(type))
         {
            try
            {
               discovered = (DiscoveredRemotingManager) registry.lookup(bindName);
            }
            catch (Exception e)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.err.registry_utils.no_discovered_manager.exception", bindName,
                        remoteHost, remotePort), e);
               }

               continue;
            }
         }
      }

      // Throw error at this point because the RMI registry is in an invalid or transient state,
      // where it can be detected but no valid Discovered Manager is found listed in it.
      if (discovered == null)
      {
         throw new RemoteException(OenRemoteI18n.get("oen.remote.err.registry_utils.no_discovered_manager.bindNames", remoteHost,
               remotePort, bindNames));
      }

      return discovered;
   }

   private static String deriveTypeFromBindName(String bindName)
   {
      try
      {
         return new RemoteObjectKey(bindName).type;
      }
      catch (IllegalArgumentException e)
      {
         return null;
      }
   }

   public static RegistryInfo refreshRegistryInfo(RegistryInfoDirectory registryInfoDirectory,
         Class<? extends RemoteRegistryReference> registryType, String remoteHost, int remotePort)
   {
      return refreshRegistryInfo(registryInfoDirectory, registryType, remoteHost, remotePort, false);
   }

   public static RegistryInfo refreshRegistryInfo(RegistryInfoDirectory registryInfoDirectory,
         Class<? extends RemoteRegistryReference> registryType, String remoteHost, int remotePort, boolean force)
   {
      if (force || RegistryUtils.isBlankHost(remoteHost) || remotePort <= 0)
      {
         final Collection<RegistryInfo> registryInfos = registryInfoDirectory.lookupRegistryInfo(registryType);

         if (!registryInfos.isEmpty())
         {
            RegistryInfo registryInfo = registryInfos.iterator().next();
            RegistryInfo mergedRegistryInfo = new RegistryInfo( //
                  // Looked up Registry Info if not blank overwrites current remote host.
                  !RegistryUtils.isBlankHost(registryInfo.host) ? registryInfo.host : ensureLocalRemoteHost(remoteHost), //
                  // Looked up Registry Info if not blank overwrites current remote port.
                  registryInfo.port > 0 ? registryInfo.port : remotePort);

            if (log.isTraceEnabled())
            {
               log.trace("looked up: [registryInfos = " + registryInfos + "] using " + registryInfo);
               log.trace("defined: [remoteHost = " + remoteHost + "], [remotePort = " + remotePort + "]");
               log.trace("merged: " + registryInfo);
            }

            if (mergedRegistryInfo.host.equalsIgnoreCase(remoteHost) && mergedRegistryInfo.port == remotePort)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.registry_utils.refresh_info.unchanged", remoteHost, remotePort));
               }
            }
            else
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenRemoteI18n.get("oen.remote.registry_utils.refresh_info.changed", remoteHost, remotePort,
                        mergedRegistryInfo.host, mergedRegistryInfo.port));
               }

               remoteHost = mergedRegistryInfo.host;
               remotePort = mergedRegistryInfo.port;
            }
         }
         else
         {
            // Blank, non-wildcard host indicates local host.
            remoteHost = ensureLocalRemoteHost(remoteHost);

            if (log.isDebugEnabled())
            {
               log.debug(OenRemoteI18n.get("oen.remote.registry_utils.refresh_info.no_info", remoteHost, remotePort));
            }
         }
      }

      return new RegistryInfo(remoteHost, remotePort);
   }

   public static boolean isBlankHost(String host)
   {
      return StringUtils.isBlank(host) || NetUtils.isWildcardAddress(host);
   }

   public static String ensureLocalRemoteHost(String localRemoteHost)
   {
      // A blank or wildcard host should be set to the real local host.
      if (RegistryUtils.isBlankHost(localRemoteHost))
      {
         InetAddress localAddress;
         try
         {
            localAddress = InetAddress.getLocalHost();

            if (log.isTraceEnabled())
            {
               log.trace("[localAddress = " + localAddress + "]");
            }

            localRemoteHost = localAddress.getCanonicalHostName();
         }
         catch (UnknownHostException e)
         {
            if (log.isTraceEnabled())
            {
               log.trace("Local address could not be determined, assuming loopback localhost.", e);
            }

            localRemoteHost = "localhost";
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[localRemoteHost = " + localRemoteHost + "]");
      }

      return localRemoteHost;
   }

   public static RemoteObjectKey buildRemoteObjectKey(String host, int port, Class<? extends RemoteRegistryReference> type)
   {
      return new RemoteObjectKey(BIND_NAME_PREFIX + "{host:" + host + "}{port:" + port + "}", type);
   }
}
