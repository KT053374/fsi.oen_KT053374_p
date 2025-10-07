package com.cerner.fsi.oen.model.comchannel;

import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DirtyProperties;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

public class ComChannelPropertiesImpl implements ComChannelProperties, DescribedProperties, DirtyProperties, Cloneable
{
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.comchannel.properties.max_waiting_messages.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.comchannel.properties.max_waiting_messages.description")
   @PropertyRequired(false)
   private int maxWaitingMessages = DEFAULT_MAX_WAITING_MESSAGES;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.comchannel.properties.max_active_messages.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.comchannel.properties.max_active_messages.description")
   @PropertyRequired(false)
   @PropertyOverridable()
   private int maxActiveMessages = DEFAULT_MAX_ACTIVE_MESSAGES;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.comchannel.properties.transaction_timeout.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.comchannel.properties.transaction_timeout.description")
   @PropertyRequired(false)
   private long transactionTimeout = DEFAULT_TRANSACTION_TIMEOUT;
   
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.comchannel.properties.enableMessageThrottle.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.comchannel.properties.enableMessageThrottle.description")
   @PropertyRequired(false)
   private boolean enableMessageThrottle = DEFAULT_ENABLE_MESSAGE_THROTTLE;

   public ComChannelPropertiesImpl()
   {
   }

   public ComChannelPropertiesImpl(int maxWaitingMessages, int maxActiveMessages, long transactionTimeout, boolean enableMessageThrottle)
   {
      this.maxWaitingMessages = maxWaitingMessages;
      this.maxActiveMessages = maxActiveMessages;
      this.transactionTimeout = transactionTimeout;
      this.enableMessageThrottle = enableMessageThrottle;
   }

   @Override
   public int getMaxWaitingMessages()
   {
      return maxWaitingMessages;
   }

   @Override
   public void setMaxWaitingMessages(int maxWaitingMessages)
   {
      this.maxWaitingMessages = maxWaitingMessages;
   }

   @Override
   public int getMaxActiveMessages()
   {
      return maxActiveMessages;
   }

   @Override
   public void setMaxActiveMessages(int maxActiveMessages)
   {
      this.maxActiveMessages = maxActiveMessages;
   }

   @Override
   public long getTransactionTimeout()
   {
      return transactionTimeout;
   }

   @Override
   public void setTransactionTimeout(long transactionTimeout)
   {
      this.transactionTimeout = transactionTimeout;
   }
   
   @Override
   public boolean isEnableMessageThrottle()
   {
      return enableMessageThrottle;
   }

   @Override
   public void setEnableMessageThrottle(boolean enableMessageThrottle)
   {
      this.enableMessageThrottle = enableMessageThrottle;
   }

   @Override
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public Set<String> getDirtyProperties(MappingRule... mappingRules)
   {
      return DirtyPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public ComChannelProperties clone()
   {
      return new ComChannelPropertiesImpl(maxWaitingMessages, maxActiveMessages, transactionTimeout, enableMessageThrottle);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + maxActiveMessages;
      result = prime * result + maxWaitingMessages;
      result = prime * result + (int) (transactionTimeout ^ (transactionTimeout >>> 32));
      result = prime * result + (enableMessageThrottle ? 1 : 0);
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
      if (!(obj instanceof ComChannelPropertiesImpl))
      {
         return false;
      }
      ComChannelPropertiesImpl other = (ComChannelPropertiesImpl) obj;
      if (maxActiveMessages != other.maxActiveMessages)
      {
         return false;
      }
      if (maxWaitingMessages != other.maxWaitingMessages)
      {
         return false;
      }
      if (transactionTimeout != other.transactionTimeout)
      {
         return false;
      }
      if (enableMessageThrottle != other.enableMessageThrottle)
      {
         return false;
      }
      return true;
   }

   @Override
   public String toString()
   {
      return "ComChannelProperties [maxWaitingMessages=" + maxWaitingMessages + ", maxActiveMessages=" + maxActiveMessages
            + ", transactionTimeout=" + transactionTimeout + ", enableMessageThrottle=" + enableMessageThrottle +"]";
   }

}
