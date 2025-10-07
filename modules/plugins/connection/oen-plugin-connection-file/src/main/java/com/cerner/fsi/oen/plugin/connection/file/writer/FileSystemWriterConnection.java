package com.cerner.fsi.oen.plugin.connection.file.writer;

import java.io.File;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemConnection;
import com.cerner.fsi.oen.plugin.connection.file.FileSystemIterator;
import com.cerner.fsi.oen.plugin.connection.file.pointer.FilePointer;

public class FileSystemWriterConnection extends BaseFileSystemConnection<FileSystemWriterConnectionAdapter>
{
   public FileSystemWriterConnection(File file, long startPos, FilePointer filePointer, FileSystemIterator fileSystemIterator,
         FileSystemWriterConnectionAdapter connectionAdapter)
   {
      super(file, startPos, filePointer, fileSystemIterator, connectionAdapter);
   }

   @Override
   protected Conversation<FileSystemWriterConnectionAdapter> initConversation(OenLock connectionLock)
   {
      return null;
   }

   @Override
   protected void doDisconnect() throws Exception
   {
      fileSystemIterator.releaseFile(file, false);
   }

}
