package com.cerner.fsi.oen.model.router;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.HasDescribedProperties;
import com.cerner.fsi.oen.common.state.IsModified;
import com.cerner.fsi.oen.common.state.NameableUtils;
import com.cerner.fsi.oen.model.OenModuleBoundary;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.MessageNotSentException;
import com.cerner.fsi.oen.model.message.SendException;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.router.filter.RouteFilter;
import com.cerner.fsi.oen.model.router.filter.RouteFilterException;

public abstract class BaseRouter<P extends RouterProperties> implements Router<P>, HasDescribedProperties, IsModified
{
   protected final Logger log = LoggerFactory.getLogger(getClass());

   private final String name;

   private volatile boolean modified;

   private volatile RouterState routerState = RouterState.INACTIVE;

   private volatile int activeRoutingCount;

   private volatile P routerProperties;

   protected volatile P activeRouterProperties;

   private final OenLock channelLock;

   private final Condition notRouting;

   private final ComChannel comChannel;

   private final ClassLoader classLoader;

   public BaseRouter()
   {
      this(null, true);
   }

   public BaseRouter(ComChannel comChannel)
   {
      this(comChannel, false);
   }

   private BaseRouter(ComChannel comChannel, boolean anonymous)
   {
      if (!anonymous)
      {
         if (comChannel == null)
         {
            throw new NullPointerException("comChannel");
         }
         if (comChannel.getName() == null)
         {
            throw new IllegalStateException(OenModelI18n.get("oen.router.err.no_comchannel_name"));
         }

         this.comChannel = comChannel;

         name = "{Rtr-" + getType().getSimpleName() + ":" + comChannel.getName() + "}";
         channelLock = comChannel.getLock();
         notRouting = channelLock.newCondition();
      }
      else
      {
         this.comChannel = null;
         name = null;
         channelLock = new OenLock();
         notRouting = null;
      }

      classLoader = getClass().getClassLoader();

      routerProperties = initRouterProperties();
   }

   protected abstract P initRouterProperties();

   @Override
   public void activate()
   {
      final Lock channelLock = comChannel.getLock();
      channelLock.lock();
      try
      {
         if (comChannel == null)
         {
            assert name == null : "An anonymous router must be one that was constructed without a comchannel.";

            throw new IllegalStateException(OenModelI18n.get("oen.router.err.activate_no_name"));
         }

         final P activeRouterProperties = initActiveRouterProperties();

         try
         {
            OenModuleBoundary.execute(new Callable<Object>()
            {
               @Override
               public Object call()
               {
                  doActivate(activeRouterProperties);
                  return null;
               }
            }, classLoader);
         }
         catch (Exception e)
         {
            // TODO router exception framework?
            throw new RuntimeException(e);
         }

         this.activeRouterProperties = activeRouterProperties;

         if (log.isTraceEnabled())
         {
            log.trace("[activeRouterProperties = " + activeRouterProperties + "]");
         }

         changeState(RouterState.IDLE);
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @SuppressWarnings("unchecked")
   private P initActiveRouterProperties()
   {
      assert channelLock.isHeldByCurrentThread() : "Calling thread must hold the channel lock.";

      return (P) routerProperties.clone();
   }

   protected abstract void doActivate(P activeRouterProperties);

   @Override
   public boolean route(final FlowMessageContext messageContext, final RouteFilter... routeFilters) throws RouteException,
         InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.router.route", getName(), messageContext.getName()));
      }

      final Lock channelLock = comChannel.getLock();
      channelLock.lock();
      try
      {
         if (!isActive())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.router.err.not_active", getName(), messageContext.getName()));
            }

            return false;
         }

         activeRoutingCount++;

         if (log.isTraceEnabled())
         {
            log.trace("[activeRoutingCount = " + activeRoutingCount + "]");
         }

         if (!isRouting())
         {
            changeState(RouterState.ROUTING);
         }
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isTraceEnabled())
      {
         log.trace("[messageContext = " + messageContext + "]");
         log.trace("[routeFilters = " + routeFilters + "]");
      }

      RouteException exception = null;

      try
      {
         filterRouteList(messageContext, routeFilters);
         performRoute(messageContext);
      }
      catch (RouteException e)
      {
         exception = e;
      }

      if (exception == null)
      {
         handle(new RouteEvent(messageContext));
      }

      channelLock.lock();
      try
      {
         activeRoutingCount--;

         if (log.isTraceEnabled())
         {
            log.trace("[activeRoutingCount = " + activeRoutingCount + "]");
         }

         if (activeRoutingCount == 0)
         {
            changeState(RouterState.IDLE);
            notRouting.signalAll();
         }

         if (exception != null)
         {
            throw exception;
         }
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.router.route.success", getName(), messageContext.getName()));
      }

      return true;
   }

   @Override
   public void handle(RouteEvent event) throws InterruptedException
   {
      comChannel.getOenContext().getStepManager().submitEvent(event);
   }

   private void filterRouteList(final FlowMessageContext messageContext, final RouteFilter... routeFilters)
         throws RouteFilterException
   {
      final RouteList routeList = messageContext.getRouteList();

      if (routeFilters != null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.router.filtering_destinations", getName(),
                  NameableUtils.listNames(routeList.getDestinationEndpoints()), Arrays.asList(routeFilters)));
         }

         for (RouteFilter filter : routeFilters)
         {
            filter.filterRouteList(routeList);
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.router.filtered_destinations", getName(),
               NameableUtils.listNames(routeList.getDestinationEndpoints())));
      }
   }

   private void performRoute(final FlowMessageContext messageContext) throws RouteException, InterruptedException
   {
      final List<Route> routes = messageContext.getRouteList().getRoutes();

      try
      {
         OenModuleBoundary.execute(new Callable<Object>()
         {
            @Override
            public Object call() throws Exception
            {
               doRoute(messageContext.getMessageHeaders(), messageContext.getMessagePayload(), routes);
               return null;
            }
         }, classLoader);
      }
      catch (InterruptedException e)
      {
         throw e;
      }
      catch (SendException e)
      {
         RouteException routeException = new RouteException(e, messageContext);
         routeException.getExceptionCascade().add(e);
         throw routeException;
      }
      catch (Exception e)
      {
         throw new RouteException(e, messageContext);
      }

      if (isAllowPartialRouting())
      {
         // Check routes for send exceptions.

         List<SendException> sendExceptions = new LinkedList<SendException>();
         for (Route route : routes)
         {
            SendException sendException = route.getSendException();
            if (sendException != null)
            {
               sendExceptions.add(sendException);
            }
         }

         if (sendExceptions.size() > 0)
         {
            throw new PartialRouteException(messageContext, sendExceptions);
         }
      }
   }

   protected abstract void doRoute(MessageHeaders messageHeaders, MessagePayload<?> messagePayload, List<Route> routes)
         throws RouteException, SendException, MessageNotSentException, InterruptedException;

   @Override
   public void inactivate()
   {
      final Lock channelLock = comChannel.getLock();
      channelLock.lock();
      try
      {
         changeState(RouterState.INACTIVATING);

         try
         {
            OenModuleBoundary.execute(new Callable<Object>()
            {
               @Override
               public Object call()
               {
                  doInactivate();
                  return null;
               }
            }, classLoader);
         }
         catch (Exception e)
         {
            throw new RuntimeException(e);
         }

         activeRouterProperties = null;

         changeState(RouterState.INACTIVE);
      }
      finally
      {
         channelLock.unlock();
      }
   }

   protected abstract void doInactivate();

   @Override
   public String getName()
   {
      return name;
   }

   @Override
   public boolean isModified()
   {
      return modified;
   }

   @Override
   public void setModified(boolean modified)
   {
      this.modified = modified;
   }

   @Override
   @SuppressWarnings("unchecked")
   public P getRouterProperties()
   {
      channelLock.lock();
      try
      {
         return (P) routerProperties.clone();
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   @SuppressWarnings("unchecked")
   public void setRouterProperties(RouterProperties routerProperties)
   {
      channelLock.lock();
      try
      {
         if (routerProperties != null && !routerProperties.equals(this.routerProperties))
         {
            this.routerProperties = (P) routerProperties.clone();
            modified = true;

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.router.properties_modified", name, routerProperties));
            }
         }
      }
      finally
      {
         channelLock.unlock();
      }
   }

   @Override
   public String getDefaultRouteScript()
   {
      return getDescriptor().getDefaultRouteScript();
   }

   @Override
   public boolean isAllowPartialRouting()
   {
      return getDescriptor().isAllowPartialRouting();
   }

   protected RouterDescriptor getDescriptor()
   {
      return activeRouterProperties != null ? activeRouterProperties : routerProperties;
   }

   @Override
   public DescribedProperties getDescribedProperties()
   {
      return getRouterProperties();
   }

   @Override
   public RouterState getState()
   {
      return routerState;
   }

   @Override
   public boolean isActive()
   {
      return routerState.active;
   }

   @Override
   public boolean isIdle()
   {
      return RouterState.IDLE.equals(routerState);
   }

   @Override
   public boolean isRouting()
   {
      return RouterState.ROUTING.equals(routerState);
   }

   @Override
   public boolean isInactivating()
   {
      return RouterState.INACTIVATING.equals(routerState);
   }

   @Override
   public boolean isInactive()
   {
      return RouterState.INACTIVE.equals(routerState);
   }

   @Override
   public int getActiveRoutingCount()
   {
      return activeRoutingCount;
   }

   @Override
   @SuppressWarnings("unchecked")
   public Class<? extends Router<P>> getType()
   {
      return (Class<? extends Router<P>>) getClass();
   }

   @Override
   public ComChannel getComChannel()
   {
      return comChannel;
   }

   private void changeState(RouterState newState)
   {
      assert channelLock.isHeldByCurrentThread() : "Calling thread must hold the channel lock.";

      RouterState oldState;

      channelLock.lock();
      try
      {
         oldState = routerState;
         routerState = newState;
      }
      finally
      {
         channelLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.router.state_change", getName(), OenModelI18n.get("oen.router.state." + oldState.name()),
               OenModelI18n.get("oen.router.state." + newState.name())));
      }
   }
}
