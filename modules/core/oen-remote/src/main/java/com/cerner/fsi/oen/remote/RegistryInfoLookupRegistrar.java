package com.cerner.fsi.oen.remote;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.state.Initializable;

public class RegistryInfoLookupRegistrar implements Initializable
{
   private static final Logger log = LoggerFactory.getLogger(RegistryInfoLookupRegistrar.class);

   private RegistryInfoDirectory registryInfoDirectory;

   private RegistryInfoLookup<?> registryInfoLookup;

   private boolean init;

   public void init()
   {
      if (isInit())
      {
         return;
      }

      if (registryInfoDirectory == null)
      {
         throw new IllegalStateException("registryInfoDirectory cannot be null");
      }

      if (log.isTraceEnabled())
      {
         log.trace("Registering RegistryInfoLookup [" + registryInfoLookup + "] to RegistryInfoDirectory.");
      }

      if (registryInfoLookup != null)
      {
         registryInfoDirectory.registerRegistryInfoLookup(registryInfoLookup);
      }

      init = true;
   }

   public boolean isInit()
   {
      return init;
   }

   public void setRegistryInfoDirectory(RegistryInfoDirectory registryInfoDirectory)
   {
      this.registryInfoDirectory = registryInfoDirectory;
   }

   public void setRegistryInfoLookup(RegistryInfoLookup<?> registryInfoLookup)
   {
      this.registryInfoLookup = registryInfoLookup;
   }
}
