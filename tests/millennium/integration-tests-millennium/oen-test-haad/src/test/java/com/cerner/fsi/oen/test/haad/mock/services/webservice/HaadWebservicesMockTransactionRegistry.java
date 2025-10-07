
package com.cerner.fsi.oen.test.haad.mock.services.webservice;

import https.www_shafafiya_org.v2.WebservicesSoap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.mockito.Mockito;

import com.cerner.fsi.oen.test.haad.mock.services.MockitoMockTransactionRegistry;

public class HaadWebservicesMockTransactionRegistry extends MockitoMockTransactionRegistry<HaadWebservicesTransaction,WebservicesSoap>
{
   private static HaadWebservicesMockTransactionRegistry registry = null;
   
   public static HaadWebservicesMockTransactionRegistry getRegistry(String domain)
   {
      if(registry == null)
      {
         registry = new HaadWebservicesMockTransactionRegistry();
      }
      
      return registry;
   }
   
   private static WebservicesSoap register()
   {
      WebservicesSoap mockInstance = Mockito.mock(WebservicesSoap.class);
      HaadWebservices.setMockService(mockInstance);
      return mockInstance;
   }


   @Override
   protected WebservicesSoap registerMock()
   {
      return register();
   }

   @Override
   protected void registerUnmatchedLists(WebservicesSoap mockInstance,
         Map<Class<?>, List<HaadWebservicesTransaction>> unmatchedTransactions)
   {
      UploadTransactionMockTransaction.registerUnmatched(mockInstance, unmatchedTransactions.get(UploadTransactionMockTransaction.class));
      SearchTransactionsMockTransaction.registerUnmatched(mockInstance, unmatchedTransactions.get(SearchTransactionsMockTransaction.class));
      DownloadTransactionFileMockTransaction.registerUnmatched(mockInstance, unmatchedTransactions.get(DownloadTransactionFileMockTransaction.class));
      SetTransactionDownloadedMockTransaction.registerUnmatched(mockInstance, unmatchedTransactions.get(SetTransactionDownloadedMockTransaction.class));
   }

   @Override
   public List<Class<? extends HaadWebservicesTransaction>> handledTransactions()
   {
      List<Class<? extends HaadWebservicesTransaction>> types = new ArrayList<Class<? extends HaadWebservicesTransaction>>();
      types.add(UploadTransactionMockTransaction.class);
      types.add(SearchTransactionsMockTransaction.class);
      types.add(DownloadTransactionFileMockTransaction.class);
      types.add(SetTransactionDownloadedMockTransaction.class);
      return types;
   }
}
