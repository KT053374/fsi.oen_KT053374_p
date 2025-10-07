
package com.cerner.fsi.oen.test.haad.mock.services.enterprise.client;

import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.plugin.step.haad.delegate.HaadPriorAuthorizationDelegate;
import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;
import com.cerner.junit.madhatter.enterprise.client.mock.handler.RequestHandler;
import com.cerner.system.enterprise.data.Instance;

public class ProcessPriorAuthMockRegistry extends MadhatterClientMockTransactionRegistry<ProcessPriorAuthMockTransaction> implements RequestHandler
{
   private static Map<String, ProcessPriorAuthMockRegistry> registries = new HashMap<String, ProcessPriorAuthMockRegistry>();
   
   public static ProcessPriorAuthMockRegistry getRegistry(String domain)
   {
      ProcessPriorAuthMockRegistry registry = registries.get(domain);
      if(registry == null)
      {
         registry = new ProcessPriorAuthMockRegistry(domain);
         registries.put(domain, registry);
      }
      
      return registry;
   }
   
   ProcessPriorAuthMockRegistry(String domain)
   {
      MockManager.registerHandler(HaadPriorAuthorizationDelegate.REQUEST_NUMBER, domain, this);
   }

   @Override
   public Instance handleRequest(Instance request)
   {
      return getOutput(request);
   }

   @Override
   protected ProcessPriorAuthMockTransaction fromInput(Instance instance)
   {
      return ProcessPriorAuthMockTransaction.fromInput(instance);
   }
}
