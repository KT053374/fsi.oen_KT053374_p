package com.cerner.fsi.oen.plugin.connection.file.pointer;

import com.cerner.fsi.oen.model.endpoint.Endpoint;

public interface FilePointerFactory
{
   String FILE_POINTER_FACTORY_NAME = "oenFilePointerFactory";
   
   String POINTER_FILE = ".oenpointer";
   
   FilePointer createFilePointer(Endpoint endpoint, boolean useDatabaseIfPossible, String filename);
}
