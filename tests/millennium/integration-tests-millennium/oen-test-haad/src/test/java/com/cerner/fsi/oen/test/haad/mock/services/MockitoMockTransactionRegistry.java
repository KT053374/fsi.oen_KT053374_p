
package com.cerner.fsi.oen.test.haad.mock.services;

import java.util.List;
import java.util.Map;

public abstract class MockitoMockTransactionRegistry<T extends MockitoMockTransaction<M>, M> extends MultiMockTransactionRegistry<T>
{
   protected M mockInstance;

   @Override
   protected void init()
   {
      super.init();
      mockInstance = registerMock();
   }
   
   @Override
   public void register(T transaction) 
   {
      super.register(transaction);
      transaction.registerMock(mockInstance);
   }
   
   protected abstract M registerMock();

   @Override
   protected void registerUnmatchedLists(Map<Class<?>, List<T>> unmatchedTransactions)
   {
      registerUnmatchedLists(mockInstance, unmatchedTransactions);
   }
   
   @Override
   public void clear()
   {
      transactions.clear();
      unmatchedTransactions.clear();
      
      mockInstance = registerMock();
      
      initUnmatchedLists();
   }
   
   protected abstract void registerUnmatchedLists(M mockInstance, Map<Class<?>, List<T>> unmatchedTransactions);
}
