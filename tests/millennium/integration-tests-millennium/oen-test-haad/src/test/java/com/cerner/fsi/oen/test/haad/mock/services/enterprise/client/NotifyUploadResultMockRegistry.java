
package com.cerner.fsi.oen.test.haad.mock.services.enterprise.client;

import java.util.HashMap;
import java.util.Map;

import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;
import com.cerner.junit.madhatter.enterprise.client.mock.handler.RequestHandler;
import com.cerner.system.enterprise.data.Instance;

public class NotifyUploadResultMockRegistry extends MadhatterClientMockTransactionRegistry<NotifyUploadResultMockTransaction> implements RequestHandler
{
   private static Map<String, NotifyUploadResultMockRegistry> registries = new HashMap<String, NotifyUploadResultMockRegistry>();
   
   public static NotifyUploadResultMockRegistry getRegistry(String domain)
   {
      NotifyUploadResultMockRegistry registry = registries.get(domain);
      if(registry == null)
      {
         registry = new NotifyUploadResultMockRegistry(domain);
         registries.put(domain, registry);
      }
      
      return registry;
   }
   
   NotifyUploadResultMockRegistry(String domain)
   {
      MockManager.registerHandler("1202002", domain, this);
   }

   @Override
   public Instance handleRequest(Instance request)
   {
      return getOutput(request);
   }

   @Override
   protected NotifyUploadResultMockTransaction fromInput(Instance instance)
   {
      return NotifyUploadResultMockTransaction.fromInput(instance);
   }
}
