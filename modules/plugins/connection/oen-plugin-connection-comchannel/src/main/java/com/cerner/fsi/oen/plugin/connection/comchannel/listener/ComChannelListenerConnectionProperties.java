/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.connection.comchannel.listener;

import java.util.zip.Deflater;

import com.cerner.fsi.oen.common.util.CompressionAssistant;
import com.cerner.fsi.oen.model.comchannel.ComChannelListenerAliasAwareConnectionProperties;
import com.cerner.fsi.oen.model.connection.BaseConnectionProperties;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionProperties;
import com.cerner.fsi.oen.model.connection.PersistentConnectionProperties;
import com.cerner.fsi.oen.model.connection.TransactionalConnectionProperties;
import com.cerner.fsi.oen.queue.i18n.OenQueueI18n;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class ComChannelListenerConnectionProperties extends BaseConnectionProperties implements
      MultiConnectionConnectionProperties, TransactionalConnectionProperties, PersistentConnectionProperties,
      ComChannelListenerAliasAwareConnectionProperties, ComChannelListenerConnectionAdapterDescriptor
{
   private static final long serialVersionUID = -7803916947482322719L;

   @PropertyHidden()
   protected String listenerAlias;

   @PropertyDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.compression_enabled.display")
   @PropertyDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.compression_enabled.description")
   @PropertyRequired(false)
   @PropertyHidden()
   protected boolean compressionEnabled = true;

   @PropertyDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.compression_chunk_size.display")
   @PropertyDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.compression_chunk_size.description")
   @PropertyRequired(false)
   @PropertyHidden()
   protected int compressionChunkSize = CompressionAssistant.DEFAULT_MAX_CHUNK_SIZE;

   @PropertyDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.compression_level.display")
   @PropertyDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.compression_level.description")
   @PropertyRequired(false)
   @PropertyHidden()
   protected int compressionLevel = Deflater.BEST_COMPRESSION;

   @PropertyDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.max_connections.display")
   @PropertyDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.max_connections.description")
   @PropertyRequired(false)
   protected int maxConnections;

   @PropertyDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.transactions_enabled.display")
   @PropertyDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.transactions_enabled.description")
   @PropertyRequired(false)
   protected boolean transactionsEnabled = true;

   @PropertyDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.persistent_enabled.display")
   @PropertyDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.connection.properties.comchannel_listener.persistent_enabled.description")
   @PropertyRequired(false)
   protected boolean persistentEnabled = true;

   public ComChannelListenerConnectionProperties()
   {
   }

   public ComChannelListenerConnectionProperties(String listenerAlias, boolean compressionEnabled, int compressionChunkSize,
         int compressionLevel, int maxConnections, boolean transactionsEnabled, boolean persistentEnabled,
         long prepareConnectionTimeout, long closeConversationTimeout)
   {
      super(prepareConnectionTimeout, closeConversationTimeout);
      this.listenerAlias = listenerAlias;
      this.compressionEnabled = compressionEnabled;
      this.compressionChunkSize = compressionChunkSize;
      this.compressionLevel = compressionLevel;
      this.maxConnections = maxConnections;
      this.transactionsEnabled = transactionsEnabled;
      this.persistentEnabled = persistentEnabled;
   }

   @Override
   public String getListenerAlias()
   {
      return listenerAlias;
   }

   @Override
   public void setListenerAlias(String listenerAlias)
   {
      this.listenerAlias = listenerAlias;
   }

   @Override
   public boolean isCompressionEnabled()
   {
      return compressionEnabled;
   }

   public void setCompressionEnabled(boolean compressionEnabled)
   {
      this.compressionEnabled = compressionEnabled;
   }

   @Override
   public int getCompressionChunkSize()
   {
      return compressionChunkSize;
   }

   public void setCompressionChunkSize(int compressionChunkSize)
   {
      this.compressionChunkSize = compressionChunkSize;
   }

   @Override
   public int getCompressionLevel()
   {
      return compressionLevel;
   }

   public void setCompressionLevel(int compressionLevel)
   {
      this.compressionLevel = compressionLevel;
   }

   @Override
   public int getMaxConnections()
   {
       return (maxConnections > 16 || maxConnections == -1) ? maxConnections : 16;
   }

   @Override
   public void setMaxConnections(int maxConnections)
   {
      this.maxConnections = maxConnections;
   }

   @Override
   public boolean isTransactionsEnabled()
   {
      return transactionsEnabled;
   }

   @Override
   public void setTransactionsEnabled(boolean transactionsEnabled)
   {
      this.transactionsEnabled = transactionsEnabled;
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
      return new ComChannelListenerConnectionProperties(listenerAlias, compressionEnabled, compressionChunkSize, compressionLevel,
            maxConnections, transactionsEnabled, persistentEnabled, prepareConnectionTimeout, closeConversationTimeout);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + ((listenerAlias == null) ? 0 : listenerAlias.hashCode());
      result = prime * result + compressionChunkSize;
      result = prime * result + (compressionEnabled ? 1231 : 1237);
      result = prime * result + compressionLevel;
      result = prime * result + maxConnections;
      result = prime * result + (persistentEnabled ? 1231 : 1237);
      result = prime * result + (transactionsEnabled ? 1231 : 1237);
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
      if (!(obj instanceof ComChannelListenerConnectionProperties))
      {
         return false;
      }
      ComChannelListenerConnectionProperties other = (ComChannelListenerConnectionProperties) obj;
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
      if (compressionChunkSize != other.compressionChunkSize)
      {
         return false;
      }
      if (compressionEnabled != other.compressionEnabled)
      {
         return false;
      }
      if (compressionLevel != other.compressionLevel)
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
      if (transactionsEnabled != other.transactionsEnabled)
      {
         return false;
      }
      return true;
   }

   @Override
   public String toString()
   {
      return "ComChannelListenerConnectionProperties [listenerAlias=" + listenerAlias + ", compressionEnabled="
            + compressionEnabled + ", compressionChunkSize=" + compressionChunkSize + ", compressionLevel=" + compressionLevel
            + ", maxConnections=" + maxConnections + ", transactionsEnabled=" + transactionsEnabled + ", persistentEnabled="
            + persistentEnabled + ", prepareConnectionTimeout=" + prepareConnectionTimeout + ", closeConversationTimeout="
            + closeConversationTimeout + "]";
   }

}
