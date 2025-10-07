package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public class HaadTransactionActivatedEvent extends BaseProcessLevelEvent
{
   public HaadTransactionActivatedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public HaadTransactionActivatedEvent(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof HaadTransactionActivatedEvent)
         {
            return true;
         }
      }

      return false;
   }
}
