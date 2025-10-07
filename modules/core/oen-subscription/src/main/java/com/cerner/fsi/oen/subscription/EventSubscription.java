package com.cerner.fsi.oen.subscription;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import com.cerner.fsi.oen.subscription.EventSubscriptionFacet.FacetSequenceComparator;

public class EventSubscription<S extends EventSubscriber, E extends SubscribableEvent> implements SubscriptionObject<S, E>
{
   private final E event;

   private boolean broadcastNotification;

   private List<EventSubscriptionFacet<S, E>> facets = new LinkedList<EventSubscriptionFacet<S, E>>();

   public EventSubscription(E event)
   {
      this(event, true);
   }

   public EventSubscription(E event, boolean broadcastNotification)
   {
      this.event = event;
      this.broadcastNotification = broadcastNotification;
   }

   public E getEvent()
   {
      return event;
   }

   public boolean isBroadcastNotification()
   {
      return broadcastNotification;
   }

   public void setBroadcastNotification(boolean broadcastNotification)
   {
      this.broadcastNotification = broadcastNotification;
   }

   public List<EventSubscriptionFacet<S, E>> getFacets()
   {
      return facets;
   }

   public List<S> getSubscribers()
   {
      List<S> subscribers = new ArrayList<S>(facets.size());
      for (EventSubscriptionFacet<S, E> facet : facets)
      {
         subscribers.add(facet.getSubscriber());
      }

      return subscribers;
   }

   public EventSubscription<S, E> clone()
   {
      EventSubscription<S, E> clone = new EventSubscription<S, E>(this.event, this.broadcastNotification);

      for (EventSubscriptionFacet<S, E> facet : facets)
      {
         clone.facets.add(facet.clone());
      }

      return clone;
   }

   public String toString()
   {
      StringBuilder subscriptionString = new StringBuilder();

      subscriptionString.append(event.getSubscriptionKey());
      subscriptionString.append(" -> ");

      List<EventSubscriptionFacet<S, E>> facets = new LinkedList<EventSubscriptionFacet<S, E>>(this.facets);
      Collections.sort(facets, new FacetSequenceComparator<S, E>());

      for (int i = 0; i < facets.size(); i++)
      {
         EventSubscriptionFacet<S, E> facet = facets.get(i);
         subscriptionString.append("[" + facet.getSequence() + ": " + facet.getSubscriber()
               + " (" + facet.getWorkPool() + ")]");
         if (i < facets.size() - 1)
            subscriptionString.append(",");
      }

      subscriptionString.append("}");

      return subscriptionString.toString();
   }
}
