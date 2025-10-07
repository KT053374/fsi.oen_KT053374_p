
package com.cerner.fsi.oen.test.haad.mock.services;


public abstract class MockitoMockTransaction<T> extends MockTransaction
{
   public MockitoMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
   
   protected abstract void registerMock(T instance);
}
