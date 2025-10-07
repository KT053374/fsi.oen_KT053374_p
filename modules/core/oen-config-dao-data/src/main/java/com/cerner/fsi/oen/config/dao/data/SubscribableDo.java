package com.cerner.fsi.oen.config.dao.data;

import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionSetDo;

public interface SubscribableDo extends OenContextualDo
{
   SubscriptionSetDo getSubscriptions();

   void setSubscriptions(SubscriptionSetDo subscriptions);
}
