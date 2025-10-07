package com.cerner.fsi.oen.model.event.framework;

import java.util.Collection;
import java.util.LinkedList;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;

public class OenEventSubscriptionRegistryFactory
{
   private OenEventSubscriptionRegistry defaultSubscriptionRegistry;

   private final Collection<OenEventSubscriptionRegistry> createdSubscriptionRegistries = new LinkedList<OenEventSubscriptionRegistry>();

   public OenEventSubscriptionRegistryFactory()
   {
   }

   public OenEventSubscriptionRegistry createEventSubscriptionRegistry(final Class<? extends OpenEngineEvent> eventClass,
         Nameable nameable)
   {
      final OenEventSubscriptionRegistryImpl subscriptionRegistry = new OenEventSubscriptionRegistryImpl(eventClass, nameable
            .getName());

      if (defaultSubscriptionRegistry != null)
      {
         subscriptionRegistry.setParentRegistry(defaultSubscriptionRegistry);
      }

      createdSubscriptionRegistries.add(subscriptionRegistry);

      return subscriptionRegistry;
   }

   public void setDefaultSubscriptionRegistry(OenEventSubscriptionRegistry defaultSubscriptionRegistry)
   {
      this.defaultSubscriptionRegistry = defaultSubscriptionRegistry;
   }

   public void clear()
   {
      createdSubscriptionRegistries.clear();
   }
}