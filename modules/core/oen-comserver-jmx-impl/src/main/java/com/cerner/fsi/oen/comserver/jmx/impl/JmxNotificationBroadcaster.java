package com.cerner.fsi.oen.comserver.jmx.impl;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import javax.management.ListenerNotFoundException;
import javax.management.MBeanNotificationInfo;
import javax.management.NotCompliantMBeanException;
import javax.management.Notification;
import javax.management.NotificationBroadcasterSupport;
import javax.management.NotificationEmitter;
import javax.management.NotificationFilter;
import javax.management.NotificationListener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.notification.OenNotificationMappings;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.framework.OenEventProcessor;
import com.cerner.fsi.oen.model.event.framework.broadcaster.OpenEngineEventBroadcaster;
import com.cerner.fsi.oen.model.event.framework.notification.NotificationBuilder;
import com.cerner.fsi.oen.stats.ComChannelStats;
import com.cerner.fsi.oen.stats.EndpointStats;
import com.cerner.fsi.oen.stats.OenNotification;
import com.cerner.fsi.oen.stats.ProcessStats;
import com.cerner.fsi.oen.stats.jmx.ComChannelStatsCompositeData;
import com.cerner.fsi.oen.stats.jmx.EndpointStatsCompositeData;

public class JmxNotificationBroadcaster implements OpenEngineEventBroadcaster, NotificationEmitter
{
   private static final Logger log = LoggerFactory.getLogger(JmxNotificationBroadcaster.class);

   private static final String NOTIFICATION_CLASS_NAME = OpenEngineEvent.class.getName();

   private static final String NOTIFICATION_DESCRIPTION = "Open Engine Event Notification";

   private final NotificationBroadcasterSupport notificationBroadcasterSupport;

   private final NotificationBuilder notificationBuilder;

   private final OenNotificationMappings notificationMappings;

   private volatile Object source;

   private static final AtomicInteger sequenceNumber = new AtomicInteger(1);

   public JmxNotificationBroadcaster(OenNotificationMappings notificationMappings, ClassMappings classMappings)
         throws NotCompliantMBeanException
   {
      this.notificationBroadcasterSupport = new NotificationBroadcasterSupport();
      this.notificationBuilder = new NotificationBuilder(classMappings);
      this.notificationMappings = notificationMappings;
   }

   public void broadcastEvent(final OpenEngineEvent event)
   {
      if (log.isTraceEnabled())
      {
         log.trace("Broadcasting " + event);
      }

      OenNotification oenNotification = notificationBuilder.create(event);

      final String notificationType = notificationMappings.get(event);

      Object[] userDatas = mapOenNotificationToUserData(oenNotification);
      for (Object userData : userDatas)
      {
         Notification notification = new Notification(notificationType, source, sequenceNumber.getAndIncrement(),
               System.currentTimeMillis());
         notification.setUserData(userData);

         if (log.isTraceEnabled())
         {
            log.trace("[notification = " + notification + "], [timestamp = " + notification.getTimeStamp() + "]");
         }

         notificationBroadcasterSupport.sendNotification(notification);
      }

      if (log.isTraceEnabled())
      {
         log.trace("Broadcasting complete for " + event);
      }
   }

   private static Object[] mapOenNotificationToUserData(OenNotification oenNotification)
   {
      if (oenNotification.attachment instanceof ProcessStats)
      {
         ProcessStats processStats = (ProcessStats) oenNotification.attachment;
         return new Object[] { EndpointStatsCompositeData.toCompositeData(processStats.getEndpointStats()), //
               ComChannelStatsCompositeData.toCompositeData(processStats.getComChannelStats()) };
      }
      else if (oenNotification.attachment instanceof EndpointStats)
      {
         return new Object[] { EndpointStatsCompositeData.toCompositeData((EndpointStats) oenNotification.attachment) };
      }
      else if (oenNotification.attachment instanceof ComChannelStats)
      {
         return new Object[] { ComChannelStatsCompositeData.toCompositeData((ComChannelStats) oenNotification.attachment) };
      }
      else
      {
         return new Object[] { oenNotification.attachment };
      }
   }

   public void addNotificationListener(NotificationListener listener, NotificationFilter filter, Object handback)
         throws IllegalArgumentException
   {
      notificationBroadcasterSupport.addNotificationListener(listener, filter, handback);
   }

   public void removeNotificationListener(NotificationListener listener, NotificationFilter filter, Object handback)
         throws ListenerNotFoundException
   {
      notificationBroadcasterSupport.removeNotificationListener(listener, filter, handback);
   }

   public void removeNotificationListener(NotificationListener listener) throws ListenerNotFoundException
   {
      notificationBroadcasterSupport.removeNotificationListener(listener);
   }

   public MBeanNotificationInfo[] getNotificationInfo()
   {
      return new MBeanNotificationInfo[] { new MBeanNotificationInfo(notificationMappings.getAll().toArray(new String[0]),
            NOTIFICATION_CLASS_NAME, NOTIFICATION_DESCRIPTION) };
   }

   public void setSource(Object source)
   {
      this.source = source;
   }

   @SuppressWarnings("unchecked")
   public void refreshProcessorRegistrations(Object eventProcessor, Map properties)
   {
      ((OenEventProcessor) eventProcessor).setEventBroadcaster(this);
   }

}
