package com.cerner.fsi.oen.model.event.test;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public class ProcessTestEvent extends BaseProcessLevelEvent implements MockEvent
{
   @Property
   private String prop;

   public ProcessTestEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public ProcessTestEvent(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public String getProp()
   {
      return prop;
   }

   public void setProp(String prop)
   {
      this.prop = prop;
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof ProcessTestEvent)
         {
            ProcessTestEvent that = (ProcessTestEvent) event;
            return that.prop == null || that.prop.equals(this.prop);
         }
      }

      return false;
   }
}
