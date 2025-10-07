package com.cerner.fsi.oen.plugin.connection.file.poller;

import java.io.File;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemConnection;
import com.cerner.fsi.oen.plugin.connection.file.FileSystemIterator;
import com.cerner.fsi.oen.plugin.connection.file.pointer.FilePointer;

public class FileSystemPollerConnection extends BaseFileSystemConnection<FileSystemPollerConnectionAdapter>
{
   public FileSystemPollerConnection(File file, long startPos, FilePointer filePointer, FileSystemIterator fileSystemIterator,
         FileSystemPollerConnectionAdapter connectionAdapter)
   {
      super(file, startPos, filePointer, fileSystemIterator, connectionAdapter);
   }

   @Override
   protected Conversation<FileSystemPollerConnectionAdapter> initConversation(OenLock connectionLock)
   {
      return new FileSystemPollerConversation(this, connectionLock);
   }

   @Override
   protected void doDisconnect() throws Exception
   {
      if (!connectionAdapter.isTransactionsEnabled())
      {
         fileSystemIterator.releaseFile(file, connectionAdapter.isDeleteOnClose());
      }
   }

}
