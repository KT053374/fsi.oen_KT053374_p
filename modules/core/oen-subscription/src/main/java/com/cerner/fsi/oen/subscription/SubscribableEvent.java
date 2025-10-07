package com.cerner.fsi.oen.subscription;

import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedType;

public interface SubscribableEvent extends DescribedType, DescribedProperties
{
   SubscriptionKey getSubscriptionKey();

   boolean compareSubscriptionProperties(SubscribableEvent event);

   public class SubscriptionKey
   {
      private Class<? extends SubscribableEvent> eventClass;

      protected SubscribableEvent event;

      public SubscriptionKey(SubscribableEvent event)
      {
         this.event = event;
         this.eventClass = event.getClass();
      }

      @Override
      public final boolean equals(Object obj)
      {
         if (obj == this)
            return true;

         if (!(obj instanceof SubscriptionKey))
            return false;

         final SubscriptionKey that = (SubscriptionKey) obj;

         return this.eventClass.equals(that.eventClass);
      }

      public final boolean equalsIgnoreUpcasting(Object obj)
      {
         if (obj == this)
            return true;

         if (!(obj instanceof SubscriptionKey))
            return false;

         final SubscriptionKey that = (SubscriptionKey) obj;

         return this.event.getClass().equals(that.event.getClass());
      }

      @Override
      public int hashCode()
      {
         return eventClass.hashCode();
      }

      @Override
      public String toString()
      {
         return eventClass.getName() + getSubscriptionProperties().toString();
      }

      public Class<?> getEventClass()
      {
         return eventClass;
      }

      @SuppressWarnings("unchecked")
      public boolean upcastEventClass()
      {
         boolean upcasted = false;

         final Class<?> superClass = eventClass.getSuperclass();

         if (SubscribableEvent.class.isAssignableFrom(superClass))
         {
            eventClass = (Class<? extends SubscribableEvent>) superClass;
            upcasted = true;
         }

         doUpcastEventClass(upcasted);

         return upcasted;
      }

      protected void doUpcastEventClass(boolean upcasted)
      {
      }

      public boolean upcastEventClassTo(SubscriptionKey subscriptionKey)
      {
         boolean upcasted = false;

         do
         {
            if (equals(subscriptionKey))
            {
               upcasted = true;
               break;
            }

         } while ((upcasted = upcastEventClass()));

         return upcasted;
      }

      public Map<String, String> getSubscriptionProperties()
      {
         return DescribedPropertiesUtils.map(event);
      }
   }
}
