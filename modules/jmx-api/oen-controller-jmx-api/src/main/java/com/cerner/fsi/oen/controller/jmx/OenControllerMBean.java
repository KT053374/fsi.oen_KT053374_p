package com.cerner.fsi.oen.controller.jmx;

import java.io.IOException;
import java.util.Map;

import javax.management.ObjectName;

import com.cerner.fsi.oen.stats.ComChannelStats;
import com.cerner.fsi.oen.stats.EndpointStats;

public interface OenControllerMBean
{
   void start() throws IOException;

   void stop() throws IOException;

   boolean isStarted();

   void registerComserver(String comserverName, String jmxServiceUrl);

   ComChannelStats[] getAllComChannelStats();

   ComChannelStats[] getAllComChannelStatsForComserver(String comserverName);

   ComChannelStats getComChannelStats(String name);

   EndpointStats[] getAllEndpointStats();

   EndpointStats[] getAllEndpointStatsForComChannel(String comChannelName);

   EndpointStats[] getAllEndpointStatsForComserver(String comserverName);

   EndpointStats getEndpointStats(String name);

   void refreshAllEndpointStats();

   void refreshEndpointStats(String name);

   void refreshAllComChannelStats();

   void refreshComChannelStats(String name);

   void refreshAll();

   ObjectName[] getAllComservers();

   ObjectName getComserver(String name);

   ObjectName getComChannel(String name);

   ObjectName getEndpoint(String name);
   
   ObjectName getStep(String name);

   ObjectName getStep(String stepType, Map<String, String> stepPropertyMap);

   Map<String, String> getDefaultLaunchParameters();

   void createComserver(String comserverName, String jmxServiceUrl, String resourceGroup, String launchParameters);

   void createStep(String stepType, Map<String, String> stepPropertyMap);

   Map<String, String> getScripts(String language, String type);

   String getScript(String name);

   void saveScript(String name, String description, String language, String type, String body);
}
