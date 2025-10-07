package com.cerner.fsi.oen.plugin.connection.file;

import com.cerner.fsi.oen.model.connection.TransactionalConnectionAdapterDescriptor;

public interface BaseFileSystemConnectionAdapterDescriptor extends TransactionalConnectionAdapterDescriptor
{
   boolean DEFAULT_SAVE_FILE_POINTER = true;

   String getFilename();

   boolean isSaveFilePointer();
}
