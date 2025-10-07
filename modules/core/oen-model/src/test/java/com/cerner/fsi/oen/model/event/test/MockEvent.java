
package com.cerner.fsi.oen.model.event.test;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;

public interface MockEvent extends OpenEngineEvent
{
   String getProp();
   
   void setProp(String prop);
}
