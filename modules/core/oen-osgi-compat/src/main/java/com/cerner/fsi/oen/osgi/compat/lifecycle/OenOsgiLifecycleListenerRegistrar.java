package com.cerner.fsi.oen.osgi.compat.lifecycle;

import com.cerner.fsi.oen.osgi.compat.lifecycle.OenOsgiLifecycleListenerRegistry.OenOsgiLifecycleListener;

public class OenOsgiLifecycleListenerRegistrar
{
   private OenOsgiLifecycleListener listener;

   public OenOsgiLifecycleListenerRegistrar()
   {
   }

   public void registerListener()
   {
      if (listener != null)
      {
         OenOsgiLifecycleListenerRegistry.get().registerListener(listener);
      }
   }

   public void setListener(OenOsgiLifecycleListener listener)
   {
      this.listener = listener;
   }

}
