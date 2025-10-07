package com.cerner.fsi.oen.model.plugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.template.OenTemplate;
import com.cerner.fsi.oen.plugin.BaseOenPluginExporter;
import com.cerner.fsi.oen.plugin.OenPluginType;

public abstract class BaseOenModelPluginExporter extends BaseOenPluginExporter
{
   private static final Map<Class<? extends OenPluginType>, String> defaultPluginPropertiesFiles;

   public static final Set<Class<? extends OenPluginType>> DEFAULT_PLUGIN_TYPES;

   private static final String DEFAULT_CONNECTION_PLUGIN_FILE = "oen-plugin-connection.ini";

   private static final String DEFAULT_STEP_PLUGIN_FILE = "oen-plugin-step.ini";

   private static final String DEFAULT_PROTOCOL_PLUGIN_FILE = "oen-plugin-protocol.ini";

   private static final String DEFAULT_ROUTER_PLUGIN_FILE = "oen-plugin-router.ini";

   private static final String DEFAULT_EVENT_PLUGIN_FILE = "oen-plugin-event.ini";

   private static final String DEFAULT_TEMPLATE_PLUGIN_FILE = "oen-plugin-template.ini";

   public BaseOenModelPluginExporter()
   {
      pluginFiles.putAll(defaultPluginPropertiesFiles);
   }

   protected Set<Class<? extends OenPluginType>> getPluginTypes()
   {
      return DEFAULT_PLUGIN_TYPES;
   }

   static
   {
      defaultPluginPropertiesFiles = new HashMap<Class<? extends OenPluginType>, String>(6);
      defaultPluginPropertiesFiles.put(ConnectionAdapter.class, DEFAULT_CONNECTION_PLUGIN_FILE);
      defaultPluginPropertiesFiles.put(Step.class, DEFAULT_STEP_PLUGIN_FILE);
      defaultPluginPropertiesFiles.put(Protocol.class, DEFAULT_PROTOCOL_PLUGIN_FILE);
      defaultPluginPropertiesFiles.put(Router.class, DEFAULT_ROUTER_PLUGIN_FILE);
      defaultPluginPropertiesFiles.put(OpenEngineEvent.class, DEFAULT_EVENT_PLUGIN_FILE);
      defaultPluginPropertiesFiles.put(OenTemplate.class, DEFAULT_TEMPLATE_PLUGIN_FILE);

      DEFAULT_PLUGIN_TYPES = defaultPluginPropertiesFiles.keySet();
   }
}
