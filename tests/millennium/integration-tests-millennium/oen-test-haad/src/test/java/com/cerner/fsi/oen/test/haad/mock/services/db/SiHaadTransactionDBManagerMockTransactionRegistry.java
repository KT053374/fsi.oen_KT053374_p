
package com.cerner.fsi.oen.test.haad.mock.services.db;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.mockito.Mockito;

import com.cerner.common.servicelocator.ServiceProviderRegistrar;
import com.cerner.common.servicelocator.internal.ServiceProviderInstantiatorCache;
import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.oen.test.haad.mock.services.MockitoMockTransactionRegistry;

public class SiHaadTransactionDBManagerMockTransactionRegistry extends MockitoMockTransactionRegistry<SiHaadTransactionDBManagerMockTransaction, SiHaadTransactionDBManager>
{
   private static SiHaadTransactionDBManagerMockTransactionRegistry registry = null;
   
   public static SiHaadTransactionDBManagerMockTransactionRegistry getRegistry(String domain)
   {
      if(registry == null)
      {
         registry = new SiHaadTransactionDBManagerMockTransactionRegistry();
      }
      
      return registry;
   }
   
   private static SiHaadTransactionDBManager register()
   {
      SiHaadTransactionDBManager mockInstance = Mockito.mock(SiHaadTransactionDBManager.class);
      ServiceProviderInstantiatorCache.getCache().remove(SiHaadTransactionDBManager.class); //just in case another test has already used the real implementation
      ServiceProviderRegistrar.getRegistrar().bind(SiHaadTransactionDBManager.class).toMockInstance(mockInstance);
      return mockInstance;
   }

   @Override
   protected SiHaadTransactionDBManager registerMock()
   {
      return register();
   }

   @SuppressWarnings("deprecation")
   @Override
   protected void registerUnmatchedLists(SiHaadTransactionDBManager mockInstance,
         Map<Class<?>, List<SiHaadTransactionDBManagerMockTransaction>> unmatchedTransactions)
   {
      RetrieveCurrentSiHaadTransactionMockTransaction.registerUnmatched(mockInstance, unmatchedTransactions.get(RetrieveCurrentSiHaadTransactionMockTransaction.class));
      RetrieveSiHaadTransactionMockTransaction.registerUnmatched(mockInstance, unmatchedTransactions.get(RetrieveSiHaadTransactionMockTransaction.class));
      UpdateTransactionStatusMockTransaction.registerUnmatched(mockInstance, unmatchedTransactions.get(UpdateTransactionStatusMockTransaction.class));
   }

   @SuppressWarnings("deprecation")
   @Override
   public List<Class<? extends SiHaadTransactionDBManagerMockTransaction>> handledTransactions()
   {
      List<Class<? extends SiHaadTransactionDBManagerMockTransaction>> types = new ArrayList<Class<? extends SiHaadTransactionDBManagerMockTransaction>>();
      types.add(RetrieveCurrentSiHaadTransactionMockTransaction.class);
      types.add(RetrieveSiHaadTransactionMockTransaction.class);
      types.add(UpdateTransactionStatusMockTransaction.class);
      return types;
   }
}
