package com.cerner.fsi.oen.osgi.compat.plugin;

public interface PluginEventListener
{
   public enum PluginEventType
   {
      // Plugin Context Events
      BOOTSTRAP,
      INIT_START,
      INIT_FAIL,
      INIT_SUCCESS
   }

   void onPluginEvent(PluginEvent event);

   public class PluginEvent
   {
      public PluginEvent(PluginEventType eventType, String pluginName)
      {
         this.eventType = eventType;
         this.pluginName = pluginName;
      }

      public final PluginEventType eventType;

      public final String pluginName;

      @Override
      public String toString()
      {
         return "PluginEvent [eventType=" + eventType + ", pluginName=" + pluginName + "]";
      }
   }
}
