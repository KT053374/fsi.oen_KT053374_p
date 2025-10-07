package com.cerner.fsi.oen.plugin.connection.file.poller;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import org.apache.commons.io.filefilter.WildcardFilter;

import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemIterator;
import com.cerner.fsi.oen.plugin.connection.file.CreateFileException;
import com.cerner.fsi.oen.plugin.connection.file.FileContensionException;
import com.cerner.fsi.oen.plugin.connection.file.NoFileException;
import com.cerner.fsi.oen.plugin.connection.file.StartFileNotFoundException;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

public class FileSystemPoller extends BaseFileSystemIterator
{
   private List<File> selectedFiles;

   private ListIterator<File> fileIterator;

   private long sleepTime;

   private boolean waitForFiles;

   private volatile Thread sleepThread;

   public FileSystemPoller(Endpoint endpoint)
   {
      super(endpoint);

      setReadOnly(true);
   }

   @Override
   protected void initStartFile(File startFile) throws StartFileNotFoundException
   {
      if (startFile == null)
      {
         return;
      }

      refresh();

      boolean found = false;

      while (fileIterator.hasNext() && !found)
      {
         File file = fileIterator.next();

         // If the start file matches the absolute path of one of the selected files, move the iterator back one position to make
         // that file the next file.
         if (startFile.equals(file))
         {
            found = true;
            fileIterator.previous();
         }
      }

      if (!found)
      {
         throw new StartFileNotFoundException(OenFileConnI18n.get("oen.connection_adapter.file_system.err.start_file_not_found",
               endpoint.getConnectionAdapter().getName(), startFile), endpoint);
      }
   }

   @Override
   public File nextFile() throws FileContensionException, NoFileException, CreateFileException, InterruptedException
   {
      sleep();

      if (selectedFiles == null)
      {
         refresh();
      }

      File file;
      do
      {
         // No files found yet, so wait for them (or throw an exception -- see method).
         if (selectedFiles.size() == 0)
         {
            waitForFiles();
         }

         // Reset the iterator because some files previously in use may have been released.
         if (!fileIterator.hasNext())
         {
            fileIterator = selectedFiles.listIterator();
         }

         file = fileIterator.next();

         if (!acquireFile(file, false))
         {
            fileIterator.remove();
            file = null;
         }

      } while (file == null);

      // Finished with this file in the set of selected files.
      fileIterator.remove();

      // Finished with this set of selected files.
      if (selectedFiles.size() == 0)
      {
         selectedFiles = null;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenFileConnI18n.get("oen.connection_adapter.file_system.do_connect.is_connected",
               endpoint.getConnectionAdapter().getName(), file.getAbsolutePath()));
      }

      return file;
   }

   private void sleep() throws InterruptedException
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenFileConnI18n.get("oen.connection_adapter.file_system.sleep.sleeping", endpoint.getConnectionAdapter()
               .getName(), sleepTime));
      }

      sleepThread = Thread.currentThread();

      boolean doSleep = sleepTime > 0 && isStarted;
      if (doSleep)
      {
         Thread.sleep(sleepTime);
      }
   }

   private void refresh()
   {
      String[] selectedFilenames = directory.list(new WildcardFilter(name));

      if (selectedFilenames == null || selectedFilenames.length == 0)
      {
         selectedFilenames = new String[0];
      }

      selectedFiles = new ArrayList<File>(selectedFilenames.length);

      for (String sfname : selectedFilenames)
      {
         File sfile = new File(directory.getAbsolutePath() + File.separator + sfname);
         selectedFiles.add(sfile);
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenFileConnI18n.get("oen.connection_adapter.file_system.refresh.selected_files", endpoint.getConnectionAdapter()
               .getName(), selectedFiles));
      }

      fileIterator = selectedFiles.listIterator();
   }

   private void waitForFiles() throws NoFileException, InterruptedException
   {
      if (!waitForFiles)
      {
         throw new NoFileException(OenFileConnI18n.get("oen.connection_adapter.file_system.err.do_connect.no_file",
               endpoint.getConnectionAdapter().getName(), filename), endpoint);
      }

      do
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenFileConnI18n.get("oen.connection_adapter.file_system.err.do_connect.waiting",
                  endpoint.getConnectionAdapter().getName(), filename, sleepTime));
         }

         sleep();
         refresh();

      } while (!fileIterator.hasNext() && isStarted);
   }

   @Override
   public void destroy()
   {
      super.destroy();

      Thread sleepThread = this.sleepThread;
      if (sleepThread != null)
      {
         sleepThread.interrupt();
      }
   }

   public long getSleepTime()
   {
      return sleepTime;
   }

   public void setSleepTime(long sleepTime)
   {
      this.sleepTime = sleepTime;
   }

   public boolean isWaitForFiles()
   {
      return waitForFiles;
   }

   public void setWaitForFiles(boolean waitForFiles)
   {
      this.waitForFiles = waitForFiles;
   }
}
