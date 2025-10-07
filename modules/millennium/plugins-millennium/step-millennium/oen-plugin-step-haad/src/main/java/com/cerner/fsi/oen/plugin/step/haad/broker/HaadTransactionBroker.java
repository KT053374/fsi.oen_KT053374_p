package com.cerner.fsi.oen.plugin.step.haad.broker;


/**
 * Maintains which HAAD transactions are being processed in the current runtime. Thread-safe.
 */
public interface HaadTransactionBroker
{
   /**
    * Add the given transaction parameters as current HAAD transaction. Will only add the
    * transaction if no other transactions with matching parameters are currently running.
    * 
    * @param accountName
    * @param facilityId
    * @return true if transaction is unique and successfully set as a current transaction.
    */
   public boolean addTransaction(String accountName, String facilityId);

   /**
    * Remove the transaction(s) with the given parameters. Will not error if already
    * removed.
    * 
    * @param accountName
    * @param facilityId
    */
   public void removeTransaction(String accountName, String facilityId);

   /**
    * Remove all current HAAD transactions.
    */
   public void removeAllTransactions();
}
