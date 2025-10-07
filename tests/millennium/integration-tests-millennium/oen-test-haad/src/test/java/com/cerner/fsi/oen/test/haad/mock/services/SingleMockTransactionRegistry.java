package com.cerner.fsi.oen.test.haad.mock.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Assert;



public abstract class SingleMockTransactionRegistry<T extends MockTransaction>
{
   protected List<T> transactions = new ArrayList<T>();
   protected List<T> unmatchedTransactions = new ArrayList<T>();

   protected SingleMockTransactionRegistry()
   {
      init();
   }

   protected void init()
   {

   }

   public void register(T transaction)
   {
      transactions.add(transaction);
   }

   public void clear()
   {
      transactions.clear();
      unmatchedTransactions.clear();
   }

   public void assertCalls(T... assertedTransactions)
   {
      List<T> atl = assertedTransactions != null && assertedTransactions.length > 0 ? Arrays.asList(assertedTransactions) : null;

      try
      {
         StringBuilder failureMessage = new StringBuilder();

         for (T transaction : transactions)
         {
            if (atl == null || atl.contains(transaction))
            {
               String message = "expected: " + transaction.getExpectedCalls() + ", actual: " + transaction.getActualCalls()
                     + ", input: " + transaction.getInputs();
               if (transaction.getExpectedCalls() != transaction.getActualCalls())
               {
                  failureMessage.append(message).append("\n");
               }
            }
         }

         for (T transaction : unmatchedTransactions)
         {
            failureMessage.append("unexpected: " + transaction.getInputs()).append("\n");
         }

         if (failureMessage.length() > 0)
         {
            Assert.fail(failureMessage.toString());
         }
      }
      finally
      {
         if (atl == null)
         {
            clear();
         }
      }
   }
}
