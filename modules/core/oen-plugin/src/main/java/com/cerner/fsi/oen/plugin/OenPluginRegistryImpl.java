package com.cerner.fsi.oen.plugin;

import java.net.URI;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.util.ClassMapper;

public class OenPluginRegistryImpl implements OenPluginRegistry
{
   private final ClassMapper classMapper;

   public OenPluginRegistryImpl(ClassMapper classMapper)
   {
      this.classMapper = classMapper;
   }

   @Override
   public synchronized void addPluginType(Class<? extends OenPluginType> pluginType)
   {
      classMapper.createCategory(pluginType);
   }

   @Override
   public synchronized void registerPlugins(Map<String, Class<?>> plugins, URI pluginsUri)
   {
      classMapper.load(plugins, pluginsUri);
   }

   @Override
   public synchronized void unregisterPlugins(URI pluginsUri)
   {
      classMapper.unload(pluginsUri);
   }

   @Override
   @SuppressWarnings("unchecked")
   public synchronized Set<Class<? extends OenPluginType>> getAll(Class<? extends OenPluginType> pluginType)
   {
      Set<Class<? extends OenPluginType>> plugins = new HashSet<Class<? extends OenPluginType>>(0);

      Map<String, Class<?>> classMappingGroup = classMapper.getGroup(pluginType);
      if (classMappingGroup == null)
      {
         return plugins;
      }

      Collection<Class<?>> classes = classMappingGroup.values();
      for (Class<?> clazz : classes)
      {
         plugins.add((Class<? extends OenPluginType>) clazz);
      }

      return plugins;
   }

   @Override
   public synchronized <P extends OenPluginType> Class<? extends P> get(Class<? extends P> expectedClass, String... keyParts)
   {
      return classMapper.get(expectedClass, keyParts);
   }

   @Override
   public synchronized String get(Class<? extends OenPluginType> pluginType)
   {
      return classMapper.get(pluginType);
   }

   @Override
   public synchronized boolean isDefined(String... keyParts)
   {
      return classMapper.isMapping(keyParts);
   }

   @Override
   public synchronized <P extends OenPluginType> boolean isDefined(Class<? extends P> expectedClass, String... keyParts)
   {
      return classMapper.isMapping(expectedClass, keyParts);
   }

   @Override
   public synchronized <P extends OenPluginType> boolean isDefined(Class<? extends P> pluginType)
   {
      return classMapper.isMapping(pluginType);
   }
}
