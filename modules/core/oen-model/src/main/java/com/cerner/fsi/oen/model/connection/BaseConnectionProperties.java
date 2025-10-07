package com.cerner.fsi.oen.model.connection;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

public abstract class BaseConnectionProperties implements ConnectionProperties, Serializable
{
   private static final long serialVersionUID = 2277351812152903537L;

   private static final int NOT_MULTI_CONNECTION_MAX_CONNECTIONS = 1;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.connection.properties.base.prepare_connection_timeout.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.connection.properties.base.prepare_connection_timeout.description")
   @PropertyRequired(false)
   protected long prepareConnectionTimeout = DEFAULT_PREPARE_CONNECTION_TIMEOUT;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.connection.properties.base.close_conversation_timeout.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.connection.properties.base.close_conversation_timeout.description")
   @PropertyRequired(false)
   protected long closeConversationTimeout = DEFAULT_CLOSE_CONVERSATION_TIMEOUT;

   public BaseConnectionProperties()
   {
   }

   public BaseConnectionProperties(long prepareConnectionTimeout, long closeConversationTimeout)
   {
      this.prepareConnectionTimeout = prepareConnectionTimeout;
      this.closeConversationTimeout = closeConversationTimeout;
   }

   public long getPrepareConnectionTimeout()
   {
      return prepareConnectionTimeout;
   }

   public void setPrepareConnectionTimeout(long prepareConnectionTimeout)
   {
      this.prepareConnectionTimeout = prepareConnectionTimeout;
   }

   public long getCloseConversationTimeout()
   {
      return closeConversationTimeout;
   }

   public void setCloseConversationTimeout(long closeConversationTimeout)
   {
      this.closeConversationTimeout = closeConversationTimeout;
   }

   public int getMaxConnections()
   {
      return NOT_MULTI_CONNECTION_MAX_CONNECTIONS;
   }

   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }

   public Set<String> getDirtyProperties(MappingRule... mappingRules)
   {
      return DirtyPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public abstract ConnectionProperties clone();

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + (int) (closeConversationTimeout ^ (closeConversationTimeout >>> 32));
      result = prime * result + (int) (prepareConnectionTimeout ^ (prepareConnectionTimeout >>> 32));
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }
      if (obj == null)
      {
         return false;
      }
      if (!(obj instanceof BaseConnectionProperties))
      {
         return false;
      }
      BaseConnectionProperties other = (BaseConnectionProperties) obj;
      if (closeConversationTimeout != other.closeConversationTimeout)
      {
         return false;
      }
      if (prepareConnectionTimeout != other.prepareConnectionTimeout)
      {
         return false;
      }
      return true;
   }

}