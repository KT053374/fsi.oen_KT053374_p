
package com.cerner.fsi.oen.test.haad.mock.services.webservice;


import com.cerner.fsi.oen.test.haad.mock.services.MockitoMockTransaction;

import https.www_shafafiya_org.v2.WebservicesSoap;

public abstract class HaadWebservicesTransaction extends MockitoMockTransaction<WebservicesSoap>
{
   protected int actualCalls = 0;
   
   public HaadWebservicesTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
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
