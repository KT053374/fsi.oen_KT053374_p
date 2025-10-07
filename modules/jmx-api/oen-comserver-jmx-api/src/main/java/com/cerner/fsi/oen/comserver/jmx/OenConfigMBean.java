package com.cerner.fsi.oen.comserver.jmx;

import java.io.IOException;
import java.util.Collection;
import java.util.Map;

import com.cerner.fsi.oen.stats.ConfigType;
import com.cerner.fsi.oen.work.jmx.WorkManagerMBean;

public interface OenConfigMBean extends WorkManagerMBean
{
   void createEndpoint(String name, String protocolType, String connectionType, boolean isSource, boolean isDestination)
         throws IOException;

   void createEndpoint(String name, String protocolType, Map<String, String> protocolProperties, String connectionType,
         Map<String, String> connectionProperties, boolean isSource, boolean isDestination, Map<String, String> endpointProperties)
         throws IOException;

   String createEndpoint(String protocolType, Map<String, String> protocolProperties, String connectionType,
         Map<String, String> connectionProperties, boolean isSource, boolean isDestination, Map<String, String> endpointProperties)
         throws IOException;

   void createComChannel(String name, boolean isAutoStart) throws IOException;

   void createComChannel(String name, String channelType, boolean isAutoStart, String routerType) throws IOException;

   void createComChannel(String name, String channelType, boolean isAutoStart, String routerType,
         Map<String, String> routerProperties, Map<String, String> comChannelProperties) throws IOException;

   String createStep(String stepType) throws IOException;

   String createStep(String stepType, Map<String, String> stepProperties) throws IOException;

   Map<ConfigType, Collection<String>> saveConfig() throws IOException;

   Map<ConfigType, Collection<String>> deleteConfig() throws IOException;

   void takeConfigSnapshot() throws IOException;

   Map<ConfigType, Collection<String>> rollbackConfig() throws IOException;

   void importConfigXML(String configXml) throws IOException;

   String exportConfigXML() throws IOException;

   void applyTemplateXML(String templateInputXml) throws IOException;

   void migrateComChannelToTemplate(String comChannelName, String templateName, boolean overwrite) throws IOException;

   void loadEndpoint(String name) throws IOException;

   void loadComChannel(String name) throws IOException;

   void loadStep(String name) throws IOException;

   void loadWorkPool(String name) throws IOException;
}
