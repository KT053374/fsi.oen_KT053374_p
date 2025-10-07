package com.cerner.fsi.oen.remote.util;

import com.cerner.fsi.oen.remote.RegistryInfoDirectory;
import com.cerner.fsi.oen.remote.RemoteRegistryReference;
import com.cerner.fsi.oen.remote.SelfDiscoveredRemotingManager;

public class SelfDiscoveredRemotePortRuntimeRegistryLookup extends RemotePortRuntimeRegistryLookup
{
   public SelfDiscoveredRemotePortRuntimeRegistryLookup(RegistryInfoDirectory registryInfoDirectory)
   {
      super(registryInfoDirectory);
   }

   @Override
   @SuppressWarnings("unchecked")
   public Class<? extends RemoteRegistryReference>[] getRegistryTypes()
   {
      return new Class[] { SelfDiscoveredRemotingManager.class };
   }
}