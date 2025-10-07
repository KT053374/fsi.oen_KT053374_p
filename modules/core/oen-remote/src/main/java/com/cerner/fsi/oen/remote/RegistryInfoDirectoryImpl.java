package com.cerner.fsi.oen.remote;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RegistryInfoDirectoryImpl implements RegistryInfoLookup<RemoteRegistryReference>, RegistryInfoDirectory
{
   private static final Logger log = LoggerFactory.getLogger(RegistryInfoDirectoryImpl.class);

   private final Map<Class<? extends RemoteRegistryReference>, List<RegistryInfoLookup<?>>> registryInfoLookupsByType = new ConcurrentHashMap<Class<? extends RemoteRegistryReference>, List<RegistryInfoLookup<?>>>();

   @Override
   public synchronized void registerRegistryInfoLookup(RegistryInfoLookup<? extends RemoteRegistryReference> registryInfoLookup)
   {
      for (Class<? extends RemoteRegistryReference> registryType : registryInfoLookup.getRegistryTypes())
      {
         List<RegistryInfoLookup<?>> registryInfoLookups = registryInfoLookupsByType.get(registryType);
         if (registryInfoLookups == null)
         {
            registryInfoLookups = new LinkedList<RegistryInfoLookup<?>>();
            registryInfoLookupsByType.put(registryType, registryInfoLookups);
         }

         if (!registryInfoLookups.contains(registryInfoLookup))
         {
            registryInfoLookups.add(registryInfoLookup);
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[registryInfoLookupsByType = " + registryInfoLookupsByType + "]");
      }
   }

   @Override
   public Class<? extends RemoteRegistryReference>[] getRegistryTypes()
   {
      @SuppressWarnings("unchecked")
      Class<? extends RemoteRegistryReference>[] registryTypes = registryInfoLookupsByType.keySet().toArray(new Class[0]);

      return registryTypes;
   }

   @Override
   public Collection<RegistryInfo> lookupRegistryInfo()
   {
      Class<? extends RemoteRegistryReference>[] registryTypes = getRegistryTypes();

      if (log.isTraceEnabled())
      {
         log.trace("[registryTypes = " + registryTypes + "]");
      }

      return lookupRegistryInfo(registryTypes);
   }

   @Override
   public Collection<RegistryInfo> lookupRegistryInfo(Class<? extends RemoteRegistryReference> type)
   {
      @SuppressWarnings("unchecked")
      Class<? extends RemoteRegistryReference>[] typeArray = new Class[] { type };

      return lookupRegistryInfo(typeArray);
   }

   private Collection<RegistryInfo> lookupRegistryInfo(Class<? extends RemoteRegistryReference>[] types)
   {
      Set<RegistryInfo> allRegistryInfos = new HashSet<RegistryInfo>();
      Set<RegistryInfoLookup<?>> searchedLookups = new HashSet<RegistryInfoLookup<?>>();

      for (Class<? extends RemoteRegistryReference> type : types)
      {
         List<RegistryInfoLookup<? extends RemoteRegistryReference>> registryInfoLookups = registryInfoLookupsByType.get(type);
         if (registryInfoLookups == null)
         {
            continue;
         }

         for (RegistryInfoLookup<? extends RemoteRegistryReference> registryInfoLookup : registryInfoLookups)
         {
            if (searchedLookups.contains(registryInfoLookup))
            {
               continue;
            }

            Collection<RegistryInfo> registryInfos = registryInfoLookup.lookupRegistryInfo();
            allRegistryInfos.addAll(registryInfos);

            searchedLookups.add(registryInfoLookup);
         }
      }

      return allRegistryInfos;
   }
}
