package com.cerner.fsi.oen.model.connection.transaction;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.transaction.BaseTransactionAdapter.TransactionAdapterContext;
import com.cerner.fsi.oen.model.connection.transaction.NoOpTransactionAdapter.NoOpTransactionAdapterContext;

public class NoOpTransactionAdapter extends BaseTransactionAdapter<ConnectionAdapter<?>, NoOpTransactionAdapterContext>
{
   public NoOpTransactionAdapter(ConnectionAdapter<?> connectionAdapter, OenLock connectionAdapterLock)
   {
      super(connectionAdapter, connectionAdapterLock);
   }

   @Override
   protected void doInit()
   {
   }

   @Override
   protected NoOpTransactionAdapterContext createTransactionAdapterContext(
         TransactionAdapter<ConnectionAdapter<?>> transactionAdapter, Transaction transaction,
         Connection<ConnectionAdapter<?>> connection)
   {
      return null;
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
   protected void doBeginTransaction(NoOpTransactionAdapterContext transactionContext) throws Exception
   {
   }

   @Override
   protected void doPrepareTransaction(NoOpTransactionAdapterContext transactionContext) throws Exception
   {
   }

   @Override
   protected void doPerformTransaction(NoOpTransactionAdapterContext transactionContext) throws Exception
   {
   }

   @Override
   protected void doRollbackTransaction(NoOpTransactionAdapterContext transactionContext) throws Exception
   {
   }

   public static class NoOpTransactionAdapterContext extends
         TransactionAdapterContext<ConnectionAdapter<?>, NoOpTransactionAdapterContext>
   {
      protected NoOpTransactionAdapterContext(TransactionAdapter<ConnectionAdapter<?>> transactionAdapter, Transaction transaction,
            Connection<ConnectionAdapter<?>> connection)
      {
         super(transactionAdapter, transaction, connection);
      }
   }
}
