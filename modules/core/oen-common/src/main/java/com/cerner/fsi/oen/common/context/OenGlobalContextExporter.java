package com.cerner.fsi.oen.common.context;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class OenGlobalContextExporter
{
   private final Map<String, Object> exportedObjects = new HashMap<String, Object>();

   public OenGlobalContextExporter()
   {
   }

   public void init()
   {
      for (Entry<String, Object> entry : exportedObjects.entrySet())
      {
         OenGlobalContext.get().setObject(entry.getKey(), entry.getValue());
      }
   }
   
   public void destroy()
   {
      // TODO need initlevels first
      //for (Entry<String, Object> entry : exportedObjects.entrySet())
      //{
      //   OenGlobalContext.get().removeObject(entry.getKey());
      //}      
   }
   
   public void setExportedObjects(Map<String, Object> exportedObjects)
   {
      this.exportedObjects.clear();
      this.exportedObjects.putAll(exportedObjects);
   }
}
