package com.cerner.fsi.oen.plugin.connection.file.pointer;

import java.io.File;

import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.file.pointer.dao.FilePointerDao;
import com.cerner.fsi.oen.plugin.connection.file.pointer.dao.data.FilePointerDo;

public class DaoFilePointer extends BaseFilePointer
{
   private final FilePointerDao filePointerDao;

   private final FilePointerDo filePointerDo;

   public DaoFilePointer(Endpoint endpoint, FilePointerDao filePointerDao)
   {
      super(endpoint);
      this.filePointerDao = filePointerDao;

      filePointerDo = filePointerDao.find(endpoint.getName());
      if (filePointerDo == null)
      {
         throw new IllegalStateException();
      }

      setCurrentPointer(filePointerDo.getFile(), filePointerDo.getPosition());
   }

   protected void doCommitPointer(File file, long position)
   {
      final String oldFile = filePointerDo.getFile();
      final long oldPosition = filePointerDo.getPosition();

      filePointerDo.setFile(file.getAbsolutePath());
      filePointerDo.setPosition(position);

      try
      {
         if (filePointerDo.getId() == null)
         {
            filePointerDao.add(filePointerDo);
         }
         else
         {
            filePointerDao.update(filePointerDo);
         }
      }
      catch (RuntimeException e)
      {
         filePointerDo.setFile(oldFile);
         filePointerDo.setPosition(oldPosition);

         throw e;
      }
   }
}
