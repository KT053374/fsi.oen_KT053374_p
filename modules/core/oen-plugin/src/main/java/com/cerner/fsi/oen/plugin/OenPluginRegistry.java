package com.cerner.fsi.oen.plugin;

import java.net.URI;
import java.util.Map;
import java.util.Set;

public interface OenPluginRegistry
{
   void addPluginType(Class<? extends OenPluginType> pluginType);

   void registerPlugins(Map<String, Class<?>> plugins, URI pluginUri);

   void unregisterPlugins(URI pluginsUri);

   Set<Class<? extends OenPluginType>> getAll(Class<? extends OenPluginType> pluginType);

   String get(Class<? extends OenPluginType> pluginType);

   <P extends OenPluginType> Class<? extends P> get(Class<? extends P> expectedClass, String... keyParts);

   boolean isDefined(String... keyParts);

   <P extends OenPluginType> boolean isDefined(Class<? extends P> expectedClass, String... keyParts);

   <P extends OenPluginType> boolean isDefined(Class<? extends P> pluginType);
}
