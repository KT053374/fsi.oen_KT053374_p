
package com.cerner.fsi.oen.test.haad.mock.services;


public abstract class MockTransaction
{
   protected final int expectedCalls;
   
   public MockTransaction(int expectedCalls)
   {
      this.expectedCalls = expectedCalls;
   }

   public int getExpectedCalls()
   {
      return expectedCalls;
   }

   public abstract int getActualCalls();
   public abstract void clearActualCalls();
   
   public abstract String getInputs();
}
