package com.cerner.fsi.oen.script.compiler;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.script.ScriptExecutionException;
import com.cerner.fsi.oen.script.loader.ScriptReference;

public abstract class BaseScript implements Script
{
   protected static final Logger log = LoggerFactory.getLogger(Script.class);

   protected ScriptReference scriptRef;

   public BaseScript(ScriptReference scriptRef)
   {
      this.scriptRef = scriptRef;
   }

   public synchronized void run(Map<String, Object> parameters) throws ScriptExecutionException
   {
      try
      {
         bindObjects(parameters);
         doRun();
      }
      catch (Exception e)
      {
         if (log.isWarnEnabled())
         {
            log.warn("", e);
         }

         throw new ScriptExecutionException(e);
      }
      finally
      {
         unbindObjects(parameters.keySet());
      }
   }

   public synchronized void bindObjects(Map<String, Object> bindObjects)
   {
      for (Entry<String, Object> bindObjectEntry : bindObjects.entrySet())
      {
         bindObject(bindObjectEntry.getKey(), bindObjectEntry.getValue());
      }
   }

   protected abstract void bindObject(String name, Object value);

   public synchronized void unbindObjects(Set<String> bindObjectNames)
   {
      for (String bindObjectName : bindObjectNames)
      {
         unbindObject(bindObjectName);
      }
   }

   protected abstract void unbindObject(String name);

   protected abstract void doRun() throws Exception;

   public ScriptReference getRef()
   {
      return scriptRef;
   }
}
