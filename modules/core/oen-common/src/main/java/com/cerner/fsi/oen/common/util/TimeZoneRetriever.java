package com.cerner.fsi.oen.common.util;

import java.util.TimeZone;


public interface TimeZoneRetriever
{
   public static String TIME_ZONE_RETRIEVER_NAME = "oenTimeZoneRetriever";
   public TimeZone getTimeZone ();
}
