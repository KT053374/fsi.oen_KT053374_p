/**
 * Created: Jun 3, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Jun 3, 2009	   JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.controller.notification;

import javax.management.Notification;
import javax.management.openmbean.CompositeData;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.comserver.jmx.JmxOenNotification;
import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.controller.jmx.impl.OenControllerDataStorage;
import com.cerner.fsi.oen.stats.ComChannelStats;
import com.cerner.fsi.oen.stats.EndpointStats;
import com.cerner.fsi.oen.stats.OenNotification;
import com.cerner.fsi.oen.stats.ProcessStats;
import com.cerner.fsi.oen.stats.jmx.ComChannelStatsCompositeData;
import com.cerner.fsi.oen.stats.jmx.EndpointStatsCompositeData;
import com.cerner.fsi.oen.work.Work;

/**
 * <p>
 * This class is responsible for processing all the notification that will be broadcasted to
 * OenController by ComServer. It will utilize {@link OenControllerDataStorage} to perform necessary
 * updates. It extends {@link Work} abstract class, to implement a {@link Runnable} interface.
 * 
 * @author Jigar Shah
 * @author [System Integration]
 */
public class NotificationWorker extends Work
{
   private static final String SHUTDOWN_COMSERVER_EVENT = "oen.comserver.shutdown";

   protected Notification notificationObject;

   protected static final Logger log = LoggerFactory.getLogger(NotificationWorker.class);

   private volatile OenControllerDataStorage statDataStorage;

   public NotificationWorker(Notification notificationObject, OenControllerDataStorage statDataStorage)
   {
      this.notificationObject = notificationObject;
      this.statDataStorage = statDataStorage;
   }

   /**
    * Implementation of the run method for the Work object.
    */
   @Override
   public void doRun()
   {
      if (log.isTraceEnabled())
      {
         log.trace("NotificationWorker.run()");
      }

      if (log.isDebugEnabled())
      {
         log.debug("[notificationObject = " + notificationObject + "], [timestamp = " + notificationObject.getTimeStamp() + "]");
      }

      // Process the different types of notifications fired by comservers
      Object obj = null;

      if (notificationObject instanceof JmxOenNotification)
      {
         OenNotification notification = ((JmxOenNotification) notificationObject).getNotification();
         if (notification != null)
         {
            obj = notification.attachment;
         }
      }
      else
      {
         obj = notificationObject.getUserData();
      }

      if (log.isDebugEnabled())
      {
         log.debug("[attachment = " + obj + "]");
      }

      // What type of notification is this?
      String type = notificationObject.getType();

      if (log.isDebugEnabled())
      {
         log.debug(OenControllerI18n.get("com.cerner.fsi.oen.controller.notification.type", type));
      }

      if (SHUTDOWN_COMSERVER_EVENT.equals(type))
      {
         if (obj instanceof String)
         {
            statDataStorage.setComServersOffline((String) obj);
         }
         else
         {
            log.error(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.notification.NotificationWorker.notifyevent.invalidhandback",
                  SHUTDOWN_COMSERVER_EVENT, "String"));
         }
      }
      else if (type.startsWith("oen."))
      {
         if (obj == null)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.notification.NotifycationEventQueueProcessor.notifyevent.null_handback"));
            }
         }
         else
         {
            if (obj instanceof CompositeData)
            {
               CompositeData cd = (CompositeData) obj;

               if (ComChannelStatsCompositeData.class.getName().equals(cd.getCompositeType().getTypeName()))
               {
                  obj = ComChannelStatsCompositeData.from(cd);
               }
               else if (EndpointStatsCompositeData.class.getName().equals(cd.getCompositeType().getTypeName()))
               {
                  obj = EndpointStatsCompositeData.from(cd);
               }
            }

            if (obj instanceof ProcessStats)
            {
               statDataStorage.updateComChannelStats(((ProcessStats) obj).getComChannelStats());
               statDataStorage.updateEndpointStats(((ProcessStats) obj).getEndpointStats());
            }
            else if (obj instanceof EndpointStats)
            {
               statDataStorage.updateEndpointStats((EndpointStats) obj);
            }
            else if (obj instanceof ComChannelStats)
            {
               statDataStorage.updateComChannelStats((ComChannelStats) obj);
            }
            else
            {
               log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.notification.NotifycationEventQueueProcessor.notifyevent.not_null_but_invalid_handback"));
            }
         }
      }
   }
}
