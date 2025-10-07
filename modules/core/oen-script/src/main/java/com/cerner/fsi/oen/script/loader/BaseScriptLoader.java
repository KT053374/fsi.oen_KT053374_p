package com.cerner.fsi.oen.script.loader;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.script.BaseScriptExecutionEnvironment;
import com.cerner.fsi.oen.script.compiler.Script;
import com.cerner.fsi.oen.script.compiler.ScriptCompilationException;
import com.cerner.fsi.oen.script.compiler.ScriptCompiler;
import com.cerner.fsi.oen.script.i18n.OenScriptI18n;
import com.cerner.fsi.oen.script.shell.ScriptShell;

public abstract class BaseScriptLoader extends BaseScriptExecutionEnvironment implements ScriptLoader
{
   protected static final Logger log = LoggerFactory.getLogger(ScriptLoader.class);

   private final Map<ScriptCacheKey, Script> scriptCache = new HashMap<ScriptCacheKey, Script>();

   private ScriptCompiler scriptCompiler;

   private boolean enableFind;

   public BaseScriptLoader()
   {
   }

   public Script loadScript(String scriptName) throws ScriptLoadingException, ScriptCompilationException
   {
      return _loadScript(new ScriptReference(scriptName), null);
   }

   public Script loadScript(ScriptReference scriptRef) throws ScriptLoadingException, ScriptCompilationException
   {
      return _loadScript(scriptRef, null);
   }

   public Script loadScript(String scriptName, ClassLoader classLoader) throws ScriptLoadingException, ScriptCompilationException
   {
      return _loadScript(new ScriptReference(scriptName), classLoader);
   }

   public Script loadScript(ScriptReference scriptRef, ClassLoader classLoader) throws ScriptLoadingException,
         ScriptCompilationException
   {
      return _loadScript(scriptRef, classLoader);
   }

   @Override
   public ScriptReference[] findScripts(String[] context) throws ScriptLoadingException
   {
      return findScripts(context, null);
   }

   @Override
   public ScriptReference[] findScripts(String[] context, ClassLoader classLoader) throws ScriptLoadingException
   {
      if (!isEnableFind())
      {
         return new ScriptReference[0];
      }

      ScriptReference[] scriptRefs = doFindScripts(context);
      if (scriptRefs == null)
      {
         return new ScriptReference[0];
      }

      return scriptRefs;
   }

   private synchronized Script _loadScript(ScriptReference scriptRef, ClassLoader classLoader) throws ScriptLoadingException,
         ScriptCompilationException
   {
      ScriptCacheKey scriptCacheKey = new ScriptCacheKey(scriptRef);

      Script script = scriptCache.get(scriptCacheKey);
      if (script != null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenScriptI18n.get("oen.script.loader.retrieved_from_cache", scriptRef.scriptName,
                  Arrays.toString(scriptRef.context)));
         }

         return script;
      }

      String scriptData;
      try
      {
         scriptData = doLoadScript(scriptRef);
      }
      catch (Exception e)
      {
         throw new ScriptLoadingException(OenScriptI18n.get("oen.script.loader.err.load_error", scriptRef.scriptName,
               Arrays.toString(scriptRef.context), scriptRef.scriptPath), e);
      }

      if (scriptData == null)
      {
         throw new ScriptLoadingException(OenScriptI18n.get("oen.script.loader.err.not_found", scriptRef.scriptName,
               Arrays.toString(scriptRef.context), scriptRef.scriptPath));
      }

      scriptCompiler.setClassLoader(classLoader);
      try
      {
         script = scriptCompiler.compileScript(scriptRef, scriptData);
      }
      finally
      {
         scriptCompiler.setClassLoader(null);
      }

      script.bindObjects(environmentObjects);

      scriptCache.put(scriptCacheKey, script);

      return script;
   }

   public ScriptShell getScriptShell()
   {
      return getScriptShell(null);
   }

   public ScriptShell getScriptShell(ClassLoader classLoader)
   {
      scriptCompiler.setClassLoader(classLoader);
      try
      {
         ScriptShell scriptShell = scriptCompiler.createShell();
         scriptShell.setEnvironmentObjects(environmentObjects);

         return scriptShell;
      }
      finally
      {
         scriptCompiler.setClassLoader(null);
      }
   }

   protected abstract ScriptReference[] doFindScripts(String[] context) throws ScriptLoadingException;

   protected abstract String doLoadScript(ScriptReference scriptRef) throws IOException;

   public synchronized boolean isCached(String scriptName)
   {
      if (scriptName == null)
      {
         return false;
      }

      for (Map.Entry<ScriptCacheKey, Script> scriptCacheEntry : scriptCache.entrySet())
      {
         ScriptCacheKey scriptCacheKey = scriptCacheEntry.getKey();
         if (scriptName.equals(scriptCacheKey.scriptName))
         {
            return true;
         }
      }

      return false;
   }

   public synchronized boolean isCached(ScriptReference scriptRef)
   {
      return scriptCache.containsKey(new ScriptCacheKey(scriptRef));
   }

   public synchronized void clear()
   {
      super.clear();
      scriptCache.clear();
   }

   @Override
   public synchronized void clear(String[] context)
   {
      List<ScriptCacheKey> clearScripts = new LinkedList<ScriptCacheKey>();
      SCRIPT: for (Map.Entry<ScriptCacheKey, Script> scriptCacheEntry : scriptCache.entrySet())
      {
         ScriptCacheKey scriptCacheKey = scriptCacheEntry.getKey();

         String[] cacheContext = scriptCacheKey.context;
         if (cacheContext == null || context.length > cacheContext.length)
         {
            continue;
         }

         for (int i = 0, len = context.length; i < len; i++)
         {
            if (!(context[i] == null || context[i].equals(cacheContext[i])))
            {
               continue SCRIPT;
            }
         }

         clearScripts.add(scriptCacheKey);
      }

      scriptCache.keySet().removeAll(clearScripts);
   }

   public boolean isEnableFind()
   {
      return enableFind;
   }

   public void setEnableFind(boolean enableFind)
   {
      this.enableFind = enableFind;
   }

   public void setScriptCompiler(ScriptCompiler scriptCompiler)
   {
      this.scriptCompiler = scriptCompiler;
   }

   private static class ScriptCacheKey
   {
      final String[] context;

      final String scriptName;

      ScriptCacheKey(ScriptReference scriptRef)
      {
         this.context = scriptRef.context;
         this.scriptName = scriptRef.scriptName;
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = 1;
         result = prime * result + Arrays.hashCode(context);
         result = prime * result + ((scriptName == null) ? 0 : scriptName.hashCode());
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
         ScriptCacheKey other = (ScriptCacheKey) obj;
         if (!Arrays.equals(context, other.context))
            return false;
         if (scriptName == null)
         {
            if (other.scriptName != null)
               return false;
         }
         else if (!scriptName.equals(other.scriptName))
            return false;
         return true;
      }

   }
}
