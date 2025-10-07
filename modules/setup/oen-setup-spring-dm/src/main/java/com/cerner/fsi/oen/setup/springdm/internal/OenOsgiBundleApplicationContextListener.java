package com.cerner.fsi.oen.setup.springdm.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.eclipse.gemini.blueprint.context.event.OsgiBundleApplicationContextEvent;
import org.eclipse.gemini.blueprint.context.event.OsgiBundleApplicationContextListener;
import org.eclipse.gemini.blueprint.context.event.OsgiBundleContextClosedEvent;
import org.eclipse.gemini.blueprint.context.event.OsgiBundleContextFailedEvent;
import org.eclipse.gemini.blueprint.context.event.OsgiBundleContextRefreshedEvent;

import com.cerner.fsi.oen.osgi.compat.plugin.PluginEventBroadcaster;
import com.cerner.fsi.oen.osgi.compat.plugin.PluginEventListener.PluginEvent;
import com.cerner.fsi.oen.osgi.compat.plugin.PluginEventListener.PluginEventType;

public class OenOsgiBundleApplicationContextListener implements OsgiBundleApplicationContextListener
{
   private static final Logger log = LoggerFactory.getLogger(OenOsgiBundleApplicationContextListener.class);

   @Override
   public void onOsgiApplicationEvent(OsgiBundleApplicationContextEvent event)
   {
      logApplicationEvent(event);

      final String pluginName = event.getApplicationContext().getId();

      final PluginEventBroadcaster pluginEventBroadcaster = PluginEventBroadcaster.getInstance();

      if (event instanceof OsgiBundleContextFailedEvent)
      {
         pluginEventBroadcaster.publishPluginEvent(new PluginEvent(PluginEventType.INIT_FAIL, pluginName));
      }
   }

   private void logApplicationEvent(OsgiBundleApplicationContextEvent event)
   {
      String applicationContextString = event.getApplicationContext().getDisplayName();

      if (event instanceof OsgiBundleContextRefreshedEvent)
      {
         log.info("Application context successfully refreshed (" + applicationContextString + ")");
      }

      if (event instanceof OsgiBundleContextFailedEvent)
      {
         OsgiBundleContextFailedEvent failureEvent = (OsgiBundleContextFailedEvent) event;
         log.error("Application context refresh failed (" + applicationContextString + ")", failureEvent.getFailureCause());
         failureEvent.getFailureCause().printStackTrace();
      }

      if (event instanceof OsgiBundleContextClosedEvent)
      {
         OsgiBundleContextClosedEvent closedEvent = (OsgiBundleContextClosedEvent) event;
         Throwable error = closedEvent.getFailureCause();

         if (error == null)
         {
            log.info("Application context succesfully closed (" + applicationContextString + ")");
         }
         else
         {
            log.error("Application context close failed (" + applicationContextString + ")", error);
            error.printStackTrace();
         }
      }
   }
}
