package com.cerner.fsi.oen.stats;

import java.io.Serializable;

public class OenNotification implements Serializable
{
   private static final long serialVersionUID = 4089572632394589400L;

   public Serializable attachment;
   
   public String eventType;

   public OenNotification(Serializable attachment, String eventType)
   {
      this.attachment = attachment;
      this.eventType = eventType;
   }
   
   public String toString()
   {
      return "OenNotification[eventType = " + eventType + ", attachment = " + attachment + "]";
   }
}