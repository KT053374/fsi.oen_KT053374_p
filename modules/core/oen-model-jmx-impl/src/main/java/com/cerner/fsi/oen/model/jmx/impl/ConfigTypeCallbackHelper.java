package com.cerner.fsi.oen.model.jmx.impl;

import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;

import com.cerner.fsi.oen.stats.ConfigType;

public class ConfigTypeCallbackHelper
{
   public static void forAllConfigTypes(Map<ConfigType, Collection<String>> entries, ConfigTypeCallback callback)
   {
      if (entries == null)
      {
         return;
      }
      
      for (Entry<ConfigType, Collection<String>> unregisterEntry : entries.entrySet())
      {
         ConfigType configType = unregisterEntry.getKey();
         Collection<String> names = unregisterEntry.getValue();

         for (String name : names)
         {
            callback.call(configType, name);
         }
      }
   }
   
   public static abstract class ConfigTypeCallback
   {
      protected abstract void call(ConfigType configType, String name);
   }
}
