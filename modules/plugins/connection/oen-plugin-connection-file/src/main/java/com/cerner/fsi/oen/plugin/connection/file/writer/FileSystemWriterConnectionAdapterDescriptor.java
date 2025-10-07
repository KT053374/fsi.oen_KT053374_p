package com.cerner.fsi.oen.plugin.connection.file.writer;

import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemConnectionAdapterDescriptor;

public interface FileSystemWriterConnectionAdapterDescriptor extends BaseFileSystemConnectionAdapterDescriptor
{
   boolean DEFAULT_CREATE_ON_NONEXISTENCE = true;

   boolean DEFAULT_APPEND = true;

   boolean DEFAULT_IGNORE_FILE_CONTENSION = true;

   boolean isCreateOnNonexistence();

   boolean isAppend();

   boolean isIgnoreFileContension();
}
