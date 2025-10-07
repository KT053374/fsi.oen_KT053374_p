package com.cerner.fsi.oen.plugin.connection.file.writer;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.transaction.BaseTransactionAdapter;
import com.cerner.fsi.oen.model.connection.transaction.BaseTransactionAdapter.TransactionAdapterContext;
import com.cerner.fsi.oen.model.connection.transaction.Transaction;
import com.cerner.fsi.oen.model.connection.transaction.TransactionAdapter;
import com.cerner.fsi.oen.plugin.connection.file.pointer.FilePointer;
import com.cerner.fsi.oen.plugin.connection.file.writer.FileSystemWriterTransactionAdapter.FileSystemWriterTransactionAdapterContext;

public class FileSystemWriterTransactionAdapter extends
      BaseTransactionAdapter<FileSystemWriterConnectionAdapter, FileSystemWriterTransactionAdapterContext>
{

   public FileSystemWriterTransactionAdapter(FileSystemWriterConnectionAdapter connectionAdapter, OenLock connectionAdapterLock)
   {
      super(connectionAdapter, connectionAdapterLock);
   }

   @Override
   protected void doInit()
   {
   }

   @Override
   protected void doActivate() throws Exception
   {
   }

   @Override
   protected void doInactivate() throws Exception
   {
   }

   @Override
   protected FileSystemWriterTransactionAdapterContext createTransactionAdapterContext(
         TransactionAdapter<FileSystemWriterConnectionAdapter> transactionAdapter, Transaction transaction,
         Connection<FileSystemWriterConnectionAdapter> connection)
   {
      return new FileSystemWriterTransactionAdapterContext(transactionAdapter, transaction, connection);
   }

   @Override
   protected void doBeginTransaction(FileSystemWriterTransactionAdapterContext transactionContext) throws Exception
   {
      transactionContext.channelContext = transactionContext.getTransaction().getMessageContext().getComChannel().getName();
   }

   @Override
   protected void doRollbackTransaction(FileSystemWriterTransactionAdapterContext transactionContext) throws Exception
   {
   }

   @Override
   protected void doPrepareTransaction(FileSystemWriterTransactionAdapterContext transactionContext) throws Exception
   {
   }

   @Override
   protected void doPerformTransaction(FileSystemWriterTransactionAdapterContext transactionContext) throws Exception
   {
      FileSystemWriterConnection connection = (FileSystemWriterConnection) transactionContext.getConnection();

      if (connectionAdapter.isSaveFilePointer())
      {
         FilePointer filePointer = connection.getFilePointer();
         filePointer.commitPointer(transactionContext.channelContext);
      }
   }

   public static class FileSystemWriterTransactionAdapterContext extends
         TransactionAdapterContext<FileSystemWriterConnectionAdapter, FileSystemWriterTransactionAdapterContext>
   {
      protected String channelContext;

      public FileSystemWriterTransactionAdapterContext(TransactionAdapter<FileSystemWriterConnectionAdapter> transactionAdapter,
            Transaction transaction, Connection<FileSystemWriterConnectionAdapter> connection)
      {
         super(transactionAdapter, transaction, connection);
      }

   }
}
