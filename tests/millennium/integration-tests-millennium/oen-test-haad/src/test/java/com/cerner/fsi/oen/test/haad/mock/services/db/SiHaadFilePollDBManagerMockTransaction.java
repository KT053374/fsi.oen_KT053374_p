
package com.cerner.fsi.oen.test.haad.mock.services.db;

import com.cerner.fsi.haad.dataaccess.SiHaadFilePollDBManager;
import com.cerner.fsi.oen.test.haad.mock.services.MockitoMockTransaction;

public abstract class SiHaadFilePollDBManagerMockTransaction extends MockitoMockTransaction<SiHaadFilePollDBManager>
{
   public SiHaadFilePollDBManagerMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
}
