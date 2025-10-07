package com.cerner.fsi.oen.remote;

import java.util.Collection;

import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;

public interface RegistryInfoDirectory
{
   void registerRegistryInfoLookup(RegistryInfoLookup<? extends RemoteRegistryReference> registryInfoLookup);

   Class<? extends RemoteRegistryReference>[] getRegistryTypes();

   Collection<RegistryInfo> lookupRegistryInfo();

   Collection<RegistryInfo> lookupRegistryInfo(Class<? extends RemoteRegistryReference> type);
}