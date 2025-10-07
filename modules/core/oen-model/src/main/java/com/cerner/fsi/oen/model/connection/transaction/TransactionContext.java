package com.cerner.fsi.oen.model.connection.transaction;

import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;

public interface TransactionContext<C extends ConnectionAdapter<?>>
{
   void complete();

   boolean isComplete();

   Transaction getTransaction();

   Connection<C> getConnection();
}
