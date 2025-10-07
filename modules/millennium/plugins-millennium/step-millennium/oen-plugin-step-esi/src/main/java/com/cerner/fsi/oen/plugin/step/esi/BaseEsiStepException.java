package com.cerner.fsi.oen.plugin.step.esi;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

public abstract class BaseEsiStepException extends BaseProcessLevelException
{
   private static final long serialVersionUID = -2376262171674726392L;

   public BaseEsiStepException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public BaseEsiStepException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public BaseEsiStepException(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseEsiStepException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }
}
