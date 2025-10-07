package com.cerner.fsi.oen.plugin.connection.file.pointer;

import java.io.File;

import org.apache.commons.io.FilenameUtils;

import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.file.pointer.dao.FilePointerDao;

public class FilePointerFactoryImpl implements FilePointerFactory
{
   private FilePointerDao filePointerDao;

   public FilePointer createFilePointer(Endpoint endpoint, boolean useDatabaseIfPossible, String filename)
   {
      FilePointer filePointer;

      if (!useDatabaseIfPossible || filePointerDao == null)
      {
         filePointer = new FileFilePointer(endpoint, new File(FilenameUtils.getFullPath(filename)));
      }
      else
      {
         filePointer = new DaoFilePointer(endpoint, filePointerDao);
      }
      
      return filePointer;
   }

   public void setFilePointerDao(FilePointerDao filePointerDao)
   {
      this.filePointerDao = filePointerDao;
   }
}
