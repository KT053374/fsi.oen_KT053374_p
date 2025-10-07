package com.cerner.fsi.oen.controller.jmx.impl.spring;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.controller.jmx.impl.OenController;
import com.cerner.fsi.oen.osgi.compat.lifecycle.OenOsgiLifecycleListenerRegistry.OenOsgiLifecycle;
import com.cerner.fsi.oen.osgi.compat.lifecycle.OenOsgiLifecycleListenerRegistry.OenOsgiLifecycleListener;

public class ControllerOsgiLifecycleListener extends OenOsgiLifecycleListener
{
   private static final Logger log = LoggerFactory.getLogger(ControllerOsgiLifecycleListener.class);

   private OenController oenController;

   @Override
   public ListenerHook[] getListenerHooks()
   {
      return new ListenerHook[] { new ListenerHook()
      {
         @Override
         public OenOsgiLifecycle getLifecycle()
         {
            return OenOsgiLifecycle.STARTUP;
         }

         @Override
         public void notifyPhase()
         {
            notifyAfterStartup();
         }
      }, new ListenerHook()
      {
         @Override
         public OenOsgiLifecycle getLifecycle()
         {
            return OenOsgiLifecycle.SHUTDOWN;
         }

         public void notifyPhase()
         {
            notifyBeforeShutdown();
         }
      } };
   }

   private void notifyAfterStartup()
   {
      try
      {
         oenController.start();
      }
      catch (IOException e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new RuntimeException(e);
      }
   }

   private void notifyBeforeShutdown()
   {
      try
      {
         oenController.stop();
      }
      catch (IOException e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new RuntimeException(e);
      }
   }

   public void setOenController(OenController oenController)
   {
      this.oenController = oenController;
   }

}
