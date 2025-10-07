package com.cerner.fsi.oen.stats.jmx;

import javax.management.openmbean.CompositeData;
import javax.management.openmbean.CompositeDataSupport;
import javax.management.openmbean.CompositeType;
import javax.management.openmbean.OpenDataException;
import javax.management.openmbean.OpenType;
import javax.management.openmbean.SimpleType;

import com.cerner.fsi.oen.stats.ComChannelStats;

public class ComChannelStatsCompositeData extends ComChannelStats
{
   private static final long serialVersionUID = 1006251065325459233L;

   private static final String[] itemNames = new String[] { "name", //
         "numMessageProcessed", //
         "state", //
         "error", //
         "lastSubmittedTime", //
         "lastCompletedTime" };

   private static final CompositeType compositeType;
   static
   {
      try
      {
         compositeType = new CompositeType(ComChannelStatsCompositeData.class.getName(), "comchannel stats", itemNames, itemNames,
               new OpenType[] { SimpleType.STRING, SimpleType.INTEGER, SimpleType.INTEGER, SimpleType.BOOLEAN, SimpleType.LONG,
                     SimpleType.LONG });
      }
      catch (OpenDataException e)
      {
         throw new RuntimeException(e);
      }
   }

   private ComChannelStatsCompositeData(CompositeData cd)
   {
      super((String) cd.get("name"), //
            (Integer) cd.get("numMessageProcessed"), //
            (Integer) cd.get("state"), //
            (Boolean) cd.get("error"), //
            (Long) cd.get("lastSubmittedTime"), //
            (Long) cd.get("lastCompletedTime"));
   }

   public static ComChannelStatsCompositeData from(CompositeData cd)
   {
      if (cd == null)
      {
         return null;
      }

      if (cd instanceof ComChannelStatsCompositeData)
      {
         return ((ComChannelStatsCompositeData) cd);
      }
      else
      {
         return new ComChannelStatsCompositeData(cd);
      }
   }

   public static CompositeData toCompositeData(ComChannelStats stats)
   {
      Object[] itemValues = { new String(stats.getName()), //
            new Integer(stats.getNumMessageProcessed()), //
            new Integer(stats.getState()), //
            new Boolean(stats.isError()), //
            new Long(stats.getLastSubmittedTime()), //
            new Long(stats.getLastCompletedTime()) };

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
