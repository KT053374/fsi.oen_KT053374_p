
package com.cerner.fsi.oen.test.haad.mock.services.db;

import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.oen.test.haad.mock.services.MockitoMockTransaction;

public abstract class SiHaadTransactionDBManagerMockTransaction extends MockitoMockTransaction<SiHaadTransactionDBManager>
{
   public SiHaadTransactionDBManagerMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
}
