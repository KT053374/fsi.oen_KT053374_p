
package com.cerner.fsi.oen.test.haad.mock.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;



public abstract class MultiMockTransactionRegistry<T extends MockTransaction>
{
   protected Map<Class<?>, List<T>> transactions = new HashMap<Class<?>, List<T>>();
   protected Map<Class<?>, List<T>> unmatchedTransactions = new HashMap<Class<?>, List<T>>();
   
   MultiMockTransactionRegistry()
   {
      init();
      initUnmatchedLists();
   }
   
   protected void init()
   {
      
   }
   
   public abstract List<Class<? extends T>> handledTransactions();
   
   public void register(T transaction)
   {
      List<T> list = (List<T>) transactions.get(transaction.getClass());
      if(list == null)
      {
         list = new ArrayList<T>();
         transactions.put(transaction.getClass(), list);
      }
      
      list.add((T)transaction);
   }
   
   protected void initUnmatchedLists()
   {
      for(Class<? extends T> clazz : handledTransactions())
      {
         unmatchedTransactions.put(clazz, new ArrayList<T>());
      }
      
      registerUnmatchedLists(unmatchedTransactions);
   }
   
   protected abstract void registerUnmatchedLists(Map<Class<?>, List<T>> unmatchedTransactions);
   
   public void clear()
   {
      transactions.clear();
      unmatchedTransactions.clear();
      initUnmatchedLists();
   }
   
   public void assertCalls(T...assertedTransactions)
   {
      List<T> atl = assertedTransactions != null && assertedTransactions.length > 0 ? Arrays.asList(assertedTransactions) : null;
      
      try
      {
         StringBuilder failureMessage = new StringBuilder();
         for(Class<?> type : handledTransactions())
         {
            List<T> typedTransactions = transactions.get(type);
            if(typedTransactions != null)
            {
               for(T transaction : transactions.get(type))
               {
                  if(atl == null || atl.contains(transaction))
                  {
                     String message = "expected: "+transaction.getExpectedCalls()+", actual: "+transaction.getActualCalls()+", input: "+transaction.getInputs();
                     if(transaction.getExpectedCalls() != transaction.getActualCalls())
                     {
                        failureMessage.append(message).append("\n");
                     }
                  }
               }
            }
            
            if(unmatchedTransactions.get(type) != null)
            {
               for(T transaction : unmatchedTransactions.get(type))
               {
                  failureMessage.append("unexpected: "+transaction.getInputs()).append("\n");
               }
            }
         }
         
         if(failureMessage.length() > 0)
         {
            Assert.fail(failureMessage.toString());
         }
      }
      finally
      {
         if(atl == null)
         {
            clear();
         }
      }
   }
   
   public void assertCalls()
   {
      try
      {
         StringBuilder failureMessage = new StringBuilder();
         for(Class<?> type : handledTransactions())
         {
            if(transactions.get(type) != null)
            {
               for(T transaction : transactions.get(type))
               {
                  String message = "expected: "+transaction.getExpectedCalls()+", actual: "+transaction.getActualCalls()+", input: "+transaction.getInputs();
                  if(transaction.getExpectedCalls() != transaction.getActualCalls())
                  {
                     failureMessage.append(message).append("\n");
                  }
               }
            }
            
            if(unmatchedTransactions.get(type) != null)
            {
               for(T transaction : unmatchedTransactions.get(type))
               {
                  failureMessage.append("unexpected: "+transaction.getInputs()).append("\n");
               }
            }
         }
         
         if(failureMessage.length() > 0)
         {
            Assert.fail(failureMessage.toString());
         }
      }
      finally
      {
         clear();
      }
   }
}
