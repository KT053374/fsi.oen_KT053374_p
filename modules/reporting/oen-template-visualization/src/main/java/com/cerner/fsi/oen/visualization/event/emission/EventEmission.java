
package com.cerner.fsi.oen.visualization.event.emission;

import java.util.Arrays;
import java.util.List;

public abstract class EventEmission
{
   public abstract List<EmittedEvent> getEmittedEvents(StepContext stepContext);
   
   public static class SimpleEventEmission extends EventEmission
   {
      private final Class<?> eventClass;
      
      public SimpleEventEmission(Class<?> eventClass)
      {
         this.eventClass = eventClass;
      }

      @Override
      public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
      {
         EmittedEvent ee = new EmittedEvent(eventClass, null, 1, 1, null);
         return Arrays.asList(ee);
      }
   }
}
