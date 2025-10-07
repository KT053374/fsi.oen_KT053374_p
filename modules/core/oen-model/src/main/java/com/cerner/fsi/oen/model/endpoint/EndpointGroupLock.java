package com.cerner.fsi.oen.model.endpoint;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.locks.Lock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;

public class EndpointGroupLock
{
   private static final Logger log = LoggerFactory.getLogger(EndpointGroupLock.class);

   private final List<Endpoint> sortedEndpoints;

   public EndpointGroupLock(Collection<? extends Endpoint> endpoints)
   {
      // Endpoints must be sorted alphabetically so that they are always locked in the same order in order to avoid deadlocking with
      // another group of endpoints with members in common.
      sortedEndpoints = new ArrayList<Endpoint>(endpoints);
      Collections.sort(sortedEndpoints, new Comparator<Endpoint>()
      {
         public int compare(Endpoint o1, Endpoint o2)
         {
            return o1.getName().compareTo(o2.getName());
         }
      });
   }

   public void synchronizeAll(Runnable runnable) throws InterruptedException
   {
      synchronizeAll(sortedEndpoints.iterator(), runnable);

      if (Thread.interrupted())
      {
         throw new InterruptedException();
      }
   }

   private void synchronizeAll(Iterator<? extends Endpoint> endpointIt, Runnable runnable) throws InterruptedException
   {
      if (endpointIt.hasNext())
      {
         Endpoint endpoint = endpointIt.next();

         Lock lock = endpoint.getLock();
         lock.lock();
         try
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.endpoint.in_endpoint_lock", endpoint));
            }

            synchronizeAll(endpointIt, runnable);
         }
         finally
         {
            lock.unlock();
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.endpoint.out_endpoint_lock", endpoint));
            }
         }
      }
      else
      {
         runnable.run();
      }
   }
}
