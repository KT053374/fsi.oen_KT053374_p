package com.cerner.fsi.oen.plugin.connection.file;

import com.cerner.fsi.oen.model.connection.BaseConnectionProperties;
import com.cerner.fsi.oen.model.connection.PersistentConnectionProperties;
import com.cerner.fsi.oen.model.connection.TransactionalConnectionProperties;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

public abstract class BaseFileSystemConnectionProperties extends BaseConnectionProperties implements
      TransactionalConnectionProperties, PersistentConnectionProperties, BaseFileSystemConnectionAdapterDescriptor
{
   private static final long serialVersionUID = 3581070816378221543L;

   @PropertyDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.filename.display")
   @PropertyDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.filename.description")
   @PropertyRequired(true)
   protected String filename;

   @PropertyDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.savefilepointer.display")
   @PropertyDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.savefilepointer.description")
   @PropertyRequired(false)
   protected boolean saveFilePointer = DEFAULT_SAVE_FILE_POINTER;

   @PropertyDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.transactions_enabled.display")
   @PropertyDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.transactions_enabled.description")
   @PropertyRequired(false)
   protected boolean transactionsEnabled = DEFAULT_TRANSACTIONS_ENABLED;

   @PropertyDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.persistent_enabled.display")
   @PropertyDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.persistent_enabled.description")
   @PropertyRequired(false)
   protected boolean persistentEnabled = DEFAULT_PERSISTENT_ENABLED;

   public BaseFileSystemConnectionProperties()
   {
   }

   public BaseFileSystemConnectionProperties(String filename, boolean saveFilePointer, boolean transactionsEnabled,
         boolean persistentEnabled, long prepareConnectionTimeout, long closeConversationTimeout)
   {
      super(prepareConnectionTimeout, closeConversationTimeout);

      this.filename = filename;
      this.saveFilePointer = saveFilePointer;
      this.transactionsEnabled = transactionsEnabled;
      this.persistentEnabled = persistentEnabled;
   }

   @Override
   public String getFilename()
   {
      return filename;
   }

   public void setFilename(String filename)
   {
      this.filename = filename;
   }

   @Override
   public boolean isSaveFilePointer()
   {
      return saveFilePointer;
   }

   public void setSaveFilePointer(boolean saveFilePointer)
   {
      this.saveFilePointer = saveFilePointer;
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
   public abstract BaseFileSystemConnectionProperties clone();

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + ((filename == null) ? 0 : filename.hashCode());
      result = prime * result + (persistentEnabled ? 1231 : 1237);
      result = prime * result + (saveFilePointer ? 1231 : 1237);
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
      if (!(obj instanceof BaseFileSystemConnectionProperties))
      {
         return false;
      }
      BaseFileSystemConnectionProperties other = (BaseFileSystemConnectionProperties) obj;
      if (filename == null)
      {
         if (other.filename != null)
         {
            return false;
         }
      }
      else if (!filename.equals(other.filename))
      {
         return false;
      }
      if (persistentEnabled != other.persistentEnabled)
      {
         return false;
      }
      if (saveFilePointer != other.saveFilePointer)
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
      return "BaseFileSystemConnectionProperties [filename=" + filename + ", saveFilePointer=" + saveFilePointer
            + ", transactionsEnabled=" + transactionsEnabled + ", persistentEnabled=" + persistentEnabled
            + ", prepareConnectionTimeout=" + prepareConnectionTimeout + ", closeConversationTimeout=" + closeConversationTimeout
            + "]";
   }

}
