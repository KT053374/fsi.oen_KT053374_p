
package com.cerner.fsi.oen.visualization;

import java.util.ArrayList;
import java.util.List;

import com.cerner.common.core.types.Pair;
import com.cerner.fsi.oen.visualization.event.emission.EmittedEvent.Context;
import com.cerner.fsi.oen.visualization.xml.wrapper.PropertyWrapper;

public class Event
{
   String type;
   Class<?> eventClass;
   List<PropertyWrapper> properties;
   List<Subscription> subscriptions;
   Pair<Context, String> context;
   
   public Event clone()
   {
      Event e = new Event();
      e.type = type;
      e.eventClass = eventClass;
      if(properties != null)
      {
         e.properties = new ArrayList<PropertyWrapper>();
         for(PropertyWrapper pw : properties)
         {
            e.properties.add(pw.clone());
         }
      }

      if(subscriptions != null)
      {
         e.subscriptions = new ArrayList<Subscription>();
         for(Subscription s : subscriptions)
         {
            e.subscriptions.add(s.clone());
         }
      }
      
      if(context != null)
      {
         e.context = Pair.create(context.getFirstValue(), context.getSecondValue());
      }
      
      return e;
   }
   
   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((context == null) ? 0 : context.hashCode());
      result = prime * result + ((eventClass == null) ? 0 : eventClass.getName().hashCode());
      result = prime * result + ((properties == null) ? 0 : properties.hashCode());
      result = prime * result + ((type == null) ? 0 : type.hashCode());
      return result;
   }
   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
         return true;
      if (obj == null)
         return false;
      if (getClass() != obj.getClass())
         return false;
      Event other = (Event) obj;
      if (context == null)
      {
         if (other.context != null)
            return false;
      }
      else if (!context.equals(other.context))
         return false;
      if (eventClass == null)
      {
         if (other.eventClass != null)
            return false;
      }
      else if (!eventClass.getName().equals(other.eventClass.getName()))
         return false;
      if (properties == null)
      {
         if (other.properties != null)
            return false;
      }
      else if (!properties.equals(other.properties))
         return false;
      if (type == null)
      {
         if (other.type != null)
            return false;
      }
      else if (!type.equals(other.type))
         return false;
      return true;
   }
}
