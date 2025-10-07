package com.cerner.fsi.oen.model.event.framework;

import java.util.Collection;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.subscription.EventSubscription;

public interface MergableOenEventSubscriptionRegistry extends OenEventSubscriptionRegistry
{
   Collection<EventSubscription<Step, OpenEngineEvent>> mergeSubscriptions(OenEventSubscriptionRegistry registry);
}
