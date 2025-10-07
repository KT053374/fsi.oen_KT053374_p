package com.cerner.fsi.oen.facade;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.cerner.fsi.oen.common.state.Nameable;

public class ServerFacadeDefinition implements Nameable
{
   private Map<String, String> launchParameters;

   private String name;

   private int serverInstance;

   private final List<ChannelFacadeDefinition> comChannelDefinitions = new LinkedList<ChannelFacadeDefinition>();

   public ServerFacadeDefinition()
   {
   }

   public List<ChannelFacadeDefinition> getComChannelDefinitions()
   {
      return comChannelDefinitions;
   }

   public Map<String, String> getLaunchParameters()
   {
      return launchParameters;
   }

   public void setLaunchParameters(Map<String, String> launchParameters)
   {
      this.launchParameters = launchParameters;
   }

   @Override
   public String getName()
   {
      return name;
   }

   public void setName(String name)
   {
      this.name = name;
   }

   public int getServerInstance()
   {
      return serverInstance;
   }

   public void setServerInstance(int serverInstance)
   {
      this.serverInstance = serverInstance;
   }

   public static class ChannelFacadeDefinition
   {
      private final String name;

      private final String channelType;

      private final String template;

      public ChannelFacadeDefinition(String name, String channelType, String template)
      {
         this.name = name;
         this.channelType = channelType;
         this.template = template;
      }

      public String getName()
      {
         return name;
      }

      public String getChannelType()
      {
         return channelType;
      }

      public String getTemplate()
      {
         return template;
      }
   }
}
