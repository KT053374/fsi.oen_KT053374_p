package com.cerner.fsi.oen.config.util;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import com.cerner.fsi.oen.config.dao.data.SubscribableDo;
import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionEntryDo;
import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionSetDo;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.subscription.EventSubscription;

public class SubscriptionSupport
{
   private final SubscriptionBuilder subscriptionBuilder;

   public SubscriptionSupport(SubscriptionBuilder subscriptionBuilder)
   {
      this.subscriptionBuilder = subscriptionBuilder;
   }

   public void setSubscribleDoSubscriptions(OenEventSubscriptionRegistry subscriptionRegistry, SubscribableDo subscribableDo)
   {
      SubscriptionSetDo subscriptionSetDo = subscribableDo.getSubscriptions();
      if (subscriptionSetDo == null)
      {
         subscriptionSetDo = new SubscriptionSetDo();
         subscribableDo.setSubscriptions(subscriptionSetDo);
      }

      Collection<EventSubscription<Step, OpenEngineEvent>> subscriptions = subscriptionRegistry.getAllSubscriptions(false);
      Set<SubscriptionEntryDo> subscriptionEntryDos = new HashSet<SubscriptionEntryDo>(subscriptions.size());

      for (EventSubscription<Step, OpenEngineEvent> subscription : subscriptions)
      {
         SubscriptionEntryDo subscriptionEntryDo = subscriptionBuilder.toDataObject(subscription);
         subscriptionEntryDo.setSubscriptionSet(subscriptionSetDo);
         subscriptionEntryDos.add(subscriptionEntryDo);
      }

      if (subscriptionSetDo.getSubscriptions() == null)
      {
         subscriptionSetDo.setSubscriptions(subscriptionEntryDos);
      }
      else
      {
         subscriptionSetDo.getSubscriptions().clear();
         subscriptionSetDo.getSubscriptions().addAll(subscriptionEntryDos);
      }
   }
}
