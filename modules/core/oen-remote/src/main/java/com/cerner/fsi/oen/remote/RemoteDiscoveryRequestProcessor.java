package com.cerner.fsi.oen.remote;

import java.util.LinkedList;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import org.slf4j.Logger;

import com.cerner.fsi.oen.common.util.QueueProcessor;
import com.cerner.fsi.oen.remote.RemoteDiscoveryRequestProcessor.DiscoveryRequest;
import com.cerner.fsi.oen.remote.i18n.OenRemoteI18n;
import com.cerner.fsi.oen.work.QueueProcessorWorkAgent;
import com.cerner.fsi.oen.work.WorkManagerExecutor;
import com.cerner.fsi.oen.work.WorkPoolDescriptorImpl;

abstract class RemoteDiscoveryRequestProcessor<D extends DiscoveryRequest>
{
   private static final String POOL_REMOTE = "remote";

   private static final int DISCOVERY_REQUEST_QUEUE_CAPACITY = 5000;

   private final String bindName;

   private final WorkManagerExecutor discoveryRequestExecutor;

   private final BlockingQueue<D> discoveryRequestQueue;

   private final ReentrantLock discoveryRequestQueueLock = new ReentrantLock();

   private final Condition discoveryRequestQueueEmptyCondition = discoveryRequestQueueLock.newCondition();

   private final DiscoveryRequestQueueProcessorWorkAgent discoveryRequestQueueProcessorWorkAgent;

   public RemoteDiscoveryRequestProcessor(String bindName)
   {
      this.bindName = bindName;

      // Initialize Discovery Request queue processor.
      WorkPoolDescriptorImpl poolDescriptor = new WorkPoolDescriptorImpl(POOL_REMOTE + "-" + getBindName());
      poolDescriptor.setCorePoolSize(1);
      poolDescriptor.setMaxPoolSize(1);
      poolDescriptor.setQueueCapacity(DISCOVERY_REQUEST_QUEUE_CAPACITY);
      discoveryRequestExecutor = new WorkManagerExecutor(poolDescriptor);
      discoveryRequestExecutor.startup();

      discoveryRequestQueue = new LinkedBlockingQueue<D>();
      discoveryRequestQueueProcessorWorkAgent = new DiscoveryRequestQueueProcessorWorkAgent();
   }

   public void destroy()
   {
      // Remove all impending discovery requests as they will just be ignored after
      // disconnecting.
      discoveryRequestQueue.drainTo(new LinkedList<DiscoveryRequest>());

      discoveryRequestExecutor.shutdown();
   }

   public void submitDiscoveryRequests(D... requests)
   {
      final DiscoveryRequestQueueProcessorWorkAgent agent = getDiscoveryRequestQueueProcessorWorkAgent();
      if (agent != null)
      {
         try
         {
            if (requests != null)
            {
               for (D request : requests)
               {
                  agent.submit(request);
               }
            }
         }
         catch (InterruptedException e)
         {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
         }
      }
   }

   public void processDiscoveryRequests(D... requests)
   {
      final DiscoveryRequestQueueProcessorWorkAgent agent = getDiscoveryRequestQueueProcessorWorkAgent();
      if (agent != null)
      {
         submitDiscoveryRequests(requests);

         try
         {
            waitForEmptyDiscoveryRequestQueue();
         }
         catch (InterruptedException e)
         {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
         }
      }
   }

   private DiscoveryRequestQueueProcessorWorkAgent getDiscoveryRequestQueueProcessorWorkAgent()
   {
      return discoveryRequestQueueProcessorWorkAgent;
   }

   public void waitForEmptyDiscoveryRequestQueue() throws InterruptedException
   {
      if (getLog().isTraceEnabled())
      {
         getLog().trace("Waiting on discovery requests to process (" + discoveryRequestQueue.size() + " requests).");
      }

      discoveryRequestQueueLock.lock();
      try
      {
         while (discoveryRequestQueue.size() > 0)
         {
            discoveryRequestQueueEmptyCondition.await();
         }
      }
      finally
      {

         if (getLog().isTraceEnabled())
         {
            getLog().trace("Done waiting on discovery requests to process (" + discoveryRequestQueue.size() + " requests).");
         }

         discoveryRequestQueueLock.unlock();
      }
   }

   protected static class DiscoveryRequest
   {
   }

   protected class DiscoveryRequestQueueProcessorWorkAgent extends QueueProcessorWorkAgent<D>
   {
      DiscoveryRequestQueueProcessorWorkAgent()
      {
         super(discoveryRequestQueue, discoveryRequestQueueLock, discoveryRequestExecutor);
      }

      @Override
      protected DiscoveryRequestQueueProcessor initQueueProcessor()
      {
         return RemoteDiscoveryRequestProcessor.this.initQueueProcessor();
      }

      @Override
      protected String getLoggingContext()
      {
         return getBindName();
      }
   }

   protected abstract class DiscoveryRequestQueueProcessor extends QueueProcessor<D>
   {
      DiscoveryRequestQueueProcessor()
      {
         super(discoveryRequestQueue, discoveryRequestQueueLock);
      }

      @Override
      protected void beforeProcessing()
      {
      }

      @Override
      protected boolean processQueueElement(D dr) throws InterruptedException
      {
         if (getLog().isTraceEnabled())
         {
            getLog().trace("Processing queue element: " + dr);
         }

         processDiscoveryRequest(dr);

         return true;
      }

      protected abstract void processDiscoveryRequest(D dr);

      @Override
      protected void afterProcessing()
      {
         if (getLog().isTraceEnabled())
         {
            getLog().trace(OenRemoteI18n.get("oen.remote.queue_processor.release_thread"));
         }

         discoveryRequestQueueEmptyCondition.signalAll();
      }

      @Override
      protected String getLoggingContext()
      {
         return getBindName();
      }
   }

   protected abstract DiscoveryRequestQueueProcessor initQueueProcessor();

   protected abstract Logger getLog();

   public String getBindName()
   {
      return bindName;
   }
}
