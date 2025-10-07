package com.cerner.fsi.oen.connection.comservice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class ComServiceListenerRegistry
{
   private final Map<RegistrationKey, RegistrationGroup> serviceListenerRegistrations = new HashMap<RegistrationKey, RegistrationGroup>();

   private static final ComServiceListenerRegistry instance = new ComServiceListenerRegistry();

   /**
    * Initializes the singleton <code>ComServiceListenerRegistry</code> object instance.
    */
   private ComServiceListenerRegistry()
   {
      super();
   }

   /**
    * Get the singleton object instance of <code>ComServiceListenerRegistry</code>.
    * 
    * @return Singleton object instance
    */
   public static synchronized ComServiceListenerRegistry get()
   {
      return instance;
   }

   public synchronized void register(ComServiceListener registration)
   {
      RegistrationKey key = new RegistrationKey(registration.getComServiceIdentifier());

      RegistrationGroup registrationGroup = serviceListenerRegistrations.get(key);
      
      if (registrationGroup == null)
      {
         registrationGroup = new RegistrationGroup();
         serviceListenerRegistrations.put(key, registrationGroup);
      }

      if (!registrationGroup.getRegistrations().contains(registration))
      {
         registrationGroup.getRegistrations().add(registration);
         registrationGroup.resetIterator();
      }
   }

   public synchronized void unregister(ComServiceListener registration)
   {
      RegistrationKey key = new RegistrationKey(registration.getComServiceIdentifier());

      RegistrationGroup registrationGroup = serviceListenerRegistrations.get(key);
      if (registrationGroup != null)
      {
         registrationGroup.getRegistrations().remove(registration);

         // Must have at least one registration in the group.
         if (registrationGroup.getRegistrations().isEmpty())
         {
            serviceListenerRegistrations.remove(key);
         }
         else
         {
            registrationGroup.resetIterator();
         }
      }
   }

   public synchronized ComServiceListener getRegistration(ComServiceListenerIdentifier comServiceIdentifier)
   {
      RegistrationKey key = new RegistrationKey(comServiceIdentifier);

      RegistrationGroup registrationGroup = serviceListenerRegistrations.get(key);
      if (registrationGroup == null)
      {
         return null;
      }

      ComServiceListener registration;

      if (!registrationGroup.getIterator().hasNext())
      {
         registrationGroup.resetIterator();

         assert registrationGroup.getIterator().hasNext() : "Cannot create a registration group without at least one registration.";
      }

      registration = registrationGroup.getIterator().next();

      return registration;
   }

   public static class ComServiceListener
   {
      private final ThreadLocal<ComServiceContext> serviceContext = new ThreadLocal<ComServiceContext>();

      private final ComServiceListenerIdentifier comServiceIdentifier;

      private final Runnable connectCallback;

      public ComServiceListener(ComServiceListenerIdentifier comServiceIdentifier, Runnable connectCallback)
      {
         this.comServiceIdentifier = comServiceIdentifier;
         this.connectCallback = connectCallback;
      }

      public ComServiceListenerIdentifier getComServiceIdentifier()
      {
         return comServiceIdentifier;
      }

      public Runnable getConnectCallback()
      {
         return connectCallback;
      }

      public ComServiceContext getServiceContext()
      {
         return serviceContext.get();
      }

      public void setServiceContext(ComServiceContext serviceContext)
      {
         if (this.serviceContext.get() != null)
         {
            throw new IllegalStateException();
         }
         this.serviceContext.set(serviceContext);
      }

      public void clearServiceContext()
      {
         serviceContext.set(null);
      }
   }

   private static class RegistrationGroup
   {
      private final List<ComServiceListener> registrations = new ArrayList<ComServiceListener>();

      private Iterator<ComServiceListener> iterator;

      List<ComServiceListener> getRegistrations()
      {
         return registrations;
      }

      Iterator<ComServiceListener> getIterator()
      {
         if (iterator == null)
         {
            iterator = registrations.iterator();
         }
         return iterator;
      }

      void resetIterator()
      {
         iterator = null;
      }
   }

   private static class RegistrationKey
   {
      private ComServiceListenerIdentifier comServiceIdentifier;

      public RegistrationKey(ComServiceListenerIdentifier comServiceIdentifier)
      {
         this.comServiceIdentifier = comServiceIdentifier;
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = 1;
         result = prime * result + ((comServiceIdentifier == null) ? 0 : comServiceIdentifier.hashCode());
         return result;
      }

      @Override
      public boolean equals(Object obj)
      {
         if (this == obj)
            return true;
         if (obj == null)
            return false;
         if (getClass() != obj.getClass())
            return false;
         RegistrationKey other = (RegistrationKey) obj;
         if (comServiceIdentifier == null)
         {
            if (other.comServiceIdentifier != null)
               return false;
         }
         else if (!comServiceIdentifier.equals(other.comServiceIdentifier))
            return false;
         return true;
      }

      @Override
      public String toString()
      {
         return "ComServiceListenerRegistrationKey [comServiceIdentifier=" + comServiceIdentifier + "]";
      }
   }

}