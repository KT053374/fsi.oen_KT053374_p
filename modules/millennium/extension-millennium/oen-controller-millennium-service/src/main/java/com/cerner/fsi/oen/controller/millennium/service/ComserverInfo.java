package com.cerner.fsi.oen.controller.millennium.service;

/**
 * 
 */

import java.util.ArrayList;
import java.util.List;

/**
 * @author SS6485
 */
public class ComserverInfo
{
   private int scpId;
   private int primaryScpId;
   private String name;
   private String currentNode;
   private String resourceGroup;
   private List<ComChannelInfo> channels = new ArrayList<ComChannelInfo>();

   public int getScpId()
   {
      return scpId;
   }

   public void setScpId(int scpId)
   {
      this.scpId = scpId;
   }

   public String getName()
   {
      return name;
   }

   public void setName(String name)
   {
      this.name = name;
   }

   public String getCurrentNode()
   {
      return currentNode;
   }

   public void setCurrentNode(String currentNode)
   {
      this.currentNode = currentNode == null ? "" : currentNode;
   }

   public String getResourceGroup()
   {
      return resourceGroup;
   }

   public void setResourceGroup(String resourceGroup)
   {
      this.resourceGroup = resourceGroup == null ? "" : resourceGroup;
   }

   public int getPrimaryScpId()
   {
      return primaryScpId;
   }

   public void setPrimaryScpId(int primaryScpId)
   {
      this.primaryScpId = primaryScpId;
   }

   public List<ComChannelInfo> getChannels()
   {
      return channels;
   }

   public void setChannels(List<ComChannelInfo> channels)
   {
      this.channels = channels;
   }

   public static class ComChannelInfo
   {
      private String name;
      private long id;
      private String description;
      private String connectionType;
      private String direction;
      private List<EndpointInfo> sourceEndpoints = new ArrayList<ComserverInfo.EndpointInfo>();
      private List<EndpointInfo> destinationEndpoints = new ArrayList<ComserverInfo.EndpointInfo>();

      public String getName()
      {
         return name;
      }

      public void setName(String name)
      {
         this.name = name;
      }

      public long getId()
      {
         return id;
      }

      public void setId(long id)
      {
         this.id = id;
      }

      public String getDescription()
      {
         return description;
      }

      public void setDescription(String description)
      {
         this.description = description == null ? "" : description;
      }

      public String getConnectionType()
      {
         return connectionType;
      }

      public void setConnectionType(String connectionType)
      {
         this.connectionType = connectionType == null ? "" : connectionType;
      }

      public String getDirection()
      {
         return direction;
      }

      public void setDirection(String direction)
      {
         this.direction = direction == null ? "" : direction;
      }

      public List<EndpointInfo> getSourceEndpoints()
      {
         return sourceEndpoints;
      }

      public void addSourceEndpoints(EndpointInfo sourceEndpoint)
      {
         this.sourceEndpoints.add(sourceEndpoint);
      }

      public List<EndpointInfo> getDestinationEndpoints()
      {
         return destinationEndpoints;
      }

      public void addDestinationEndpoints(EndpointInfo destinationEndpoint)
      {
         this.destinationEndpoints.add(destinationEndpoint);
      }
   }

   public static class EndpointInfo
   {
      final private String endpointName;
      final private long endpointId;

      public EndpointInfo(String endpointName, long endpointId)
      {
         super();
         this.endpointName = endpointName;
         this.endpointId = endpointId;
      }

      public String getEndpointName()
      {
         return endpointName;
      }

      public long getEndpointId()
      {
         return endpointId;
      }
   }
}
