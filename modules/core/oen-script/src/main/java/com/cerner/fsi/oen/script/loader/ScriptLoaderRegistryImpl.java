package com.cerner.fsi.oen.script.loader;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ScriptLoaderRegistryImpl implements ScriptLoaderRegistry
{
   private final Map<String, ScriptLoader> scriptLoaders = new ConcurrentHashMap<String, ScriptLoader>();

   public ScriptLoader getScriptLoader(String name)
   {
      return scriptLoaders.get(name);
   }

   public synchronized void setScriptLoaders(Map<String, ScriptLoader> scriptLoaders)
   {
      this.scriptLoaders.clear();
      this.scriptLoaders.putAll(scriptLoaders);
   }

   @Override
   public Collection<ScriptLoader> getAllScriptLoaders()
   {
      return new ArrayList<ScriptLoader>(scriptLoaders.values());
   }
}
