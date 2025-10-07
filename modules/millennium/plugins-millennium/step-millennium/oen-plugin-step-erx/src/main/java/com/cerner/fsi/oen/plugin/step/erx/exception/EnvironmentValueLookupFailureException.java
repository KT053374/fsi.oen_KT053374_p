package com.cerner.fsi.oen.plugin.step.erx.exception;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

public class EnvironmentValueLookupFailureException extends BaseProcessLevelException
{
   private static final long serialVersionUID = -2240434432346334187L;

   public EnvironmentValueLookupFailureException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public EnvironmentValueLookupFailureException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }

   public EnvironmentValueLookupFailureException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public EnvironmentValueLookupFailureException(OenContext oenContext)
   {
      super(oenContext);
   }
}
