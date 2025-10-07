package com.cerner.fsi.oen.osgi.compat.plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import com.cerner.fsi.oen.osgi.compat.plugin.PluginEventListener.PluginEvent;

public class PluginEventBroadcaster
{
   private static final PluginEventBroadcaster instance = new PluginEventBroadcaster();

   private final List<PluginEventListener> listeners = Collections.synchronizedList(new LinkedList<PluginEventListener>());

   public static PluginEventBroadcaster getInstance()
   {
      return instance;
   }

   public void publishPluginEvent(PluginEvent event)
   {
      List<PluginEventListener> listeners = new ArrayList<PluginEventListener>(this.listeners);
      for (PluginEventListener listener : listeners)
      {
         listener.onPluginEvent(event);
      }
   }

   public List<PluginEventListener> getListeners()
   {
      return listeners;
   }
}
