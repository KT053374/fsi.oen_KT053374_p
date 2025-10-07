package com.cerner.fsi.oen.model.connection.transaction;

public interface TransactionListener
{
   void notifyBegin() throws Exception;

   void notifyRollback() throws Exception;

   void notifyCommit(boolean finalPhase) throws Exception;

   void notifyCancel();
}
