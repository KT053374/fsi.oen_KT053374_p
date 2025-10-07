package com.cerner.fsi.oen.plugin.connection.file.poller;

import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemConnectionAdapterDescriptor;

public interface FileSystemPollerConnectionAdapterDescriptor extends BaseFileSystemConnectionAdapterDescriptor
{
   boolean DEFAULT_DELETE_ON_CLOSE = true;

   boolean DEFAULT_WAIT_FOR_FILES = true;

   long DEFAULT_SLEEP_TIME = 5000;

   long getSleepTime();

   boolean isDeleteOnClose();

   boolean isWaitForFiles();
}
