package com.cerner.fsi.oen.test.xds.util.generate;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.millennium.common.OenMillenniumRoutingMessageHeaderConstants;
import com.cerner.fsi.oen.queue.model.ManagedQueueFactory;
import com.cerner.fsi.oen.queue.model.QueueException;
import com.cerner.fsi.oen.test.core.util.BaseManagedQueuePopulator;
import com.cerner.fsi.xds.common.XDSValueObject;

public class XdsManagedQueuePopulator extends BaseManagedQueuePopulator
{
   public XdsManagedQueuePopulator(ManagedQueueFactory<?, ?, ?, ?> managedQueueFactory, String contributorName, String listenerAlias)
   {
      super(managedQueueFactory, contributorName, listenerAlias);
   }

   public void enqueueMessage(long contributorSystemCd, XDSValueObject valueObject) throws QueueException, IOException
   {
      enqueueMessage(contributorSystemCd, new HashMap<String, Serializable>(), valueObject);
   }

   public void enqueueMessage(long contributorSystemCd, Map<String, Serializable> headers, XDSValueObject valueObject)
         throws QueueException, IOException
   {
      headers.put(OenMillenniumRoutingMessageHeaderConstants.MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE, contributorSystemCd);

      System.out.println("Enqueuing ...");
      System.out.println("headers = " + headers);
      System.out.println("payload = " + valueObject);

      super.enqueueMessage(headers, valueObject);
   }

}
