
package com.cerner.fsi.oen.visualization;


public class EventEmission
{
   public static final int UNBOUNDED_MAX = -1;
   
   Event event;
   int min;
   int max;
   
   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((event == null) ? 0 : event.hashCode());
      result = prime * result + max;
      result = prime * result + min;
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
      EventEmission other = (EventEmission) obj;
      if (event == null)
      {
         if (other.event != null)
            return false;
      }
      else if (!event.equals(other.event))
         return false;
      if (max != other.max)
         return false;
      if (min != other.min)
         return false;
      return true;
   }
}
