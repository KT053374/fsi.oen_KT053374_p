package com.cerner.fsi.oen.model.event.util;

import java.util.Set;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;

public class OpenEngineEventUtils
{
   public static Set<String> getSubscriptionProperties(OpenEngineEvent event)
   {
      return event.getSubscriptionKey().getSubscriptionProperties().keySet();
   }
}
