package com.cerner.fsi.oen.model.connection.test;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.test.StringListTestTransactionAdapter.StringListTestTransactionAdapterContext;
import com.cerner.fsi.oen.model.connection.transaction.BaseTransactionAdapter;
import com.cerner.fsi.oen.model.connection.transaction.BaseTransactionAdapter.TransactionAdapterContext;
import com.cerner.fsi.oen.model.connection.transaction.Transaction;
import com.cerner.fsi.oen.model.connection.transaction.TransactionAdapter;

public class StringListTestTransactionAdapter extends
      BaseTransactionAdapter<StringListTestConnectionAdapter, StringListTestTransactionAdapterContext>
{
   public StringListTestTransactionAdapter(StringListTestConnectionAdapter connectionAdapter, OenLock connectionAdapterLock)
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
   protected StringListTestTransactionAdapterContext createTransactionAdapterContext(
         TransactionAdapter<StringListTestConnectionAdapter> transactionAdapter, Transaction transaction,
         Connection<StringListTestConnectionAdapter> connection)
   {
      return new StringListTestTransactionAdapterContext(transactionAdapter, transaction, connection);
   }

   @Override
   protected void doBeginTransaction(StringListTestTransactionAdapterContext transactionContext) throws Exception
   {
   }

   @Override
   protected void doRollbackTransaction(StringListTestTransactionAdapterContext transactionContext) throws Exception
   {
      StringListTestConnection connection = (StringListTestConnection) transactionContext.getConnection();

   }

   @Override
   protected void doPrepareTransaction(StringListTestTransactionAdapterContext transactionContext) throws Exception
   {
   }

   @Override
   protected void doPerformTransaction(StringListTestTransactionAdapterContext transactionContext) throws Exception
   {
      StringListTestConnection connection = (StringListTestConnection) transactionContext.getConnection();

   }

   public static class StringListTestTransactionAdapterContext extends
         TransactionAdapterContext<StringListTestConnectionAdapter, StringListTestTransactionAdapterContext>
   {

      protected StringListTestTransactionAdapterContext(TransactionAdapter<StringListTestConnectionAdapter> transactionAdapter,
            Transaction transaction, Connection<StringListTestConnectionAdapter> connection)
      {
         super(transactionAdapter, transaction, connection);
      }
   }

}
