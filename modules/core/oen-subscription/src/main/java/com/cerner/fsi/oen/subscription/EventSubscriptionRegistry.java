package com.cerner.fsi.oen.subscription;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.subscription.EventSubscriptionFacet.FacetSequenceComparator;
import com.cerner.fsi.oen.subscription.SubscribableEvent.SubscriptionKey;
import com.cerner.fsi.oen.subscription.i18n.OenSubscriptionI18n;

public class EventSubscriptionRegistry<S extends EventSubscriber, E extends SubscribableEvent>
{
   private static final Logger log = LoggerFactory.getLogger(EventSubscriptionRegistry.class);

   private final Map<SubscribableEvent.SubscriptionKey, List<EventSubscription<S, E>>> registeredSubscriptions = new ConcurrentHashMap<SubscribableEvent.SubscriptionKey, List<EventSubscription<S, E>>>();

   private Collection<EventSubscriptionRegistryListener<S, E>> listeners = new LinkedList<EventSubscriptionRegistryListener<S, E>>();

   public synchronized void subscribe(final EventSubscriptionFacet<S, E> facet, boolean insert) throws EventSubscriptionException
   {
      doSubscribe(facet, insert);
      
      invokeListenersOnSubscribe(facet);

      for (S subscriber : facet.getSubscribers())
      {
         subscriber.registerSubscription(facet.getEvent().getSubscriptionKey());
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenSubscriptionI18n.get("oen.subscription.subscribe", facet.getEvent().getSubscriptionKey(), this));
      }
   }
   
   public synchronized void subscribe(final SubscriptionObject<S, E> subscription) throws EventSubscriptionException
   {
      if (subscription instanceof EventSubscriptionFacet)
      {
         subscribe((EventSubscriptionFacet<S, E>) subscription, false);
         return;
      }

      doSubscribe((EventSubscription<S, E>) subscription);

      invokeListenersOnSubscribe(subscription);

      for (S subscriber : subscription.getSubscribers())
      {
         subscriber.registerSubscription(subscription.getEvent().getSubscriptionKey());
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenSubscriptionI18n.get("oen.subscription.subscribe", subscription.getEvent().getSubscriptionKey(), this));
      }
   }

   private void doSubscribe(EventSubscription<S, E> subscription) throws EventSubscriptionException
   {
      E event = subscription.getEvent();
      SubscribableEvent.SubscriptionKey key = event.getSubscriptionKey();

      EventSubscription<S, E> registeredSubscription = getSubscription(key, true);
      if (registeredSubscription != null)
      {
         unsubscribe(registeredSubscription);
      }

      for (EventSubscriptionFacet<S, E> facet : subscription.getFacets())
      {
         checkHandled(event, facet.getSubscriber());
      }

      registeredSubscription = new EventSubscription<S, E>(subscription.getEvent(), subscription.isBroadcastNotification());
      addSubscriptionToRegisteredKeyGroup(registeredSubscription);

      List<EventSubscriptionFacet<S, E>> facets = subscription.getFacets();

      Collections.sort(facets, new FacetSequenceComparator<S, E>());

      for (EventSubscriptionFacet<S, E> facet : facets)
      {
         addFacetToSubscription(registeredSubscription, facet, false);
      }
   }

   private void doSubscribe(EventSubscriptionFacet<S, E> facet, boolean insert) throws EventSubscriptionException
   {
      E event = facet.getEvent();

      checkHandled(event, facet.getSubscriber());

      SubscriptionKey key = event.getSubscriptionKey();

      // Use "or" logic when subscribing facets, so that the facet is added to all literals and
      // wildcards that match.
      List<EventSubscription<S, E>> subscriptions = getSubscriptions(key, false);

      // Compare each match in the opposite direction ensure that literal property facets don't
      // match wildcard subscriptions, so the literals will create new subscriptions.
      for (Iterator<EventSubscription<S, E>> subscriptionsIt = subscriptions.iterator(); subscriptionsIt.hasNext();)
      {
         EventSubscription<S, E> subscription = subscriptionsIt.next();
         if (!subscription.getEvent().compareSubscriptionProperties(facet.getEvent()))
         {
            subscriptionsIt.remove();
         }
      }

      // Create a new subscription if the facet matched none.
      if (subscriptions.size() == 0)
      {
         EventSubscription<S, E> subscription = new EventSubscription<S, E>(event);
         addSubscriptionToRegisteredKeyGroup(subscription);
         addFacetToSubscription(subscription, facet, insert);
      }
      // Otherwise add the facet to the subscriptions.
      else
      {
         for (Iterator<EventSubscription<S, E>> subscriptionsIt = subscriptions.iterator(); subscriptionsIt.hasNext();)
         {
            EventSubscription<S, E> subscription = subscriptionsIt.next();
            addFacetToSubscription(subscription, facet, insert);
         }
      }
   }

   private void addSubscriptionToRegisteredKeyGroup(EventSubscription<S, E> subscription)
   {
      E event = subscription.getEvent();
      SubscriptionKey key = event.getSubscriptionKey();

      List<EventSubscription<S, E>> registeredSubscriptionsByKey = registeredSubscriptions.get(key);
      if (registeredSubscriptionsByKey == null)
      {
         registeredSubscriptions.put(key, new ArrayList<EventSubscription<S, E>>(Collections.singleton(subscription)));
      }
      else
      {
         registeredSubscriptionsByKey.add(subscription);

         Collections.sort(registeredSubscriptionsByKey, new Comparator<EventSubscription<S, E>>()
         {
            public int compare(EventSubscription<S, E> s1, EventSubscription<S, E> s2)
            {
               return countNulls(s1.getEvent().getSubscriptionKey().getSubscriptionProperties())
                     - countNulls(s2.getEvent().getSubscriptionKey().getSubscriptionProperties());
            };

            private int countNulls(Map<String, String> props)
            {
               int nullCount = 0;
               for (String prop : props.values())
               {
                  if (prop == null)
                  {
                     nullCount++;
                  }
               }
               return nullCount;
            }
         });
      }
   }

   private void addFacetToSubscription(EventSubscription<S, E> subscription, EventSubscriptionFacet<S, E> facet, boolean insert)
         throws UnhandledEventTypeException
   {
      List<EventSubscriptionFacet<S, E>> existingFacets = subscription.getFacets();

      Integer sequence = facet.getSequence();
      int size = existingFacets.size();

      if (sequence == null || sequence > size)
      {
         sequence = size;
      }
      else if (sequence < 0)
      {
         sequence = size + sequence;
         if(sequence < 0)
         {
            sequence = 0;
         }
      }

      if (sequence < size)
      {
         if(!insert)
         {
            EventSubscriptionFacet<S, E> existingFacet = existingFacets.get(sequence);
            if (existingFacet != null)
            {
               existingFacets.remove((int) sequence);
            }
         }
      }

      EventSubscriptionFacet<S, E> newFacet = facet.clone();
      newFacet.setSequence(sequence);

      existingFacets.add(sequence, newFacet);

      if (sequence != size)
      {
         resequence(sequence, existingFacets);
      }
   }

   public synchronized void unsubscribe(final SubscriptionObject<S, E> subscription) throws EventSubscriptionException
   {
      if (subscription instanceof EventSubscription)
      {
         unsubscribe((EventSubscription<S, E>) subscription);
      }
      else
      {
         unsubscribe((EventSubscriptionFacet<S, E>) subscription);
      }

      SubscriptionKey key = subscription.getEvent().getSubscriptionKey();

      invokeListenersOnUnsubscribe(subscription);

      for (S subscriber : subscription.getSubscribers())
      {
         subscriber.unregisterSubscription(key);
      }

      if (log.isTraceEnabled())
      {
         log.trace(OenSubscriptionI18n.get("oen.subscription.unsubscribe", subscription.getEvent().getSubscriptionKey(), this));
      }
   }

   private synchronized void unsubscribe(EventSubscription<S, E> subscription) throws EventSubscriptionException
   {
      E event = subscription.getEvent();
      SubscriptionKey key = event.getSubscriptionKey();

      EventSubscription<S, E> existingSubscription = getSubscription(key, true);
      if (existingSubscription == null)
      {
         throw new NonexistentEventSubscriptionException();
      }

      registeredSubscriptions.get(key).remove(existingSubscription);
   }

   private synchronized void unsubscribe(EventSubscriptionFacet<S, E> facet) throws EventSubscriptionException
   {
      E event = facet.getEvent();

      SubscriptionKey key = event.getSubscriptionKey();

      // Use "or" logic when subscribing facets, so that the facet is removed from all literals and
      // wildcards that match.
      List<EventSubscription<S, E>> subscriptions = getSubscriptions(key, false);

      // Compare each match in the opposite direction ensure that literal property facets don't
      // match wildcard subscriptions, so that literals won't unsubscribe wildcards.
      for (Iterator<EventSubscription<S, E>> subscriptionsIt = subscriptions.iterator(); subscriptionsIt.hasNext();)
      {
         EventSubscription<S, E> subscription = subscriptionsIt.next();
         if (!subscription.getEvent().compareSubscriptionProperties(facet.getEvent()))
         {
            subscriptionsIt.remove();
         }
      }

      int removedFacetCount = 0;

      for (Iterator<EventSubscription<S, E>> subscriptionsIt = subscriptions.iterator(); subscriptionsIt.hasNext();)
      {
         EventSubscription<S, E> subscription = subscriptionsIt.next();

         List<EventSubscriptionFacet<S, E>> facets = subscription.getFacets();

         EventSubscriptionFacet<S, E> facetToRemove = null;

         if (facets.size() > 0)
         {
            if (facet.getSequence() == null)
            {
               for (EventSubscriptionFacet<S, E> f : facets)
               {
                  if (facet.equals(f))
                  {
                     facetToRemove = f;
                     break;
                  }
               }
            }
            else
            {
               int i = Math.min(facets.size() - 1, facet.getSequence());
               facet = facet.clone();
               facet.setSequence(null);
               do
               {
                  EventSubscriptionFacet<S, E> f = facets.get(i);
                  if (facet.equals(f))
                  {
                     facetToRemove = f;
                     break;
                  }
               } while (i-- > 0);
            }
         }

         if (facetToRemove == null)
         {
            continue;
         }

         removedFacetCount++;

         int sequence = facetToRemove.getSequence();

         // Clone the subscription to prevent concurrent modification of the facets.
         subscription = subscription.clone();
         facets = subscription.getFacets();

         facets.remove(facetToRemove);
         resequence(sequence, facets);

         // Overwrite the previous subscription with the cloned subscription.
         doSubscribe(subscription);
      }

      if (removedFacetCount == 0)
      {
         throw new NonexistentEventSubscriptionException();
      }
   }

   public void clear()
   {
      registeredSubscriptions.clear();
   }

   public synchronized EventSubscription<S, E> getSubscription(E subscribableEvent)
   {
      return getSubscription(subscribableEvent.getSubscriptionKey(), false);
   }

   private EventSubscription<S, E> getSubscription(SubscriptionKey subscriptionKey, boolean and)
   {
      List<EventSubscription<S, E>> subscriptions = getSubscription0(subscriptionKey, and, true);
      return subscriptions.size() > 0 ? subscriptions.get(0) : null;
   }

   private List<EventSubscription<S, E>> getSubscriptions(SubscriptionKey subscriptionKey, boolean and)
   {
      return getSubscription0(subscriptionKey, and, false);
   }

   private List<EventSubscription<S, E>> getSubscription0(SubscriptionKey subscriptionKey, boolean and, boolean firstOnly)
   {
      Collection<EventSubscription<S, E>> keyGroupSubscriptions = registeredSubscriptions.get(subscriptionKey);

      List<EventSubscription<S, E>> matchedSubscriptions = new LinkedList<EventSubscription<S, E>>();

      if (keyGroupSubscriptions != null)
      {
         for (EventSubscription<S, E> subscription : keyGroupSubscriptions)
         {
            // "And" logic means that subscription properties must match in both directions. This is
            // used when subscribing, unsubscribing, and overwriting subscriptions, so that wildcard
            // subscriptions won't match literals and overwrite them rather than becoming separate
            // subscriptions in their own right, and visa-versa.
            if (and)
            {
               if (subscriptionKey.event.compareSubscriptionProperties(subscription.getEvent())
                     && subscription.getEvent().compareSubscriptionProperties(subscriptionKey.event))
               {
                  matchedSubscriptions.add(subscription);
                  if (firstOnly)
                  {
                     break;
                  }
               }
            }
            // "Or" logic means that the subscription can match in either direction. This is used
            // when retrieving subscriptions from the registry, so that wildcard subscription
            // properties will match literal subscriptions in the registry, or visa-versa.
            else
            {
               if (subscriptionKey.event.compareSubscriptionProperties(subscription.getEvent())
                     || subscription.getEvent().compareSubscriptionProperties(subscriptionKey.event))
               {
                  matchedSubscriptions.add(subscription);
                  if (firstOnly)
                  {
                     break;
                  }
               }
            }
         }
      }

      return matchedSubscriptions;
   }

   public synchronized Collection<EventSubscription<S, E>> getAllSubscriptions()
   {
      Collection<EventSubscription<S, E>> allSubscriptions = new ArrayList<EventSubscription<S, E>>();

      for (Collection<EventSubscription<S, E>> subscriptions : registeredSubscriptions.values())
      {
         allSubscriptions.addAll(subscriptions);
      }

      return allSubscriptions;
   }

   public synchronized void addListener(EventSubscriptionRegistryListener<S, E> listener)
   {
      listeners.add(listener);
   }

   public synchronized void removeListener(EventSubscriptionRegistryListener<S, E> listener)
   {
      listeners.remove(listener);
   }

   private void invokeListenersOnSubscribe(SubscriptionObject<S, E> subscription)
   {
      for (EventSubscriptionRegistryListener<S, E> listener : listeners)
      {
         listener.onSubscribe(subscription);
      }
   }

   private void invokeListenersOnUnsubscribe(SubscriptionObject<S, E> subscription)
   {
      for (EventSubscriptionRegistryListener<S, E> listener : listeners)
      {
         listener.onUnsubscribe(subscription);
      }
   }

   private void checkHandled(E event, S subscriber) throws UnhandledEventTypeException
   {
      if (subscriber == null)
      {
         return;
      }

      boolean handled = false;

      for (Class<?> type : subscriber.getHandledEventTypes())
      {
         if (type.isInstance(event))
         {
            handled = true;
            break;
         }
      }

      if (!handled)
      {
         throw new UnhandledEventTypeException();
      }
   }

   private void resequence(int startIdx, List<EventSubscriptionFacet<S, E>> facets)
   {
      for (int i = startIdx, len = facets.size(); i < len; i++)
      {
         EventSubscriptionFacet<S, E> f = facets.get(i);
         f.setSequence(i);
      }
   }

   public String toString()
   {
      StringBuilder subscriptionsString = new StringBuilder();

      subscriptionsString.append("[\n");
      for (EventSubscription<S, E> subscription : getAllSubscriptions())
      {
         subscriptionsString.append(subscription);
         subscriptionsString.append("\n");
      }
      subscriptionsString.append("]");

      return subscriptionsString.toString();
   }
}
