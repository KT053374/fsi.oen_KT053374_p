
package com.cerner.fsi.oen.visualization;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Repeats
{
   private final Map<Object, List<Object>> repeats;
   private final Map<Object, String> labels;
   private final Map<Object, Integer> depths;
   private final Class<?>[] repeatTypes;
   
   public Repeats(Object visualizationObject, Class<?>... repeatTypes)
   {
      repeats = new HashMap<Object, List<Object>>();
      depths = new HashMap<Object, Integer>();
      this.repeatTypes = repeatTypes;
      calculateRepeats(visualizationObject);
      labels = new HashMap<Object, String>();
   }
   
   public boolean isRepeated(Object visualizationObject)
   {
      return getRepeatCount(visualizationObject) > 1;
   }
   
   public int getRepeatCount(Object visualizationObject)
   {
      List<Object> instances = repeats.get(visualizationObject);
      
      //if instances is null, must not be a handled type
      if(instances == null)
      {
         return 1;
      }
      
      for(Object instance : instances)
      {
         if(instance == visualizationObject)
         {
            return instances.size();
         }
      }
      
      //if it wasn't in the list above, it must be part of a larger repeat
      return 1;
   }
   
   public int getRepeatIndex(Object visualizationObject)
   {
      //safeguard against objects that are part of a larger repeat
      if(!isRepeated(visualizationObject))
      {
         return 0;
      }
      
      List<Object> instances = repeats.get(visualizationObject);
      for(int i=0; i<instances.size(); i++)
      {
         if(instances.get(i) == visualizationObject)
         {
            return i;
         }
      }
      
      throw new IllegalArgumentException("object not in repeat map");
   }
   
   public int getDepth(Object visualizationObject)
   {
      return depths.get(visualizationObject);
   }
   
   public String getLabel(Object visualizationObject)
   {
      return labels.get(visualizationObject);
   }
   
   public void setLabel(Object visualizationObject, String label)
   {
      labels.put(visualizationObject, label);
   }
   
   public String setUniqueLabel(Object visualizationObject, String prefix)
   {
      int index = 1;
      while(labels.values().contains(prefix+" "+index))
      {
         index++;
      }
      
      labels.put(visualizationObject, prefix + " " + index);
      return prefix + " " + index;
   }
   
   private boolean isHandledType(Class<?> clazz)
   {
      if(repeatTypes == null)
      {
         return true;
      }
      
      for(Class<?> type : repeatTypes)
      {
         if(clazz.equals(type))
         {
            return true;
         }
      }
      
      return false;
   }
   
   private int calculateRepeats(Object obj)
   {
      if(obj == null)
      {
         return 0;
      }
      
      if(isHandledType(obj.getClass()))
      {
         List<Object> instances = repeats.get(obj);
         if(instances != null)
         {
            instances.add(obj);
            //don't go any farther once we've found a repeat
            
            Integer depth = depths.get(obj);
            if(depth == null)
            {
               //if the object is in the repeats map, but it's depth hasn't yet been
               //calculated, it must be recursive - exit out
               return 1;
            }
            else
            {
               return depth;
            }
         }
   
         
         instances = new ArrayList<Object>();
         repeats.put(obj, instances);
         instances.add(obj);
      }
      
      int childDepth = 0;
      if(obj instanceof Event)
      {
         for(Subscription subscription : ((Event)obj).subscriptions)
         {
            int d = calculateRepeats(subscription);

            if(d > childDepth)
            {
               childDepth = d;
            }
         }
      }
      else if(obj instanceof Subscription)
      {
         for(Step step : ((Subscription)obj).steps)
         {
            int d = calculateRepeats(step);
            if(d > childDepth)
            {
               childDepth = d;
            }
         }
      }
      else if(obj instanceof Step)
      {
         for(EventEmission emission : ((Step)obj).emittedEvents)
         {
            int d = calculateRepeats(emission);

            if(d > childDepth)
            {
               childDepth = d;
            }
         }
      }
      else if(obj instanceof EventEmission)
      {
         childDepth = calculateRepeats(((EventEmission)obj).event);
      }
      else
      {
         throw new IllegalArgumentException("unsupported type: "+obj.getClass().getName());
      }
      
      int depth = 1 + childDepth;
      
      if(isHandledType(obj.getClass()))
      {
         depths.put(obj, depth);
      }
      
      return depth;
   }
}
