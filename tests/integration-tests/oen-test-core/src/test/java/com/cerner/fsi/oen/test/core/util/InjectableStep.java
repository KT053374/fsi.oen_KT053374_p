
package com.cerner.fsi.oen.test.core.util;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.Assert;

import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;


/**
 * Step which can be injected into an event subscription at runtime in order to ensure execution
 * flow and timely execution of test code if desired
 * 
 * @author Brad Arndt
 */
public class InjectableStep extends BaseStep
{
   private final OenConfig oenConfig;
   private final OenContext oenContext;
   private final ErrorCollector errorCollector;
   
   public InjectableStep(OenConfig oenConfig, OenContext oenContext, ErrorCollector errorCollector)
   {
      this.oenConfig = oenConfig;
      this.oenContext = oenContext;
      this.errorCollector = errorCollector;
   }
   
   /**
    * Subscribe to an event in the default SubscriptionRegistry. The supplied event type must
    * contain a constructor with a single {@link OenContext} parameter. If the event does not
    * contain the OenContext constructor or if property fields need to be set on event, use
    * {@link #subscribe(OpenEngineEvent)} instead
    * 
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event.  Default (null) is at the end
    * @return an InjectedStep instance
    */
   public <E extends OpenEngineEvent> InjectedStep subscribe(Class<E> eventType, Integer subscriptionIndex)
   {
      return subscribe(oenContext.getDefaultSubscriptionRegistry(), eventType, subscriptionIndex);
   }
   
   /**
    * Subscribe to an event in the default SubscriptionRegistry and block until await is called. The
    * supplied event type must contain a constructor with a single {@link OenContext} parameter. If
    * the event does not contain the OenContext constructor or if property fields need to be set on
    * event, use {@link #subscribe(OpenEngineEvent)} instead
    * 
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event. Default (null) is at
    *           the end
    * @param timeout
    *           max amount of time to wait for await to be called and subsequently step execution to
    *           occur
    * @return a BlockingInjectedStep instance
    */
   public <E extends OpenEngineEvent> BlockingInjectedStep subscribe(Class<E> eventType, Integer subscriptionIndex, int timeout)
   {
      return subscribe(oenContext.getDefaultSubscriptionRegistry(), eventType, subscriptionIndex, timeout);
   }
   
   /**
    * Subscribe to an event in the default SubscriptionRegistry.
    * 
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event.  Default (null) is at the end
    * @return an InjectedStep instance
    */
   public <E extends OpenEngineEvent> InjectedStep subscribe(OpenEngineEvent event, Integer subscriptionIndex)
   {
      return subscribe(oenContext.getDefaultSubscriptionRegistry(), event, subscriptionIndex);
   }
   
   /**
    * Subscribe to an event in the default SubscriptionRegistry and block until await is called.
    * 
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event. Default (null) is at
    *           the end
    * @param timeout
    *           max amount of time to wait for await to be called and subsequently step execution to
    *           occur
    * @return a BlockingInjectedStep instance
    */
   public <E extends OpenEngineEvent> BlockingInjectedStep subscribe(OpenEngineEvent event, Integer subscriptionIndex, int timeout)
   {
      return subscribe(oenContext.getDefaultSubscriptionRegistry(), event, subscriptionIndex, timeout);
   }
   
   /**
    * Subscribe to an event in the given comchannel SubscriptionRegistry. The supplied event type
    * must contain a constructor with a single {@link OenContext} parameter. If the event does not
    * contain the OenContext constructor or if property fields need to be set on event, use
    * {@link #subscribe(OpenEngineEvent)} instead
    * 
    * @param comChannelName
    *           the name of the comchannel on which to subscribe
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event.  Default (null) is at the end
    * @return an InjectedStep instance
    */
   public <E extends OpenEngineEvent> InjectedStep subscribe(String comChannelName, Class<E> eventType, Integer subscriptionIndex)
   {
      return subscribe(oenConfig.getComChannelConfig().get(oenContext).get(comChannelName), eventType, subscriptionIndex);
   }
   
   /**
    * Subscribe to an event in the given comchannel SubscriptionRegistry and block until await is
    * called. The supplied event type must contain a constructor with a single {@link OenContext}
    * parameter. If the event does not contain the OenContext constructor or if property fields need
    * to be set on event, use {@link #subscribe(OpenEngineEvent)} instead
    * 
    * @param comChannelName
    *           the name of the comchannel on which to subscribe
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event. Default (null) is at
    *           the end
    * @param timeout
    *           max amount of time to wait for await to be called and subsequently step execution to occur
    * @return a BlockingInjectedStep instance
    */
   public <E extends OpenEngineEvent> BlockingInjectedStep subscribe(String comChannelName, Class<E> eventType, Integer subscriptionIndex, int timeout)
   {
      return subscribe(oenConfig.getComChannelConfig().get(oenContext).get(comChannelName), eventType, subscriptionIndex, timeout);
   }
   
   /**
    * Subscribe to an event in the given comchannel SubscriptionRegistry
    * 
    * @param comChannelName
    *           the name of the comchannel on which to subscribe
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event.  Default (null) is at the end
    * @return an InjectedStep instance
    */
   public InjectedStep subscribe(String comChannelName, OpenEngineEvent event, Integer subscriptionIndex)
   {
      return subscribe(oenConfig.getComChannelConfig().get(oenContext).get(comChannelName), event, subscriptionIndex);
   }
   
   /**
    * Subscribe to an event in the given comchannel SubscriptionRegistry, and block until await is called 
    * 
    * @param comChannelName
    *           the name of the comchannel on which to subscribe
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event.  Default (null) is at the end
    * @param timeout
    *           max amount of time to wait for await to be called and subsequently step execution to occur
    * @return a BlockingInjectedStep instance
    */
   public BlockingInjectedStep subscribe(String comChannelName, OpenEngineEvent event, Integer subscriptionIndex, int timeout)
   {
      return subscribe(oenConfig.getComChannelConfig().get(oenContext).get(comChannelName), event, subscriptionIndex, timeout);
   }
   
   /**
    * Subscribe to an event in the given comchannel SubscriptionRegistry. The supplied event type
    * must contain a constructor with a single {@link OenContext} parameter. If the event does not
    * contain the OenContext constructor or if property fields need to be set on event, use
    * {@link #subscribe(OpenEngineEvent)} instead
    * 
    * @param comChannelName
    *           the name of the comchannel on which to subscribe
    * @param endpointNamePrefix
    *           the prefix of the endpoint on which to subscribe
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event.  Default (null) is at the end
    * @return an InjectedStep instance
    */
   public <E extends OpenEngineEvent> InjectedStep subscribe(String comChannelName, String endpointNamePrefix, Class<E> eventType, Integer subscriptionIndex)
   {
      return subscribe(comChannelName, endpointNamePrefix, constructEvent(eventType), subscriptionIndex);
   }
   
   /**
    * Subscribe to an event in the given comchannel SubscriptionRegistry and block until await is
    * called. The supplied event type must contain a constructor with a single {@link OenContext}
    * parameter. If the event does not contain the OenContext constructor or if property fields need
    * to be set on event, use {@link #subscribe(OpenEngineEvent)} instead
    * 
    * @param comChannelName
    *           the name of the comchannel on which to subscribe
    * @param endpointNamePrefix
    *           the prefix of the endpoint on which to subscribe
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event. Default (null) is at
    *           the end
    * @param timeout
    *           max amount of time to wait for await to be called and subsequently step execution to occur
    * @return a BlockingInjectedStep instance
    */
   public <E extends OpenEngineEvent> BlockingInjectedStep subscribe(String comChannelName, String endpointNamePrefix, Class<E> eventType, Integer subscriptionIndex, int timeout)
   {
      return subscribe(comChannelName, endpointNamePrefix, constructEvent(eventType), subscriptionIndex, timeout);
   }
   
   /**
    * Subscribe to an event in the given comchannel SubscriptionRegistry
    * 
    * @param comChannelName
    *           the name of the comchannel on which to subscribe
    * @param endpointNamePrefix
    *           the prefix of the endpoint on which to subscribe
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event.  Default (null) is at the end
    * @return an InjectedStep instance
    */
   public InjectedStep subscribe(String comChannelName, String endpointNamePrefix, OpenEngineEvent event, Integer subscriptionIndex)
   {
      Endpoint endpoint = getEndpointByName(oenConfig.getComChannelConfig().get(oenContext).get(comChannelName).getEndpoints(), endpointNamePrefix);
      return subscribe(endpoint, event, subscriptionIndex);
   }
   
   /**
    * Subscribe to an event in the given comchannel SubscriptionRegistry, and block until await is called 
    * 
    * @param comChannelName
    *           the name of the comchannel on which to subscribe
    * @param endpointNamePrefix
    *           the prefix of the endpoint on which to subscribe
    * @param eventType
    *           event type to which to subscribe
    * @param subscriptionIndex
    *           the index within the subscription at which to inject the event.  Default (null) is at the end
    * @param timeout
    *           max amount of time to wait for await to be called and subsequently step execution to occur
    * @return a BlockingInjectedStep instance
    */
   public BlockingInjectedStep subscribe(String comChannelName, String endpointNamePrefix, OpenEngineEvent event, Integer subscriptionIndex, int timeout)
   {
      Endpoint endpoint = getEndpointByName(oenConfig.getComChannelConfig().get(oenContext).get(comChannelName).getEndpoints(), endpointNamePrefix);
      return subscribe(endpoint, event, subscriptionIndex, timeout);
   }
   
   private static Endpoint getEndpointByName(Collection<Endpoint> endpoints, String name)
   {
      for(Endpoint endpoint : endpoints)
      {
         if(endpoint.getName().startsWith(name))
         {
            return endpoint;
         }
      }
      
      return null;
   }
   
   private <E extends OpenEngineEvent> InjectedStep subscribe(OenEventSubscriptionRegistry registry, Class<E> eventType, Integer subscriptionIndex)
   {
      return subscribe(registry, constructEvent(eventType), subscriptionIndex);
   }
   
   private <E extends OpenEngineEvent> BlockingInjectedStep subscribe(OenEventSubscriptionRegistry registry, Class<E> eventType, Integer subscriptionIndex, int timeout)
   {
      return subscribe(registry, constructEvent(eventType), subscriptionIndex, timeout);
   }
   
   private InjectedStep subscribe(OenEventSubscriptionRegistry registry, OpenEngineEvent event, Integer subscriptionIndex)
   {
      return new InjectedStep(registry, this, event, subscriptionIndex, errorCollector);
   }
   
   private BlockingInjectedStep subscribe(OenEventSubscriptionRegistry registry, OpenEngineEvent event, Integer subscriptionIndex, int timeout)
   {
      return new BlockingInjectedStep(registry, this, event, subscriptionIndex, errorCollector, timeout);
   }
   
   private <E extends OpenEngineEvent> OpenEngineEvent constructEvent(Class<E> eventType)
   {
      OpenEngineEvent event;
      try
      {
         event = (OpenEngineEvent) eventType.getConstructor(OenContext.class).newInstance(oenContext);
      }
      catch (IllegalArgumentException e)
      {
         throw new IllegalArgumentException("Failed to construct instance of "+eventType.getName(), e);
      }
      catch (SecurityException e)
      {
         throw new IllegalArgumentException("Failed to construct instance of "+eventType.getName(), e);
      }
      catch (InstantiationException e)
      {
         throw new IllegalArgumentException("Failed to construct instance of "+eventType.getName(), e);
      }
      catch (IllegalAccessException e)
      {
         throw new IllegalArgumentException("Failed to construct instance of "+eventType.getName(), e);
      }
      catch (InvocationTargetException e)
      {
         throw new IllegalArgumentException("Failed to construct instance of "+eventType.getName(), e);
      }
      catch (NoSuchMethodException e)
      {
         throw new IllegalArgumentException("Failed to construct instance of "+eventType.getName(), e);
      }
      
      return event;
   }
   
   @Override
   protected void handleEvent(OpenEngineEvent event) throws OpenEngineException, InterruptedException
   {
      //do nothing by default
   }
   
   /**
    * A step which has been injected into a SubscriptionRegistry. Any exception which occurs during
    * the execution of the step handle method will be re-thrown upon the first call to the await
    * method
    * 
    * @author Brad Arndt
    */
   public static class InjectedStep extends BaseStep
   {
      private final OenEventSubscriptionRegistry registry;
      private final Step step;
      private final OpenEngineEvent event;
      private final EventSubscriptionFacet<Step, OpenEngineEvent> facet;
      protected CountDownLatch latch;
      protected int executionCount = 0;
      protected volatile int entryCount = 0;
      final protected ErrorCollector errorCollector;
      protected Throwable throwable = null;
      protected List<Thread> waitingThreads = new ArrayList<Thread>();
      
      InjectedStep(OenEventSubscriptionRegistry registry, Step step, OpenEngineEvent event, Integer subscriptionIndex, ErrorCollector errorCollector)
      {
         this.registry = registry;
         this.step = step;
         this.event = event;
         this.errorCollector = errorCollector;
         
         this.facet = new EventSubscriptionFacet<Step, OpenEngineEvent>(this, (OpenEngineEvent) event, subscriptionIndex);
         boolean success = registry.subscribe(facet, true);
         if(!success)
         {
            throw new RuntimeException("failed to subscribe to registry");
         }
      }
      
      /**
       * unsubscribe from the subscription
       */
      public void unsubscribe()
      {
         registry.unsubscribe(facet);
      }
      
      @Override
      public Class<?>[] getHandledEventTypes()
      {
         return new Class<?>[]{event.getClass()};
      }
      
      @Override
      public void handle(final OpenEngineEvent event) throws OpenEngineException, InterruptedException
      {
         entryCount++;
         
         try
         {
            step.handle(event);
         }
         catch(Throwable t)
         {
            errorCollector.collect(t);
         }
         finally
         {
            executionCount++;
            
            if(latch != null)
            {
               latch.countDown();
            }

            if(!errorCollector.isEmpty())
            {
               wakeWaitingThreads();
            }
         }
      }
      
      protected void wakeWaitingThreads()
      {
         for(Thread thread : waitingThreads)
         {
            thread.interrupt();
         }
      }
      
      /**
       * Blocks until the given number of step executions have occurred or until the timeout
       * elapses. If the timeout elapses before the specified number of step executions have
       * occurred, an exception will be thrown.  If any exceptions occur during the execution
       * of the step handle method, they will be re-thrown from this call
       * 
       * @param executionCount
       *           the desired number of step executions
       * @param timeout
       *           the max timeout in milliseconds
       */
      public void awaitExecutions(int executionCount, int timeout)
      {
         waitingThreads.add(Thread.currentThread());
         try
         {
            if(this.executionCount < executionCount)
            {         
               latch = new CountDownLatch(executionCount-this.executionCount);
               doWait(latch, timeout);
               latch = null;
            }
            
            errorCollector.assertEmpty();
               
            if(this.executionCount < executionCount)
            {
               throw new TimeoutException("Timed out waiting for execution, expected executions: "+executionCount+", actual executions: "+this.executionCount);
            }
         }
         finally
         {
            waitingThreads.remove(Thread.currentThread());
         }
      }
      
      protected void doWait(CountDownLatch latch, long timeout)
      {
         long startTime = System.currentTimeMillis();
         
         if(timeout > -1)
         {
            InterruptedException ie = null;
            do
            {
               ie = null;
               long elapsedWait = System.currentTimeMillis() - startTime;
               long remainingWait = timeout - elapsedWait;
               if(remainingWait > 0)
               {
                  try
                  {
                     latch.await(remainingWait, TimeUnit.MILLISECONDS);
                  }
                  catch (InterruptedException e)
                  {
                     ie = e;
                  }
               }
            }
            while(ie != null && errorCollector.isEmpty()); //if there are errors, wake the sleeping thread and let them propagate
         }
         else
         {
            InterruptedException ie = null;
            do
            {
               ie = null;
               try
               {
                  latch.await();
               }
               catch (InterruptedException e)
               {
                  ie = e;
               }
            }
            while(ie != null && errorCollector.isEmpty()); //if there are errors, wake the sleeping thread and let them propagate
         }
      }
      
      public int getExecutionCount()
      {
         return executionCount;
      }
      
      public int getEntryCount()
      {
         return entryCount;
      }
   }
   
   public static class BlockingInjectedStep extends InjectedStep
   {
      public static interface StepHandlerCallback
      {
         public void handle(OpenEngineEvent event);
      }
      
      private StepHandlerCallback callback;
      private final int timeout;
      private final long createTime;
      private final CountDownLatch awaitLatch;
      
      BlockingInjectedStep(OenEventSubscriptionRegistry registry, Step step, OpenEngineEvent event, Integer subscriptionIndex, ErrorCollector errorCollector, int timeout)
      {
         super(registry, step, event, subscriptionIndex, errorCollector);
         this.createTime = System.currentTimeMillis();
         this.timeout = timeout;
         this.awaitLatch = new CountDownLatch(1);
      }
      
      private void blockForAwait()
      {
         if(awaitLatch.getCount() > 0)
         {
            int remainingTimeout = this.timeout - (int)(System.currentTimeMillis()-createTime);
            if(remainingTimeout > 0)
            {
               doWait(awaitLatch, timeout);
            }
            
            if(awaitLatch.getCount() > 0)
            {
               throw new TimeoutException("Timed out waiting for await");
            }
         }
      }
      
      @Override
      public void handle(final OpenEngineEvent event) throws OpenEngineException, InterruptedException
      {
         blockForAwait();
         
         if(callback != null)
         {
            entryCount++;
            
            try
            {
               callback.handle(event);
            }
            catch(Throwable t)
            {
               errorCollector.collect(t);
            }
            finally
            {
               executionCount++;
               
               if(latch != null)
               {
                  latch.countDown();
               }

               if(!errorCollector.isEmpty())
               {
                  wakeWaitingThreads();
               }
            }
         }
         else
         {
            super.handle(event);
         }
      }
      
      public void awaitExecutions(int executionCount, int timeout, StepHandlerCallback callback)
      {
         this.callback = callback;
         
         //release the blocking step handle thread
         awaitLatch.countDown();
         
         super.awaitExecutions(executionCount, timeout);
      }
      
      @Override
      public void awaitExecutions(int executionCount, int timeout)
      {
         throw new IllegalArgumentException("Use awaitExecutions(int executionCount, StepHandlerCallback callback) instead");
      }
   }
   
   public static class ErrorCollector
   {
      private Map<Throwable, StackTraceElement[]> errors = new TreeMap<Throwable, StackTraceElement[]>();
      
      public void collect(Throwable t)
      {
         errors.put(t, Thread.currentThread().getStackTrace());
      }
      
      public boolean isEmpty()
      {
         return errors.size() == 0;
      }
      
      public void assertEmpty()
      {
         if(errors.size() > 0)
         {
            StringBuilder errorString = new StringBuilder("Received Errors: ");
            for(Entry<Throwable, StackTraceElement[]> error : errors.entrySet())
            {
               if(error.getKey() instanceof AssertionError)
               {
                  //if there is an assertion error, just re-throw it
                  throw (AssertionError)error.getKey();
               }
               
               //otherwise, collect all into a string and fail once below
               errorString.append("\n").append(toString(error));
            }
            
            errors.clear();
            Assert.fail(errorString.toString());
         }
      }
      
      private String toString(Entry<Throwable, StackTraceElement[]> error)
      {
         StringBuilder builder = new StringBuilder(error.getKey().getClass().getSimpleName()).append(": ").append(error.getKey().getMessage());
         
         if(error.getValue() != null)
         {
            for(StackTraceElement element : error.getValue())
            {
               builder.append("\n    ").append(element.toString());
            }
         }
         
         return builder.toString();
      }
   }
   
   public static class TimeoutException extends RuntimeException
   {
      private static final long serialVersionUID = 1701090833443476457L;
      
      public TimeoutException(String message)
      {
         super(message);
      }
   }
}
