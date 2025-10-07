package com.cerner.fsi.oen.model.connection;

public interface TransactionalConnectionProperties extends ConnectionProperties, TransactionalConnectionAdapterDescriptor
{
   boolean DEFAULT_TRANSACTIONS_ENABLED = true;

   void setTransactionsEnabled(boolean transactionsEnabled);
}
