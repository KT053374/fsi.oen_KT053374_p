package com.cerner.fsi.oen.plugin.connection.file.poller;

import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemConnectionProperties;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

public class FileSystemPollerConnectionProperties extends BaseFileSystemConnectionProperties implements
      FileSystemPollerConnectionAdapterDescriptor
{
   private static final long serialVersionUID = 3581070816378221543L;

   @PropertyDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.sleeptime.display")
   @PropertyDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.sleeptime.description")
   @PropertyRequired(false)
   private long sleepTime = DEFAULT_SLEEP_TIME;

   @PropertyDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.deleteonclose.display")
   @PropertyDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.deleteonclose.description")
   @PropertyRequired(false)
   private boolean deleteOnClose = DEFAULT_DELETE_ON_CLOSE;

   @PropertyDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.waitforfiles.display")
   @PropertyDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.file_system.waitforfiles.description")
   @PropertyRequired(false)
   @PropertyHidden()
   private boolean waitForFiles = DEFAULT_WAIT_FOR_FILES;

   public FileSystemPollerConnectionProperties()
   {
   }

   public FileSystemPollerConnectionProperties(String filename, long sleepTime, boolean deleteOnClose, boolean waitForFiles,
         boolean saveFilePointer, boolean transactionsEnabled, boolean persistentEnabled, long prepareConnectionTimeout,
         long closeConversationTimeout)
   {
      super(filename, saveFilePointer, transactionsEnabled, persistentEnabled, prepareConnectionTimeout, closeConversationTimeout);

      this.sleepTime = sleepTime;
      this.deleteOnClose = deleteOnClose;
      this.waitForFiles = waitForFiles;
   }

   @Override
   public long getSleepTime()
   {
      return sleepTime;
   }

   public void setSleepTime(long sleepTime)
   {
      this.sleepTime = sleepTime;
   }

   @Override
   public boolean isDeleteOnClose()
   {
      return deleteOnClose;
   }

   public void setDeleteOnClose(boolean deleteOnClose)
   {
      this.deleteOnClose = deleteOnClose;
   }

   @Override
   public boolean isWaitForFiles()
   {
      return waitForFiles;
   }

   public void setWaitForFiles(boolean waitForFiles)
   {
      this.waitForFiles = waitForFiles;
   }

   @Override
   public FileSystemPollerConnectionProperties clone()
   {
      return new FileSystemPollerConnectionProperties(filename, sleepTime, deleteOnClose, waitForFiles, saveFilePointer,
            transactionsEnabled, persistentEnabled, prepareConnectionTimeout, closeConversationTimeout);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + (deleteOnClose ? 1231 : 1237);
      result = prime * result + (int) (sleepTime ^ (sleepTime >>> 32));
      result = prime * result + (waitForFiles ? 1231 : 1237);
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
      if (!(obj instanceof FileSystemPollerConnectionProperties))
      {
         return false;
      }
      FileSystemPollerConnectionProperties other = (FileSystemPollerConnectionProperties) obj;
      if (deleteOnClose != other.deleteOnClose)
      {
         return false;
      }
      if (sleepTime != other.sleepTime)
      {
         return false;
      }
      if (waitForFiles != other.waitForFiles)
      {
         return false;
      }
      return true;
   }

   @Override
   public String toString()
   {
      return "FileSystemPollerConnectionProperties [sleepTime=" + sleepTime + ", deleteOnClose=" + deleteOnClose
            + ", waitForFiles=" + waitForFiles + ", filename=" + filename + ", saveFilePointer=" + saveFilePointer
            + ", transactionsEnabled=" + transactionsEnabled + ", persistentEnabled=" + persistentEnabled
            + ", prepareConnectionTimeout=" + prepareConnectionTimeout + ", closeConversationTimeout=" + closeConversationTimeout
            + "]";
   }

}
