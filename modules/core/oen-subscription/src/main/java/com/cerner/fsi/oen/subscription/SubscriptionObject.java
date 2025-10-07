
package com.cerner.fsi.oen.subscription;

import java.util.List;

public interface SubscriptionObject<S extends EventSubscriber, E extends SubscribableEvent> extends Cloneable
{
   E getEvent();
   
   List<S> getSubscribers();
}
