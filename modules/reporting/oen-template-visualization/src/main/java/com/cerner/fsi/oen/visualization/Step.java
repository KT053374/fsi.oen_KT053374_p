
package com.cerner.fsi.oen.visualization;

import java.util.ArrayList;
import java.util.List;

import com.cerner.fsi.oen.visualization.xml.wrapper.PropertyWrapper;

public class Step
{
   String name;
   String type;
   Class<?> stepClass;
   String workPool;
   List<PropertyWrapper> properties;
   List<EventEmission> emittedEvents = new ArrayList<EventEmission>();
   
   public Step clone()
   {
      Step clone = new Step();
      clone.name = name;
      clone.type = type;
      clone.stepClass = stepClass;
      clone.workPool = workPool;
      if(properties != null)
      {
         clone.properties = new ArrayList<PropertyWrapper>();
         for(PropertyWrapper pw : properties)
         {
            clone.properties.add(pw);
         }
      }
      
      for(EventEmission ee : emittedEvents)
      {
         clone.emittedEvents.add(ee);
      }
      
      return clone;
   }
   
   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((name == null) ? 0 : name.hashCode());
      result = prime * result + ((workPool == null) ? 0 : workPool.hashCode());
      result = prime * result + ((properties == null) ? 0 : properties.hashCode());
      result = prime * result + ((stepClass == null) ? 0 : stepClass.getName().hashCode());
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
      Step other = (Step) obj;

      if (name == null)
      {
         if (other.name != null)
            return false;
      }
      else if (!name.equals(other.name))
         return false;
      if (workPool == null)
      {
         if (other.workPool != null)
            return false;
      }
      else if (!workPool.equals(other.workPool))
         return false;
      if (properties == null)
      {
         if (other.properties != null)
            return false;
      }
      else if (!properties.equals(other.properties))
         return false;
      if (stepClass == null)
      {
         if (other.stepClass != null)
            return false;
      }
      else if (!stepClass.getName().equals(other.stepClass.getName()))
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
