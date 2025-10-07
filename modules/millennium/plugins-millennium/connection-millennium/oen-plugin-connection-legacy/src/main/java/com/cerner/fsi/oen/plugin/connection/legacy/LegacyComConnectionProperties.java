package com.cerner.fsi.oen.plugin.connection.legacy;

import com.cerner.fsi.oen.model.connection.BaseConnectionProperties;
import com.cerner.fsi.oen.model.connection.PersistentConnectionProperties;
import com.cerner.fsi.oen.plugin.connection.legacy.i18n.OenLegacyConnI18n;

public class LegacyComConnectionProperties extends BaseConnectionProperties implements LegacyComConnectionAdapterDescriptor,
      PersistentConnectionProperties
{
   private static final long serialVersionUID = 4364071039331118224L;

   @PropertyDisplay(i18nClass = OenLegacyConnI18n.class, i18nKey = "oen.connection.properties.legacy.listeneralias.display")
   @PropertyDescription(i18nClass = OenLegacyConnI18n.class, i18nKey = "oen.connection.properties.legacy.listeneralias.description")
   @PropertyRequired(true)
   private String listenerAlias;

   @PropertyDisplay(i18nClass = OenLegacyConnI18n.class, i18nKey = "oen.connection.properties.legacy.persistent_enabled.display")
   @PropertyDescription(i18nClass = OenLegacyConnI18n.class, i18nKey = "oen.connection.properties.legacy.persistent_enabled.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private boolean persistentEnabled = DEFAULT_PERSISTENT_ENABLED;

   public LegacyComConnectionProperties()
   {
   }

   public LegacyComConnectionProperties(String listenerAlias, boolean persistentEnabled, long prepareConnectionTimeout,
         long closeConversationTimeout)
   {
      super(prepareConnectionTimeout, closeConversationTimeout);

      this.listenerAlias = listenerAlias;
      this.persistentEnabled = persistentEnabled;
   }

   public void setListenerAlias(String listenerAlias)
   {
      this.listenerAlias = listenerAlias;
   }

   @Override
   public String getListenerAlias()
   {
      return listenerAlias;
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
   public LegacyComConnectionProperties clone()
   {
      return new LegacyComConnectionProperties(listenerAlias, persistentEnabled, prepareConnectionTimeout, closeConversationTimeout);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + ((listenerAlias == null) ? 0 : listenerAlias.hashCode());
      result = prime * result + (persistentEnabled ? 1231 : 1237);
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
      if (!(obj instanceof LegacyComConnectionProperties))
      {
         return false;
      }
      LegacyComConnectionProperties other = (LegacyComConnectionProperties) obj;
      if (listenerAlias == null)
      {
         if (other.listenerAlias != null)
         {
            return false;
         }
      }
      else if (!listenerAlias.equals(other.listenerAlias))
      {
         return false;
      }
      if (persistentEnabled != other.persistentEnabled)
      {
         return false;
      }
      return true;
   }

   @Override
   public String toString()
   {
      return "LegacyComConnectionProperties [listenerAlias=" + listenerAlias + ", persistentEnabled=" + persistentEnabled
            + ", prepareConnectionTimeout=" + prepareConnectionTimeout + ", closeConversationTimeout=" + closeConversationTimeout
            + "]";
   }

}
