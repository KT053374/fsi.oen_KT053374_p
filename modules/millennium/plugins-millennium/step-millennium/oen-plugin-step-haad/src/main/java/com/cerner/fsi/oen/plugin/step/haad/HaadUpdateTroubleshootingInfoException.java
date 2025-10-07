package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public class HaadUpdateTroubleshootingInfoException extends BaseProcessLevelException
{
   private static final long serialVersionUID = 8099971026978662368L;

   public HaadUpdateTroubleshootingInfoException(OenContext oenContext)
   {
      super(oenContext);
   }

   public HaadUpdateTroubleshootingInfoException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public HaadUpdateTroubleshootingInfoException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }

   public HaadUpdateTroubleshootingInfoException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof HaadUpdateTroubleshootingInfoException)
         {
            return true;
         }
      }

      return false;
   }
}