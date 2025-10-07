package com.cerner.fsi.oen.stats.jmx;

import javax.management.openmbean.CompositeData;
import javax.management.openmbean.CompositeDataSupport;
import javax.management.openmbean.CompositeType;
import javax.management.openmbean.OpenDataException;
import javax.management.openmbean.OpenType;
import javax.management.openmbean.SimpleType;

import com.cerner.fsi.oen.stats.EndpointStats;

public class EndpointStatsCompositeData extends EndpointStats
{
   private static final long serialVersionUID = -4803537498821955073L;

   private static final String[] itemNames = new String[] { "name", //
         "stateInt", //
         "activeState", //
         "pendingMessagesCount", //
         "lastReceivedTime", //
         "lastSentTime", //
         "listenerId", //
         "error" };

   private static final CompositeType compositeType;
   static
   {
      try
      {
         compositeType = new CompositeType(EndpointStatsCompositeData.class.getName(), "endpoint stats", itemNames, itemNames,
               new OpenType[] { SimpleType.STRING, SimpleType.INTEGER, SimpleType.BOOLEAN, SimpleType.INTEGER, SimpleType.LONG,
                     SimpleType.LONG, SimpleType.LONG, SimpleType.BOOLEAN });
      }
      catch (OpenDataException e)
      {
         throw new RuntimeException(e);
      }
   }

   private EndpointStatsCompositeData(CompositeData cd)
   {
      super((String) cd.get("name"), //
            (Integer) cd.get("stateInt"), //
            (Boolean) cd.get("activeState"), //
            (Integer) cd.get("pendingMessagesCount"), //
            (Long) cd.get("lastReceivedTime"), //
            (Long) cd.get("lastSentTime"), //
            (Long) cd.get("listenerId"), //
            (Boolean) cd.get("error"));
   }

   public static EndpointStatsCompositeData from(CompositeData cd)
   {
      if (cd == null)
      {
         return null;
      }

      if (cd instanceof EndpointStatsCompositeData)
      {
         return ((EndpointStatsCompositeData) cd);
      }
      else
      {
         return new EndpointStatsCompositeData(cd);
      }
   }

   public static CompositeData toCompositeData(EndpointStats stats)
   {
      Object[] itemValues = { new String(stats.getName()), //
            new Integer(stats.getStateInt()), //
            new Boolean(stats.isActiveState()), //
            new Integer(stats.getPendingMessagesCount()), //
            new Long(stats.getLastReceivedTime()), //
            new Long(stats.getLastSentTime()),//
            new Long(stats.getListenerId()), //
            new Boolean(stats.isError()) };

      try
      {
         return new CompositeDataSupport(compositeType, itemNames, itemValues);
      }
      catch (OpenDataException e)
      {
         throw new RuntimeException(e);
      }
   }
}
