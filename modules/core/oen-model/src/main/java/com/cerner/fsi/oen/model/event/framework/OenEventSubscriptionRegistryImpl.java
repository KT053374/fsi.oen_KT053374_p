package com.cerner.fsi.oen.model.event.framework;

import java.util.ArrayList;
import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.subscription.EventSubscription;
import com.cerner.fsi.oen.subscription.EventSubscriptionException;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;
import com.cerner.fsi.oen.subscription.EventSubscriptionRegistry;
import com.cerner.fsi.oen.subscription.SubscriptionObject;

public class OenEventSubscriptionRegistryImpl implements OenEventSubscriptionRegistry
{
   private static final Logger log = LoggerFactory.getLogger(OenEventSubscriptionRegistry.class);

   protected final Class<? extends OpenEngineEvent> eventClass;

   protected final String loggingContext;

   protected final String subscriptionContextName;

   protected final EventSubscriptionRegistry<Step, OpenEngineEvent> registry = new EventSubscriptionRegistry<Step, OpenEngineEvent>();

   protected OenEventSubscriptionRegistry parentRegistry;

   public OenEventSubscriptionRegistryImpl(Class<? extends OpenEngineEvent> eventClass, String subscriptionContextName)
   {
      this.eventClass = eventClass;
      this.loggingContext = getLoggingContext(eventClass);
      this.subscriptionContextName = subscriptionContextName;
   }

   @Override
   public Collection<EventSubscription<Step, OpenEngineEvent>> getAllSubscriptions(boolean includeParents)
   {
      Collection<EventSubscription<Step, OpenEngineEvent>> subscriptions;

      if (includeParents && parentRegistry != null && parentRegistry instanceof MergableOenEventSubscriptionRegistry)
      {
         subscriptions = ((MergableOenEventSubscriptionRegistry) parentRegistry).mergeSubscriptions(this);
      }
      else
      {
         subscriptions = new ArrayList<EventSubscription<Step, OpenEngineEvent>>(registry.getAllSubscriptions());
      }

      return subscriptions;
   }

   @Override
   public EventSubscription<Step, OpenEngineEvent> getSubscription(OpenEngineEvent event)
   {
      EventSubscription<Step, OpenEngineEvent> subscription = registry.getSubscription(event);

      if (subscription == null && parentRegistry != null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.subscription.using_parent", loggingContext, subscriptionContextName,
                  event.getSubscriptionKey()));
         }

         subscription = parentRegistry.getSubscription(event);
      }

      if (subscription != null)
      {
         if (event instanceof OpenEngineException)
         {
            OpenEngineException exception = (OpenEngineException) event;

            // If the exception's try count is greater than the retrieved subscription's try count,
            // discard the subscription.
            if (exception.getTryCount() > ((OpenEngineException) subscription.getEvent()).getTryCount())
            {
               subscription = null;
            }
         }
      }

      return subscription;
   }

   @Override
   public boolean isSubscribable(SubscriptionObject<Step, OpenEngineEvent> subscription)
   {
      return eventClass.isAssignableFrom(subscription.getEvent().getClass());
   }

   @Override
   public boolean subscribe(SubscriptionObject<Step, OpenEngineEvent> subscription)
   {
      if (!isSubscribable(subscription))
      {
         throw new IllegalArgumentException(OenCommonI18n.get("oen.subscription.err.subscribe.incompatible_event", loggingContext,
               subscriptionContextName, subscription.getEvent().getClass().getName()));
      }

      try
      {
         registry.subscribe(subscription);
      }
      catch (EventSubscriptionException ese)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenCommonI18n.get("oen.subscription.err.subscribe.exception", loggingContext, subscriptionContextName,
                  subscription.getSubscribers(), subscription.getEvent().getSubscriptionKey()), ese);
         }

         return false;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get("oen.subscription.subscribe.success", loggingContext, subscriptionContextName,
               subscription.getSubscribers(), subscription.getEvent().getSubscriptionKey()));
      }

      return true;
   }

   @Override
   public boolean subscribe(EventSubscriptionFacet<Step, OpenEngineEvent> facet, boolean insert)
   {
      if (!isSubscribable(facet))
      {
         throw new IllegalArgumentException(OenCommonI18n.get("oen.subscription.err.subscribe.incompatible_event", loggingContext,
               subscriptionContextName, facet.getEvent().getClass().getName()));
      }

      try
      {
         registry.subscribe(facet, insert);
      }
      catch (EventSubscriptionException ese)
      {
         if (log.isErrorEnabled())
         {
            log.error(
                  OenCommonI18n.get("oen.subscription.err.subscribe.exception", loggingContext, subscriptionContextName,
                        facet.getSubscribers(), facet.getEvent().getSubscriptionKey()), ese);
         }

         return false;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get("oen.subscription.subscribe.success", loggingContext, subscriptionContextName,
               facet.getSubscribers(), facet.getEvent().getSubscriptionKey()));
      }

      return true;
   }

   @Override
   public boolean unsubscribe(SubscriptionObject<Step, OpenEngineEvent> subscription)
   {
      if (!isSubscribable(subscription))
      {
         throw new IllegalArgumentException(OenCommonI18n.get("oen.subscription.err.unsubscribe.incompatible_event",
               loggingContext, subscriptionContextName, subscription.getEvent().getClass().getName()));
      }

      try
      {
         registry.unsubscribe(subscription);
      }
      catch (EventSubscriptionException ese)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenCommonI18n.get("oen.subscription.err.unsubscribe.exception", loggingContext, subscriptionContextName,
                  subscription.getSubscribers(), subscription.getEvent().getSubscriptionKey()), ese);
         }

         return false;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get("oen.subscription.unsubscribe.success", loggingContext, subscriptionContextName,
               subscription.getSubscribers(), subscription.getEvent().getSubscriptionKey()));
      }

      return true;
   }

   @Override
   public Class<? extends OpenEngineEvent> getEventClass()
   {
      return eventClass;
   }

   @Override
   public void clear()
   {
      clearSubscriptions();
   }

   @Override
   public void clearSubscriptions()
   {
      registry.clear();
   }

   public OenEventSubscriptionRegistry getParentRegistry()
   {
      return parentRegistry;
   }

   public void setParentRegistry(OenEventSubscriptionRegistry parentRegistry)
   {
      this.parentRegistry = parentRegistry;
   }

   @Override
   public String toString()
   {
      return "OenEventSubscriptionRegistryImpl{registry=" + registry + ", parentRegistry=" + parentRegistry + "}";
   }

   private String getLoggingContext(Class<? extends OpenEngineEvent> eventClass)
   {
      if (ChannelLevelEvent.class.isAssignableFrom(eventClass))
      {
         return OenCommonI18n.get("oen.comchannel");
      }
      else if (EndpointLevelEvent.class.isAssignableFrom(eventClass))
      {
         return OenCommonI18n.get("oen.endpoint");
      }
      else if (OpenEngineEvent.class.isAssignableFrom(eventClass))
      {
         return OenCommonI18n.get("oen.endpoint");
      }
      else
      {
         return "";
      }
   }
}
