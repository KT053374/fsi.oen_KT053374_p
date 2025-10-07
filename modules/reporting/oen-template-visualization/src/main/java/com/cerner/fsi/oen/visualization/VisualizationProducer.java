
package com.cerner.fsi.oen.visualization;

import java.util.List;

import com.cerner.fsi.oen.visualization.xml.wrapper.PropertyWrapper;



public abstract class VisualizationProducer
{
   public abstract void visualize(Event event);
   public abstract void visualize(Subscription subscription);
   public abstract void visualize(Step step);
   

   
   protected static String getProperty(List<PropertyWrapper> properties, String name)
   {
      if(properties != null)
      {
         for(PropertyWrapper property : properties)
         {
            if(property.getName().equals(name))
            {
               return property.getValue();
            }
         }
      }
      
      return null;
   }
}
