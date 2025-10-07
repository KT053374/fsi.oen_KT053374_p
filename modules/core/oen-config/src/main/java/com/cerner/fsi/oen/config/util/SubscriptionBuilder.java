package com.cerner.fsi.oen.config.util;

import java.util.Map;

import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionEntryDo;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionType;
import com.cerner.fsi.oen.subscription.EventSubscription;

/**
 * Helper class for building subscription objects for use by configuration domains that have subscription registries.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface SubscriptionBuilder
{
   EventSubscription<Step, OpenEngineEvent> createSubscription(Class<? extends OpenEngineEvent> eventClass,
         Map<String, String> eventProperties, boolean broadcastNotification, String contextName);

   EventSubscription<Step, OpenEngineEvent> createSubscription(Class<? extends OpenEngineEvent> eventClass,
         final Map<String, String> eventProperties, boolean broadcastNotification, OenContext oenContext);

   EventSubscription<Step, OpenEngineEvent> createSubscription(SubscriptionEntryDo subscriptionEntryDo, String contextName);

   EventSubscription<Step, OpenEngineEvent> createSubscription(SubscriptionEntryDo subscriptionEntryDo, OenContext oenContext);

   EventSubscription<Step, OpenEngineEvent> createSubscription(SubscriptionType subscriptionType, String contextName);

   EventSubscription<Step, OpenEngineEvent> createSubscription(SubscriptionType subscriptionType, OenContext oenContext);

   SubscriptionEntryDo toDataObject(EventSubscription<Step, OpenEngineEvent> subscription);

   SubscriptionType toXmlObject(EventSubscription<Step, OpenEngineEvent> subscription, final ObjectFactory factory);

   void load();

   void load(String contextName);

   void clear();

   void clear(String contextName);
}
