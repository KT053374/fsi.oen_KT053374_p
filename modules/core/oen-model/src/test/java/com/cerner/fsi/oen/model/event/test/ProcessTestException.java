package com.cerner.fsi.oen.model.event.test;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public class ProcessTestException extends BaseProcessLevelException implements MockEvent
{
   private static final long serialVersionUID = 3273409925293904734L;

   @Property
   private String prop;

   public ProcessTestException(OenContext oenContext)
   {
      super(oenContext);
   }

   public ProcessTestException(FlowMessageContext messageContext)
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
         if (event instanceof ProcessTestException)
         {
            ProcessTestException that = (ProcessTestException) event;
            return that.prop == null || that.prop.equals(this.prop);
         }
      }

      return false;
   }
}
