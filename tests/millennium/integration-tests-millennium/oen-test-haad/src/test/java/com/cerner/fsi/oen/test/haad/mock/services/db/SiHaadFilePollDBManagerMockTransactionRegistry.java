
package com.cerner.fsi.oen.test.haad.mock.services.db;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.mockito.Mockito;

import com.cerner.common.servicelocator.ServiceProviderRegistrar;
import com.cerner.common.servicelocator.internal.ServiceProviderInstantiatorCache;
import com.cerner.fsi.haad.dataaccess.SiHaadFilePollDBManager;
import com.cerner.fsi.oen.test.haad.mock.services.MockitoMockTransactionRegistry;

public class SiHaadFilePollDBManagerMockTransactionRegistry extends MockitoMockTransactionRegistry<SiHaadFilePollDBManagerMockTransaction, SiHaadFilePollDBManager>
{
   private static SiHaadFilePollDBManagerMockTransactionRegistry registry = null;
   
   public static SiHaadFilePollDBManagerMockTransactionRegistry getRegistry(String domain)
   {
      if(registry == null)
      {
         registry = new SiHaadFilePollDBManagerMockTransactionRegistry();
      }
      
      return registry;
   }
   
   private static SiHaadFilePollDBManager register()
   {
      SiHaadFilePollDBManager mockInstance = Mockito.mock(SiHaadFilePollDBManager.class);
      ServiceProviderInstantiatorCache.getCache().remove(SiHaadFilePollDBManager.class); //just in case another test has already used the real implementation
      ServiceProviderRegistrar.getRegistrar().bind(SiHaadFilePollDBManager.class).toMockInstance(mockInstance);
      return mockInstance;
   }

   @Override
   protected SiHaadFilePollDBManager registerMock()
   {
      return register();
   }

   @Override
   protected void registerUnmatchedLists(SiHaadFilePollDBManager mockInstance,
         Map<Class<?>, List<SiHaadFilePollDBManagerMockTransaction>> unmatchedTransactions)
   {
      LogPollMockTransaction.registerUnmatched(mockInstance, unmatchedTransactions.get(LogPollMockTransaction.class));
   }

   @Override
   public List<Class<? extends SiHaadFilePollDBManagerMockTransaction>> handledTransactions()
   {
      List<Class<? extends SiHaadFilePollDBManagerMockTransaction>> types = new ArrayList<Class<? extends SiHaadFilePollDBManagerMockTransaction>>();
      types.add(LogPollMockTransaction.class);
      return types;
   }
}
