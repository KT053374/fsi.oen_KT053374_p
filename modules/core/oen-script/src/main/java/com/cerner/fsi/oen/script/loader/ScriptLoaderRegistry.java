package com.cerner.fsi.oen.script.loader;

import java.util.Collection;

public interface ScriptLoaderRegistry
{
   public static final String SCRIPT_LOADER_REGISTRY_NAME = "oenScriptLoaderRegistry";

   ScriptLoader getScriptLoader(String name);

   Collection<ScriptLoader> getAllScriptLoaders();
}
