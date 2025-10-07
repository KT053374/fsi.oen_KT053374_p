package com.cerner.fsi.oen.comserver.jmx.impl.spring;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.comserver.jmx.impl.ResidentComserverMBeanFacade;
import com.cerner.fsi.oen.osgi.compat.lifecycle.OenOsgiLifecycleListenerRegistry.OenOsgiLifecycle;
import com.cerner.fsi.oen.osgi.compat.lifecycle.OenOsgiLifecycleListenerRegistry.OenOsgiLifecycleListener;

public class ComserverOsgiLifecycleListener extends OenOsgiLifecycleListener
{
   private static final Logger log = LoggerFactory.getLogger(ComserverOsgiLifecycleListener.class);

   private ResidentComserverMBeanFacade comserverMBeanFacade;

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
         comserverMBeanFacade.loadMemory();
         comserverMBeanFacade.startServices();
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
         comserverMBeanFacade.stopServices();
         comserverMBeanFacade.clearMemory();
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

   public void setComserverMBeanFacade(ResidentComserverMBeanFacade comserverMBeanFacade)
   {
      this.comserverMBeanFacade = comserverMBeanFacade;
   }

}
