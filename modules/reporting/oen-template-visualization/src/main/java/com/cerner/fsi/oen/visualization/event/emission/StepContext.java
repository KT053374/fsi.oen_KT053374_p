
package com.cerner.fsi.oen.visualization.event.emission;

import java.util.List;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.visualization.xml.wrapper.PropertyWrapper;

public class StepContext
{
   private Class<? extends OpenEngineEvent> parentEvent;
   private List<PropertyWrapper> properties;
   
   public StepContext(Class<? extends OpenEngineEvent> parentEvent, List<PropertyWrapper> properties)
   {
      this.parentEvent = parentEvent;
      this.properties = properties;
   }
   
   public Class<? extends OpenEngineEvent> getParentEvent()
   {
      return parentEvent;
   }
   
   public List<PropertyWrapper> getProperties()
   {
      return properties;
   }
}
