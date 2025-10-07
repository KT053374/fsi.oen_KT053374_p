
package com.cerner.fsi.oen.visualization.event.emission;

import java.util.List;

import com.cerner.common.core.types.Pair;
import com.cerner.fsi.oen.visualization.xml.wrapper.PropertyWrapper;

public class EmittedEvent
{
   public static enum Context
   {
      CHANNEL,
      CONNECTION
   }
   
   public static final int UNBOUNDED_MAX = -1;
   
   private Class<?> eventClass;
   private List<PropertyWrapper> properties;
   private int min;
   private int max;
   private Pair<Context, String> context;
   
   public EmittedEvent(Class<?> eventClass, List<PropertyWrapper> properties, int min, int max, Pair<Context, String> context)
   {
      this.eventClass = eventClass;
      this.properties = properties;
      this.min = min;
      this.max = max;
      this.context = context;
   }

   public Class<?> getEventClass()
   {
      return eventClass;
   }

   public List<PropertyWrapper> getProperties()
   {
      return properties;
   } 
   
   public int getMin()
   {
      return min;
   }

   public int getMax()
   {
      return max;
   }

   public Pair<Context, String> getContext()
   {
      return context;
   }
}
