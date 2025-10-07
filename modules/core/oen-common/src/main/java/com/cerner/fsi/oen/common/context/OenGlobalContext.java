package com.cerner.fsi.oen.common.context;

import java.util.HashMap;
import java.util.Map;

public class OenGlobalContext
{
   private final Map<String, Object> globalObjects = new HashMap<String, Object>();
   
   private static final OenGlobalContext instance = new OenGlobalContext();
   
   protected OenGlobalContext()
   {
   }
   
   public static OenGlobalContext get()
   {
      return instance;
   }

   public <T> T getObject(Class<T> expectedClass, String name)
   {
      return expectedClass.cast(globalObjects.get(name));
   }

   public void setObject(String name, Object object)
   {
      globalObjects.put(name, object);
   }
   
   public void removeObject(String name)
   {
      globalObjects.remove(name);
   }
}
