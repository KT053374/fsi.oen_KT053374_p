
package com.cerner.fsi.oen.test.haad.mock.services.enterprise.client;

import com.cerner.fsi.oen.test.haad.mock.services.SingleMockTransactionRegistry;
import com.cerner.system.enterprise.data.Instance;

public abstract class MadhatterClientMockTransactionRegistry<T extends MadhatterClientMockTransaction> extends SingleMockTransactionRegistry<T>
{
   public Instance getOutput(Instance input)
   {
      for(T transaction : transactions)
      {
         if(transaction.matches(input))
         {
            return transaction.getOutput();
         }
      }
      
      unmatchedTransactions.add(fromInput(input));
      return null;
   }
   
   protected abstract T fromInput(Instance instance);
}
