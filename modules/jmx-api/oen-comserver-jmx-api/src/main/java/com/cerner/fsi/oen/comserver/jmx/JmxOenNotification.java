package com.cerner.fsi.oen.comserver.jmx;

import javax.management.Notification;

import com.cerner.fsi.oen.stats.OenNotification;

@Deprecated
public class JmxOenNotification extends Notification
{
   private static final long serialVersionUID = 2042603392201861070L;

   private final OenNotification notification;

   public JmxOenNotification(String type, Object source, long sequenceNumber, long timeStamp, OenNotification notification)
   {
      super(type, source, sequenceNumber, timeStamp);
      this.notification = notification;
   }

   public OenNotification getNotification()
   {
      return notification;
   }
}
