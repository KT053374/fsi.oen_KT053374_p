package com.cerner.fsi.oen.plugin.connection.socket.async;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;

public class SelectorWorkerFactory
{
   public static final String SELECTOR_WORKER_FACTORY_NAME = "oenSelectorWorkerFactory";

   private final Map<OenContext, SelectorWorker> selectorWorkersByContext = new HashMap<OenContext, SelectorWorker>();

   public SelectorWorkerFactory()
   {
   }

   public SelectorWorker createSelectorWorker(SelectorAsynchronousConnectionAdapter connectionAdapter) throws IOException
   {
      Endpoint endpoint = connectionAdapter.getEndpoint();
      OenContext oenContext = endpoint.getOenContext();
      SelectorWorker selectorWorker = selectorWorkersByContext.get(oenContext);

      if (selectorWorker == null)
      {
         selectorWorker = new SelectorWorker(connectionAdapter);
         selectorWorkersByContext.put(oenContext, selectorWorker);
      }

      selectorWorker.addOwnerEndpoint(endpoint);

      return selectorWorker;
   }
}
