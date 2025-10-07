package com.cerner.fsi.oen.plugin.connection.file.writer;

import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemConnectionProperties;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

public class FileSystemWriterConnectionProperties extends BaseFileSystemConnectionProperties implements
      FileSystemWriterConnectionAdapterDescriptor
{
   private static final long serialVersionUID = 3581070816378221543L;

   @PropertyDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.createonnonexistence.display")
   @PropertyDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.createonnonexistence.description")
   @PropertyRequired(false)
   @PropertyHidden()
   private boolean createOnNonexistence = DEFAULT_CREATE_ON_NONEXISTENCE;

   @PropertyDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.append.display")
   @PropertyDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.append.description")
   @PropertyRequired(false)
   @PropertyHidden()
   private boolean append = DEFAULT_APPEND;

   @PropertyDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.ignorefilecontension.display")
   @PropertyDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.ignorefilecontension.description")
   @PropertyRequired(false)
   @PropertyHidden()
   private boolean ignoreFileContension = DEFAULT_IGNORE_FILE_CONTENSION;

   public FileSystemWriterConnectionProperties()
   {
   }

   public FileSystemWriterConnectionProperties(String filename, boolean createOnNonexistence, boolean ignoreFileContension,
         boolean append, boolean saveFilePointer, boolean transactionsEnabled, boolean persistentEnabled,
         long prepareConnectionTimeout, long closeConversationTimeout)
   {
      super(filename, saveFilePointer, transactionsEnabled, persistentEnabled, prepareConnectionTimeout, closeConversationTimeout);

      this.createOnNonexistence = createOnNonexistence;
      this.append = append;
      this.ignoreFileContension = ignoreFileContension;
   }

   @Override
   public boolean isCreateOnNonexistence()
   {
      return createOnNonexistence;
   }

   public void setCreateOnNonexistence(boolean createOnNonexistence)
   {
      this.createOnNonexistence = createOnNonexistence;
   }

   @Override
   public boolean isAppend()
   {
      return append;
   }

   public void setAppend(boolean isAppend)
   {
      this.append = isAppend;
   }

   @Override
   public boolean isIgnoreFileContension()
   {
      return ignoreFileContension;
   }

   public void setIgnoreFileContension(boolean ignoreFileContension)
   {
      this.ignoreFileContension = ignoreFileContension;
   }

   @Override
   public FileSystemWriterConnectionProperties clone()
   {
      return new FileSystemWriterConnectionProperties(filename, createOnNonexistence, ignoreFileContension, append,
            saveFilePointer, transactionsEnabled, persistentEnabled, prepareConnectionTimeout, closeConversationTimeout);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + (append ? 1231 : 1237);
      result = prime * result + (createOnNonexistence ? 1231 : 1237);
      result = prime * result + (ignoreFileContension ? 1231 : 1237);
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
      if (!(obj instanceof FileSystemWriterConnectionProperties))
      {
         return false;
      }
      FileSystemWriterConnectionProperties other = (FileSystemWriterConnectionProperties) obj;
      if (append != other.append)
      {
         return false;
      }
      if (createOnNonexistence != other.createOnNonexistence)
      {
         return false;
      }
      if (ignoreFileContension != other.ignoreFileContension)
      {
         return false;
      }
      return true;
   }

   @Override
   public String toString()
   {
      return "FileSystemWriterConnectionProperties [createOnNonexistence=" + createOnNonexistence + ", append=" + append
            + ", ignoreFileContension=" + ignoreFileContension + ", filename=" + filename + ", saveFilePointer=" + saveFilePointer
            + ", transactionsEnabled=" + transactionsEnabled + ", persistentEnabled=" + persistentEnabled
            + ", prepareConnectionTimeout=" + prepareConnectionTimeout + ", closeConversationTimeout=" + closeConversationTimeout
            + "]";
   }

}
