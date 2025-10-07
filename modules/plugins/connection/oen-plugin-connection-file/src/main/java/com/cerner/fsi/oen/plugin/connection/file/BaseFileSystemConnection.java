package com.cerner.fsi.oen.plugin.connection.file;

import java.io.File;

import com.cerner.fsi.oen.model.connection.BaseConnection;
import com.cerner.fsi.oen.plugin.connection.file.pointer.FilePointer;

public abstract class BaseFileSystemConnection<C extends BaseFileSystemConnectionAdapter<?>> extends BaseConnection<C>
{
   protected final File file;

   protected final long startPos;

   protected final FileSystemIterator fileSystemIterator;

   protected final FilePointer filePointer;

   public BaseFileSystemConnection(File file, long startPos, FilePointer filePointer, FileSystemIterator fileSystemIterator,
         C connectionAdapter)
   {
      super(connectionAdapter);

      this.file = file;
      this.startPos = startPos;
      this.fileSystemIterator = fileSystemIterator;
      this.filePointer = filePointer;
   }

   @Override
   protected boolean doConnect() throws Exception
   {
      return true;
   }

   public File getFile()
   {
      return file;
   }

   public long getStartPos()
   {
      return startPos;
   }

   public FileSystemIterator getFileSystemIterator()
   {
      return fileSystemIterator;
   }

   public FilePointer getFilePointer()
   {
      return filePointer;
   }

}
