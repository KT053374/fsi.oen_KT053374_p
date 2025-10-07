package com.cerner.fsi.oen.script;

import java.util.HashMap;
import java.util.Map;

public abstract class BaseScriptExecutionEnvironment
{
   protected final Map<String, Object> environmentObjects = new HashMap<String, Object>();

   public BaseScriptExecutionEnvironment()
   {
   }

   public void clear()
   {
      environmentObjects.clear();
   }

   public Map<String, Object> getEnvironmentObjects()
   {
      return environmentObjects;
   }

   public void setEnvironmentObjects(Map<String, Object> environmentObjects)
   {
      this.environmentObjects.clear();
      this.environmentObjects.putAll(environmentObjects);
   }
}
