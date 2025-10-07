package com.cerner.fsi.oen.plugin.connection.file.pointer.dao;

import com.cerner.fsi.oen.plugin.connection.file.pointer.dao.data.FilePointerDo;

public interface FilePointerDao
{
   FilePointerDo find(String endpointName);

   Number add(FilePointerDo filePointer);

   void update(FilePointerDo filePointer);

   void delete(FilePointerDo filePointer);
}
