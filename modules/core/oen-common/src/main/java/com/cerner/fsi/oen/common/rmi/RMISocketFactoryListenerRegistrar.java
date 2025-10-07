package com.cerner.fsi.oen.common.rmi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.state.Initializable;

public class RMISocketFactoryListenerRegistrar implements Initializable
{
   private static final Logger log = LoggerFactory.getLogger(RMISocketFactoryListenerRegistrar.class);

   private CustomizableRMISocketFactory socketFactory;

   private RMISocketFactoryListener listener;

   private boolean init;

   public void init()
   {
      if (isInit())
      {
         return;
      }

      if (socketFactory == null)
      {
         throw new IllegalStateException("socketFactory cannot be null");
      }

      if (log.isTraceEnabled())
      {
         log.trace("Registering listener [" + listener + "] to RMI socket factory.");
      }

      if (listener != null)
      {
         socketFactory.registerListener(listener);
      }

      init = true;
   }

   public boolean isInit()
   {
      return init;
   }

   public void setSocketFactory(CustomizableRMISocketFactory socketFactory)
   {
      this.socketFactory = socketFactory;
   }

   public void setListener(RMISocketFactoryListener listener)
   {
      this.listener = listener;
   }
}