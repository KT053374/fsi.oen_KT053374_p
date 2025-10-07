package com.cerner.fsi.oen.plugin.connection.file;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.state.NameableUtils;
import com.cerner.fsi.oen.common.util.UrlUtils;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

public abstract class BaseFileSystemIterator implements FileSystemIterator
{
   protected static final Logger log = LoggerFactory.getLogger(FileSystemIterator.class);

   protected static final Map<File, UseEntry> inUse;

   static
   {
      inUse = new HashMap<File, UseEntry>();
   }

   protected final Endpoint endpoint;

   protected String filename;

   protected File directory;

   protected String path;

   protected String name;

   private boolean ignoreFileContension;

   private boolean readOnly;

   private boolean useMemoryBasedFileSystem;

   private File startFile;

   protected boolean isStarted;

   public BaseFileSystemIterator(Endpoint endpoint)
   {
      this.endpoint = endpoint;
   }

   @Override
   public void init() throws StartFileNotFoundException
   {
      path = FilenameUtils.getFullPath(filename);

      if (log.isDebugEnabled())
      {
         log.debug(OenFileConnI18n.get("oen.connection_adapter.file_system.path", endpoint.getConnectionAdapter().getName(), path));
      }

      if (useMemoryBasedFileSystem)
      {
         directory = UrlUtils.localUrltoFile(getClass().getResource(path));
      }
      else
      {
         directory = new File(path);
      }

      name = FilenameUtils.getName(filename);

      if (log.isDebugEnabled())
      {
         log.debug(OenFileConnI18n.get("oen.connection_adapter.file_system.name", endpoint.getConnectionAdapter().getName(), name));
      }

      initStartFile(startFile);

      isStarted = true;
   }

   protected abstract void initStartFile(File startFile) throws StartFileNotFoundException;

   @Override
   public void destroy()
   {
      isStarted = false;
   }

   protected boolean acquireFile(File file, boolean create) throws FileContensionException, CreateFileException,
         InterruptedException
   {
      boolean acquired = false;
      boolean waitForUse;
      do
      {
         waitForUse = false;
         UseEntry useEntry;

         try
         {
            synchronized (inUse)
            {
               if (log.isTraceEnabled())
               {
                  log.trace(OenFileConnI18n.get("oen.connection_adapter.file_system.in_file_use_lock",
                        endpoint.getConnectionAdapter().getName()));
               }

               if (!file.exists())
               {
                  if (!create)
                  {
                     return false;
                  }

                  try
                  {
                     file.createNewFile();
                  }
                  catch (IOException e)
                  {
                     throw new CreateFileException(e, endpoint);
                  }
               }

               useEntry = inUse.get(file);

               if (log.isTraceEnabled())
               {
                  log.trace("[useEntry = " + useEntry + "]");
               }

               // This endpoint can use the file only if it is currently unused (no entry or no endpoints), if the file is only in
               // use by read-only endpoints (entry marked read-only), or if this endpoint is read-only (entry marked either
               // read-only or not read-only).
               if (useEntry == null || useEntry.endpoints.size() == 0 || useEntry.readOnly || readOnly)
               {
                  // The same endpoint cannot reuse the same file until it has released it, but it is not a contension issue.
                  if (useEntry != null && useEntry.endpoints.contains(endpoint))
                  {
                     waitForUse = true;
                  }
                  else
                  {
                     if (useEntry == null)
                     {
                        useEntry = new UseEntry(readOnly);
                        inUse.put(file, useEntry);
                     }

                     acquired = true;
                  }
               }
               else
               {
                  if (log.isWarnEnabled())
                  {
                     log.warn(OenFileConnI18n.get("oen.connection_adapter.file_system.err.refresh.contension",
                           endpoint.getConnectionAdapter().getName(), file.getAbsolutePath(),
                           NameableUtils.listNames(inUse.get(file).endpoints)));
                  }

                  if (!ignoreFileContension)
                  {
                     throw new FileContensionException(endpoint);
                  }

                  waitForUse = true;
               }

               if (acquired)
               {
                  useEntry.endpoints.add(endpoint);

                  // Non-read-only endpoints will "taint" this entry as non-read-only, so that only more read-only endpoints can
                  // also use the associated file, rather than allowing any more endpoints that need write access as well to use it.
                  if (!readOnly)
                  {
                     useEntry.readOnly = false;
                  }
               }
            }
         }
         finally
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenFileConnI18n.get("oen.connection_adapter.file_system.out_file_use_lock",
                     endpoint.getConnectionAdapter().getName()));
            }
         }

         if (waitForUse)
         {
            try
            {
               synchronized (useEntry)
               {
                  if (log.isTraceEnabled())
                  {
                     log.trace(OenFileConnI18n.get("oen.connection_adapter.file_system.in_use_entry_lock",
                           endpoint.getConnectionAdapter().getName()));
                  }

                  // TODO add timeout
                  useEntry.wait();
               }
            }
            finally
            {
               if (log.isTraceEnabled())
               {
                  log.trace(OenFileConnI18n.get("oen.connection_adapter.file_system.out_use_entry_lock",
                        endpoint.getConnectionAdapter().getName()));
               }
            }
         }
      } while (waitForUse && isStarted);

      return acquired;
   }

   @Override
   public void releaseFile(File file, boolean delete) throws DeleteFileException
   {
      try
      {
         synchronized (inUse)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenFileConnI18n.get("oen.connection_adapter.file_system.in_file_use_lock", endpoint.getConnectionAdapter()
                     .getName()));
            }

            UseEntry useEntry = inUse.get(file);

            useEntry.endpoints.remove(endpoint);

            try
            {
               if (useEntry.endpoints.size() == 0)
               {
                  if (delete)
                  {
                     if (!file.delete())
                     {
                        throw new DeleteFileException(OenFileConnI18n.get(
                              "oen.connection_adapter.file_system.err.do_end_session.delete_file", endpoint.getConnectionAdapter()
                                    .getName(), file.getAbsolutePath()), endpoint.getOenContext());
                     }
                     else
                     {
                        if (log.isDebugEnabled())
                        {
                           log.debug(OenFileConnI18n.get("oen.connection_adapter.file_system.do_end_session.delete_file",
                                 endpoint.getConnectionAdapter().getName(), file.getAbsolutePath()));
                        }
                     }
                  }
               }
               else
               {
                  // Since only one non-read-only endpoint can use, and if this was the one now removed, the use entry can now be
                  // marked as having only-read-only endpoints associated with it.
                  if (!readOnly)
                  {
                     useEntry.readOnly = true;
                  }

                  if (delete)
                  {
                     if (log.isWarnEnabled())
                     {
                        log.warn(OenFileConnI18n.get("oen.connection_adapter.file_system.err.do_end_session.no_delete_file",
                              endpoint.getConnectionAdapter().getName(), file.getAbsolutePath(),
                              NameableUtils.listNames(useEntry.endpoints)));
                     }
                  }
               }
            }
            finally
            {
               try
               {
                  synchronized (useEntry)
                  {
                     if (log.isTraceEnabled())
                     {
                        log.trace(OenFileConnI18n.get("oen.connection_adapter.file_system.in_use_entry_lock",
                              endpoint.getConnectionAdapter().getName()));
                     }

                     // Notify an endpoint conversation thread contending for the file that it can retry.
                     useEntry.notify();
                  }
               }
               finally
               {
                  if (log.isTraceEnabled())
                  {
                     log.trace(OenFileConnI18n.get("oen.connection_adapter.file_system.out_use_entry_lock",
                           endpoint.getConnectionAdapter().getName()));
                  }
               }

               if (log.isTraceEnabled())
               {
                  log.trace(OenFileConnI18n.get("oen.connection_adapter.file_system.do_end_session.released",
                        endpoint.getConnectionAdapter().getName(), file.getAbsolutePath()));
               }
            }
         }
      }
      finally
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenFileConnI18n.get("oen.connection_adapter.file_system.out_file_use_lock", endpoint.getConnectionAdapter()
                  .getName()));
         }
      }
   }

   @Override
   public String getFilename()
   {
      return filename;
   }

   @Override
   public void setFilename(String filename)
   {
      this.filename = filename;
   }

   @Override
   public boolean isIgnoreFileContension()
   {
      return ignoreFileContension;
   }

   @Override
   public void setIgnoreFileContension(boolean ignoreFileContension)
   {
      this.ignoreFileContension = ignoreFileContension;
   }

   @Override
   public boolean isReadOnly()
   {
      return readOnly;
   }

   protected void setReadOnly(boolean readOnly)
   {
      this.readOnly = readOnly;
   }

   public boolean isUseMemoryBasedFileSystem()
   {
      return useMemoryBasedFileSystem;
   }

   protected void setUseMemoryBasedFileSystem(boolean useMemoryBasedFileSystem)
   {
      this.useMemoryBasedFileSystem = useMemoryBasedFileSystem;
   }

   protected File getStartFile()
   {
      return startFile;
   }

   public void setStartFile(File startFile)
   {
      this.startFile = startFile;
   }

   protected static void clearUseEntries()
   {
      inUse.clear();
   }

   private static class UseEntry
   {
      boolean readOnly;

      List<Endpoint> endpoints = new ArrayList<Endpoint>();

      public UseEntry(boolean readOnly)
      {
         this.readOnly = readOnly;
      }

      @Override
      public String toString()
      {
         return "[readOnly = " + readOnly + "], [endpoints = " + endpoints + "]";
      }
   }
}
