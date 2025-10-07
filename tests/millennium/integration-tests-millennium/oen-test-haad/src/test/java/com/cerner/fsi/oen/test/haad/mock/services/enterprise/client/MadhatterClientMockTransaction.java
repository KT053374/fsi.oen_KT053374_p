
package com.cerner.fsi.oen.test.haad.mock.services.enterprise.client;

import com.cerner.fsi.oen.test.haad.mock.services.MockTransaction;
import com.cerner.system.enterprise.data.Instance;

public abstract class MadhatterClientMockTransaction extends MockTransaction
{
   protected int actualCalls = 0;
   
   protected RuntimeException exception;
   
   public MadhatterClientMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
   
   public MadhatterClientMockTransaction exception(RuntimeException exception)
   {
      this.exception = exception;
      return this;
   }
   
   public abstract boolean matches(Instance input);
   
   public Instance getOutput()
   {
      actualCalls++;
      
      if(this.exception != null)
      {
         throw this.exception;
      }
      
      return createOutput();
   }
   
   public abstract Instance createOutput();
   
   protected static boolean equalsSafe(Object obj1, Object obj2)
   {
      if(obj1 == null)
      {
         return obj2 == null;
      }
      else
      {
         return obj1.equals(obj2);
      }
   }

   @Override
   public int getActualCalls()
   {
      return actualCalls;
   }

   @Override
   public void clearActualCalls()
   {
      actualCalls = 0;
   }
}
