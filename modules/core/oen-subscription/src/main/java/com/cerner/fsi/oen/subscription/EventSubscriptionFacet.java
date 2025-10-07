package com.cerner.fsi.oen.subscription;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EventSubscriptionFacet<S extends EventSubscriber, E extends SubscribableEvent> implements SubscriptionObject<S, E>
{
   private E event;

   private S subscriber;

   private Integer sequence;

   private String workPool;

   public EventSubscriptionFacet(S subscriber, E event)
   {
      this(subscriber, event, (Integer) null);
   }

   public EventSubscriptionFacet(S subscriber, E event, Integer sequence)
   {
      this(subscriber, event, sequence, null);
   }

   public EventSubscriptionFacet(S subscriber, E event, String workPool)
   {
      this(subscriber, event, null, workPool);
   }

   public EventSubscriptionFacet(S subscriber, E event, Integer sequence, String workPool)
   {
      this.subscriber = subscriber;
      this.event = event;
      this.sequence = sequence;
      this.workPool = workPool;
   }

   public E getEvent()
   {
      return event;
   }

   public void setEvent(E event)
   {
      this.event = event;
   }

   public S getSubscriber()
   {
      return subscriber;
   }

   public List<S> getSubscribers()
   {
      List<S> subscribers = new ArrayList<S>(1);
      if (subscriber != null)
         subscribers.add(subscriber);
      return subscribers;
   }

   public void setSubscriber(S subscriber)
   {
      this.subscriber = subscriber;
   }

   public Integer getSequence()
   {
      return sequence;
   }

   public void setSequence(Integer sequence)
   {
      this.sequence = sequence;
   }

   public String getWorkPool()
   {
      return workPool;
   }

   public void setWorkPool(String workPool)
   {
      this.workPool = workPool;
   }

   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof EventSubscriptionFacet)
      {
         EventSubscriptionFacet<?, ?> that = (EventSubscriptionFacet<?, ?>) obj;

         if ((this.sequence == null || that.sequence == null || this.sequence.equals(that.sequence))
               && (this.subscriber.getName().equals(that.subscriber.getName()))
               && (this.event.getSubscriptionKey().equals(that.event.getSubscriptionKey()))
               && ((this.workPool == null && that.workPool == null) || (this.workPool != null && this.workPool
                     .equals(that.workPool))))
         {
            return true;
         }
      }

      return false;
   }

   public EventSubscriptionFacet<S, E> clone()
   {
      EventSubscriptionFacet<S, E> clone = new EventSubscriptionFacet<S, E>(subscriber, event, sequence, workPool);
      
      return clone;
   }

   public String toString()
   {
      StringBuilder facetString = new StringBuilder();

      facetString.append("[event = ");
      facetString.append(event);
      facetString.append(", sequence = ");
      facetString.append(sequence);
      facetString.append(", subscriber = ");
      facetString.append(subscriber);
      facetString.append(", workPool = ");
      facetString.append(workPool);
      facetString.append("]");

      return facetString.toString();
   }

   public static class FacetSequenceComparator<S extends EventSubscriber, E extends SubscribableEvent> implements Comparator<EventSubscriptionFacet<S, E>>
   {
      public int compare(EventSubscriptionFacet<S, E> o1, EventSubscriptionFacet<S, E> o2)
      {
         Integer sequence1 = o1.getSequence();
         Integer sequence2 = o2.getSequence();

         return sequence1 == null || sequence2 == null ? 0 : sequence1 - sequence2;
      }
   }
}
