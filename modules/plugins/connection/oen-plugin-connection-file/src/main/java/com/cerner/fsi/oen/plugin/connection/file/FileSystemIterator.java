package com.cerner.fsi.oen.plugin.connection.file;

import java.io.File;

public interface FileSystemIterator
{
   void init() throws StartFileNotFoundException;
   
   void destroy();

   File nextFile() throws FileContensionException, CreateFileException, NoFileException, InterruptedException;

   void releaseFile(File file, boolean delete) throws DeleteFileException;
   
   String getFilename();

   void setFilename(String filename);

   boolean isIgnoreFileContension();

   void setIgnoreFileContension(boolean ignoreFileContension);

   boolean isReadOnly();
}
