package com.cerner.fsi.oen.model.connection;

public interface TransactionalConnectionAdapterDescriptor extends ConnectionAdapterDescriptor
{
   boolean isTransactionsEnabled();
}
