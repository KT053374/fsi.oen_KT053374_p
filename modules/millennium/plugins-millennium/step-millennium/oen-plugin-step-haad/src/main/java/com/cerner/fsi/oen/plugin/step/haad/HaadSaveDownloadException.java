package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.subscription.SubscribableEvent;
import com.cerner.system.enterprise.client.DomainCallException;

public class HaadSaveDownloadException extends BaseProcessLevelException
{
   private static final long serialVersionUID = -1515343537173205336L;

   public HaadSaveDownloadException(OenContext oenContext)
   {
      super(oenContext);
   }

   public HaadSaveDownloadException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public HaadSaveDownloadException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }

   public HaadSaveDownloadException(DomainCallException parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof HaadSaveDownloadException)
         {
            return true;
         }
      }

      return false;
   }
}