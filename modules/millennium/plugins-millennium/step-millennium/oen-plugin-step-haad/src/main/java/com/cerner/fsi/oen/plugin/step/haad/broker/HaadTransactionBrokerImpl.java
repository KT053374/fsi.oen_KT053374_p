package com.cerner.fsi.oen.plugin.step.haad.broker;

import java.util.HashSet;
import java.util.Set;

// TODO
// Class must be thread-safe. Could be done with ConcurrentHashMap(s) or synchronize blocks around regular Collection types.
public class HaadTransactionBrokerImpl implements HaadTransactionBroker
{
   Set<HaadTransaction> activeTransactions = new HashSet<HaadTransaction>();
   
   @Override
   public synchronized boolean addTransaction(String accountName, String facilityId)
   {
      HaadTransaction transaction = new HaadTransaction(accountName, facilityId);
      if(activeTransactions.contains(transaction))
      {
         return false;
      }
      
      activeTransactions.add(transaction);
      return true;
   }

   @Override
   public synchronized void removeTransaction(String accountName, String facilityId)
   {
      activeTransactions.remove(new HaadTransaction(accountName, facilityId));
   }

   @Override
   public synchronized void removeAllTransactions()
   {
      activeTransactions.clear();
   }
   
   private static class HaadTransaction
   {
      final public String accountName;

      final public String facilityId;

      HaadTransaction(String accountName, String facilityId)
      {
         this.accountName = accountName;
         this.facilityId = facilityId;
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = 1;
         result = prime * result + ((accountName == null) ? 0 : accountName.hashCode());
         result = prime * result + ((facilityId == null) ? 0 : facilityId.hashCode());
         return result;
      }

      @Override
      public boolean equals(Object obj)
      {
         if (this == obj)
            return true;
         if (obj == null)
            return false;
         if (getClass() != obj.getClass())
            return false;
         HaadTransaction other = (HaadTransaction) obj;
         if (accountName == null)
         {
            if (other.accountName != null)
               return false;
         }
         else if (!accountName.equals(other.accountName))
            return false;
         if (facilityId == null)
         {
            if (other.facilityId != null)
               return false;
         }
         else if (!facilityId.equals(other.facilityId))
            return false;
         return true;
      }

      @Override
      public String toString()
      {
         return "HaadTransaction [accountName=" + accountName + ", facilityId=" + facilityId + "]";
      }
   }
}
