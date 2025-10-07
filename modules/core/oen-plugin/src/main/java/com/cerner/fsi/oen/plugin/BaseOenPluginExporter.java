package com.cerner.fsi.oen.plugin;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;

import com.cerner.fsi.oen.common.util.ClassMapper;

public abstract class BaseOenPluginExporter
{
   protected OenPluginRegistry pluginRegistry;

   protected final Map<Class<? extends OenPluginType>, String> pluginFiles = new HashMap<Class<? extends OenPluginType>, String>();

   private boolean pluginTypesAdded;

   public BaseOenPluginExporter()
   {
   }

   public void export() throws IOException, URISyntaxException
   {
      addPluginTypes(this);

      final Map<String, Class<?>> pluginsMap = new HashMap<String, Class<?>>();

      final String pluginFileLocation = getClass().getPackage().getName().replace(".", "/") + "/";

      for (Entry<Class<? extends OenPluginType>, String> entry : pluginFiles.entrySet())
      {
         URL pluginConfigUrl = getClass().getClassLoader().getResource(pluginFileLocation + entry.getValue());
         Properties plugins = readPluginConfig(pluginConfigUrl);
         if (plugins != null)
         {
            pluginsMap.putAll(ClassMapper.propertiesToMap(plugins, getClass().getClassLoader()));
         }
      }

      pluginRegistry.registerPlugins(pluginsMap, getPluginsUri());
   }

   protected abstract Set<Class<? extends OenPluginType>> getPluginTypes();

   protected abstract URI getPluginsUri() throws URISyntaxException;

   public void unexport() throws URISyntaxException
   {
      // TODO need initlevels first
      //pluginRegistry.unregisterPlugins(getPluginsUri());
   }

   public void setPluginRegistry(OenPluginRegistry pluginRegistry)
   {
      this.pluginRegistry = pluginRegistry;
   }

   public void setPluginPropertiesFiles(Map<Class<? extends OenPluginType>, String> pluginPropertiesFiles)
   {
      this.pluginFiles.putAll(pluginPropertiesFiles);
   }

   private synchronized void addPluginTypes(BaseOenPluginExporter exporter)
   {
      if (pluginTypesAdded)
      {
         return;
      }

      pluginTypesAdded = true;

      for (Class<? extends OenPluginType> type : exporter.getPluginTypes())
      {
         exporter.pluginRegistry.addPluginType(type);
      }
   }

   private static Properties readPluginConfig(URL url) throws IOException
   {
      if (url == null)
      {
         return null;
      }

      Properties properties = new Properties();

      InputStream input = url.openStream();
      properties.load(input);
      input.close();

      return properties;
   }
}
