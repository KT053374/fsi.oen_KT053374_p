
package com.cerner.fsi.oen.plugin.step.haad.broker;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

/**
 * Unit test for {@link HaadTransactionBrokerImpl}
 * 
 * @author [System Integration]
 */
public class HaadTransactionBrokerImplTest
{
   private HaadTransactionBrokerImpl haadTransactionBrokerImpl = new HaadTransactionBrokerImpl();
   private List<String> accountNameList = new ArrayList<String>();
   private List<String> facilityIdList = new ArrayList<String>();
   private final String baseAccountName = "account name";
   private final String baseFacilityId = "facility ID";
   
   @Before
   public void setUp() throws Exception
   {
      for(int i = 0; i < 5; ++i){
         accountNameList.add(String.format("%s %d", baseAccountName, i));
         facilityIdList.add(String.format("%s %d", baseFacilityId, i));
      }
   }

   /**
    * Tests add/remove/removeall by 
    * 1. adding transactions(all returns true)
    * 2. attemp to add existing transaction
    * 3. removing one transaction
    * 4. adding same transaction(returns true)
    * 5. removing all transactions
    * 6. adding all transactions(returns true)
    * 
    * {@link HaadTransactionBrokerImpl#addTransaction(String, String)}
    * {@link HaadTransactionBrokerImpl#removeTransaction(String, String)}
    * {@link HaadTransactionBrokerImpl#removeAllTransactions()}
    */
   @Test
   public void testHaadTransactionBrokerImpl()
   {
      // verify new transactions were added.
      for(int i = 0; i < 5; ++i)
      {
         assertTrue(haadTransactionBrokerImpl.addTransaction(accountNameList.get(i), facilityIdList.get(i)));
      }
      
      // verify transaction was not added since it exists already.
      assertFalse(haadTransactionBrokerImpl.addTransaction(accountNameList.get(1), facilityIdList.get(1)));
      
      // verify transaction was removed by adding same transaction that returns true.
      haadTransactionBrokerImpl.removeTransaction(accountNameList.get(1), facilityIdList.get(1));
      
      assertTrue(haadTransactionBrokerImpl.addTransaction(accountNameList.get(1), facilityIdList.get(1)));
      
      // verify all transaction were removed by adding transactions again.
      haadTransactionBrokerImpl.removeAllTransactions();
      
      for(int i = 0; i < 5; ++i)
      {
         assertTrue(haadTransactionBrokerImpl.addTransaction(accountNameList.get(i), facilityIdList.get(i)));
      }
   }
}
