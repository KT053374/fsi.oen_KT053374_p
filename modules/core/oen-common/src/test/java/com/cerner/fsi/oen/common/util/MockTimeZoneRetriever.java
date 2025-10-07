
package com.cerner.fsi.oen.common.util;

import java.util.TimeZone;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;

public class MockTimeZoneRetriever implements TimeZoneRetriever
{
   public TimeZone getTimeZone()
   {
      return TimeZone.getDefault();
   }
}
