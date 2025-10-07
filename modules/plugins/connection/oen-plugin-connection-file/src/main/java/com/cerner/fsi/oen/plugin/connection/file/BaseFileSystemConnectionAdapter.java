package com.cerner.fsi.oen.plugin.connection.file;

import java.io.File;

import com.cerner.fsi.oen.model.connection.ActivateConnectionAdapterException;
import com.cerner.fsi.oen.model.connection.BaseConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.TransactionalConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;
import com.cerner.fsi.oen.plugin.connection.file.pointer.FilePointer;
import com.cerner.fsi.oen.plugin.connection.file.pointer.FilePointerFactory;

public abstract class BaseFileSystemConnectionAdapter<P extends BaseFileSystemConnectionProperties> extends
      BaseConnectionAdapter<P> implements BaseFileSystemConnectionAdapterDescriptor, TransactionalConnectionAdapter<P>
{
   private static final long DEFAULT_START_FILE_POS = 0;

   protected volatile BaseFileSystemIterator fileSystemIterator;

   protected volatile FilePointerFactory filePointerFactory;

   protected volatile FilePointer filePointer;

   protected volatile File startFile;

   protected volatile long startFilePos = DEFAULT_START_FILE_POS;

   protected volatile boolean startFileConnectionCreated;

   public BaseFileSystemConnectionAdapter()
   {
   }

   public BaseFileSystemConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected void doInit() throws Exception
   {
      filePointerFactory = endpoint.getOenContext().getObject(FilePointerFactory.class,
            FilePointerFactory.FILE_POINTER_FACTORY_NAME);
   }

   @Override
   protected void doActivate(P activeConnectionProperties) throws Exception
   {
      String filename = activeConnectionProperties.getFilename();
      if (filename == null)
      {
         throw new ActivateConnectionAdapterException(OenFileConnI18n.get(
               "oen.connection.file_system.err.init_connection.filename_required", name), endpoint);
      }

      fileSystemIterator = (BaseFileSystemIterator) createFileSystemIterator();
      fileSystemIterator.setFilename(filename);

      if (isSaveFilePointer())
      {
         filePointer = filePointerFactory.createFilePointer(endpoint, isUseDaoFilePointerIfPossible(), filename);

         startFile = filePointer.getFile();
         startFilePos = filePointer.getPosition();

         filePointer.openChannelContexts();
      }

      fileSystemIterator.setStartFile(startFile);
   }

   protected abstract FileSystemIterator createFileSystemIterator();

   protected abstract boolean isUseDaoFilePointerIfPossible();

   @Override
   protected Connection<?> doPrepareConnection() throws Exception
   {
      File file = fileSystemIterator.nextFile();

      final long startPos = !startFileConnectionCreated ? startFilePos : DEFAULT_START_FILE_POS;

      BaseFileSystemConnection<?> connection = createConnection(file, startPos);

      startFileConnectionCreated = true;

      return connection;
   }

   protected abstract BaseFileSystemConnection<?> createConnection(File file, long startPos);

   @Override
   protected Connection<?> doAcquireConnection() throws Exception
   {
      return null;
   }

   @Override
   protected void doReleaseConnection(Connection<?> connection) throws Exception
   {
   }

   @Override
   protected void doRemoveConnection(Connection<?> connection)
   {
   }

   @Override
   protected void doInactivate() throws Exception
   {
      FilePointer filePointer = this.filePointer;
      if (filePointer != null)
      {
         filePointer.closeChannelContexts();
      }

      FileSystemIterator fileSystemIterator = this.fileSystemIterator;
      if (fileSystemIterator != null)
      {
         fileSystemIterator.destroy();
      }
   }

   @Override
   public String getFilename()
   {
      return getDescriptor().getFilename();
   }

   @Override
   public boolean isSaveFilePointer()
   {
      return getDescriptor().isSaveFilePointer();
   }

   @Override
   public boolean isTransactionsEnabled()
   {
      return getDescriptor().isTransactionsEnabled();
   }

   @Override
   protected BaseFileSystemConnectionAdapterDescriptor getDescriptor()
   {
      return (BaseFileSystemConnectionAdapterDescriptor) super.getDescriptor();
   }
}
