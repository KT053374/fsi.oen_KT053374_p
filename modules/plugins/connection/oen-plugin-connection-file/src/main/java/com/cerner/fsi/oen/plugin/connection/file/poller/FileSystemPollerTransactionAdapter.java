package com.cerner.fsi.oen.plugin.connection.file.poller;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.transaction.BaseTransactionAdapter;
import com.cerner.fsi.oen.model.connection.transaction.BaseTransactionAdapter.TransactionAdapterContext;
import com.cerner.fsi.oen.model.connection.transaction.Transaction;
import com.cerner.fsi.oen.model.connection.transaction.TransactionAdapter;
import com.cerner.fsi.oen.plugin.connection.file.FileSystemIterator;
import com.cerner.fsi.oen.plugin.connection.file.poller.FileSystemPollerTransactionAdapter.FileSystemPollerTransactionAdapterContext;

public class FileSystemPollerTransactionAdapter extends
      BaseTransactionAdapter<FileSystemPollerConnectionAdapter, FileSystemPollerTransactionAdapterContext>
{

   public FileSystemPollerTransactionAdapter(FileSystemPollerConnectionAdapter connectionAdapter, OenLock connectionAdapterLock)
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
   protected FileSystemPollerTransactionAdapterContext createTransactionAdapterContext(
         TransactionAdapter<FileSystemPollerConnectionAdapter> transactionAdapter, Transaction transaction,
         Connection<FileSystemPollerConnectionAdapter> connection)
   {
      return new FileSystemPollerTransactionAdapterContext(transactionAdapter, transaction, connection);
   }

   @Override
   protected void doBeginTransaction(FileSystemPollerTransactionAdapterContext transactionContext) throws Exception
   {
   }

   @Override
   protected void doRollbackTransaction(FileSystemPollerTransactionAdapterContext transactionContext) throws Exception
   {
   }

   @Override
   protected void doPrepareTransaction(FileSystemPollerTransactionAdapterContext transactionContext) throws Exception
   {
   }

   @Override
   protected void doPerformTransaction(FileSystemPollerTransactionAdapterContext transactionContext) throws Exception
   {
      FileSystemPollerConnection connection = (FileSystemPollerConnection) transactionContext.getConnection();

      FileSystemIterator iterator = connection.getFileSystemIterator();
      iterator.releaseFile(connection.getFile(), connectionAdapter.isDeleteOnClose());
   }

   public static class FileSystemPollerTransactionAdapterContext extends
         TransactionAdapterContext<FileSystemPollerConnectionAdapter, FileSystemPollerTransactionAdapterContext>
   {
      public FileSystemPollerTransactionAdapterContext(TransactionAdapter<FileSystemPollerConnectionAdapter> transactionAdapter,
            Transaction transaction, Connection<FileSystemPollerConnectionAdapter> connection)
      {
         super(transactionAdapter, transaction, connection);
      }
   }
}
