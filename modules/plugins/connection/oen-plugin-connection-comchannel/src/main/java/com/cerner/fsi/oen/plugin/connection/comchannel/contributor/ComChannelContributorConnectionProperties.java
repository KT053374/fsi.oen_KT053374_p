package com.cerner.fsi.oen.plugin.connection.comchannel.contributor;

import com.cerner.fsi.oen.model.comchannel.ComChannelTypeAwareConnectionProperties;
import com.cerner.fsi.oen.model.connection.BaseConnectionProperties;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionProperties;
import com.cerner.fsi.oen.model.connection.PersistentConnectionProperties;
import com.cerner.fsi.oen.queue.i18n.OenQueueI18n;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class ComChannelContributorConnectionProperties extends BaseConnectionProperties implements
      ComChannelContributorConnectionAdapterDescriptor, ComChannelTypeAwareConnectionProperties,
      MultiConnectionConnectionProperties, PersistentConnectionProperties
{
   private static final long serialVersionUID = -7546588720142528726L;

   public static final int DEFAULT_QUOTA = INT_VALUE_UNDEFINED;

   @PropertyDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_contributor.channel_name.display")
   @PropertyDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_contributor.channel_name.description")
   @PropertyRequired(true)
   protected String channelName;

   @PropertyDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_contributor.channel_type.display")
   @PropertyDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_contributor.channel_type.description")
   @PropertyRequired(true)
   protected String channelType;

   @PropertyDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_contributor.quota.display")
   @PropertyDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_contributor.quota.description")
   @PropertyRequired(false)
   protected int quota = DEFAULT_QUOTA;

   @PropertyDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.max_connections.display")
   @PropertyDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.max_connections.description")
   @PropertyRequired(false)
   protected int maxConnections = DEFAULT_MAX_CONNECTIONS;

   @PropertyDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_contributor.persistent_enabled.display")
   @PropertyDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_contributor.persistent_enabled.description")
   @PropertyRequired(false)
   protected boolean persistentEnabled = DEFAULT_PERSISTENT_ENABLED;

   public ComChannelContributorConnectionProperties()
   {
   }

   public ComChannelContributorConnectionProperties(String channelName, String channelType, int quota, int maxConnections,
         boolean persistentEnabled, long prepareConnectionTimeout, long closeConversationTimeout)
   {
      super(prepareConnectionTimeout, closeConversationTimeout);

      this.channelName = channelName;
      this.channelType = channelType;
      this.quota = quota;
      this.maxConnections = maxConnections;
      this.persistentEnabled = persistentEnabled;
   }

   @Override
   public String getChannelName()
   {
      return channelName;
   }

   public void setChannelName(String channelName)
   {
      this.channelName = channelName;
   }

   @Override
   public String getChannelType()
   {
      return channelType;
   }

   public void setChannelType(String channelType)
   {
      this.channelType = channelType;
   }

   @Override
   public int getQuota()
   {
      return quota;
   }

   public void setQuota(int quota)
   {
      this.quota = quota;
   }

   @Override
   public int getMaxConnections()
   {
      return maxConnections;
   }

   @Override
   public void setMaxConnections(int maxConnections)
   {
      this.maxConnections = maxConnections;
   }

   @Override
   public boolean isPersistentEnabled()
   {
      return persistentEnabled;
   }

   @Override
   public void setPersistentEnabled(boolean persistentEnabled)
   {
      this.persistentEnabled = persistentEnabled;
   }

   @Override
   public ConnectionProperties clone()
   {
      return new ComChannelContributorConnectionProperties(channelName, channelType, quota, maxConnections, persistentEnabled,
            prepareConnectionTimeout, closeConversationTimeout);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + ((channelName == null) ? 0 : channelName.hashCode());
      result = prime * result + ((channelType == null) ? 0 : channelType.hashCode());
      result = prime * result + maxConnections;
      result = prime * result + (persistentEnabled ? 1231 : 1237);
      result = prime * result + quota;
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }
      if (!super.equals(obj))
      {
         return false;
      }
      if (!(obj instanceof ComChannelContributorConnectionProperties))
      {
         return false;
      }
      ComChannelContributorConnectionProperties other = (ComChannelContributorConnectionProperties) obj;
      if (channelName == null)
      {
         if (other.channelName != null)
         {
            return false;
         }
      }
      else if (!channelName.equals(other.channelName))
      {
         return false;
      }
      if (channelType == null)
      {
         if (other.channelType != null)
         {
            return false;
         }
      }
      else if (!channelType.equals(other.channelType))
      {
         return false;
      }
      if (maxConnections != other.maxConnections)
      {
         return false;
      }
      if (persistentEnabled != other.persistentEnabled)
      {
         return false;
      }
      if (quota != other.quota)
      {
         return false;
      }
      return true;
   }

   @Override
   public String toString()
   {
      return "ComChannelContributorConnectionProperties [channelName=" + channelName + ", channelType=" + channelType + ", quota="
            + quota + ", maxConnections=" + maxConnections + ", persistentEnabled=" + persistentEnabled
            + ", prepareConnectionTimeout=" + prepareConnectionTimeout + ", closeConversationTimeout=" + closeConversationTimeout
            + "]";
   }

}
