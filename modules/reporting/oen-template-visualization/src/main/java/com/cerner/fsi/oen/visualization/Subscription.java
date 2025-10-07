
package com.cerner.fsi.oen.visualization;

import java.util.ArrayList;
import java.util.List;

import com.cerner.fsi.oen.visualization.xml.wrapper.PropertyWrapper;

public class Subscription
{
   List<Step> steps = new ArrayList<Step>();
   List<PropertyWrapper> properties;
   String sourceDefinition;
   
   public Subscription clone()
   {
      Subscription clone = new Subscription();
      for(Step step : steps)
      {
         clone.steps.add(step.clone());
      }
      
      if(properties != null)
      {
         clone.properties = new ArrayList<PropertyWrapper>();
         for(PropertyWrapper pw : properties)
         {
            clone.properties.add(pw);
         }
      }
      
      clone.sourceDefinition = sourceDefinition;
      
      return clone;
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((steps == null) ? 0 : steps.hashCode());
      result = prime * result + ((properties == null) ? 0 : properties.hashCode());
      result = prime * result + ((sourceDefinition == null) ? 0 : sourceDefinition.hashCode());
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
      Subscription other = (Subscription) obj;
      
      if (steps == null)
      {
         if (other.steps != null)
            return false;
      }
      else if (!steps.equals(other.steps))
         return false;
      
      if (properties == null)
      {
         if (other.properties != null)
            return false;
      }
      else if (!properties.equals(other.properties))
         return false;
      
      if (sourceDefinition == null)
      {
         if (other.sourceDefinition != null)
            return false;
      }
      else if (!sourceDefinition.equals(other.sourceDefinition))
         return false;
      return true;
   }
}
