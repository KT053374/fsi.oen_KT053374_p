package com.cerner.fsi.oen.plugin.step.core.resetconnection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelException;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.resetconnectionexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.resetconnectionexception.description")
public class ResetConnectionException extends BaseEndpointLevelException
{
   private static final long serialVersionUID = -4537996500751052610L;

   public ResetConnectionException(Endpoint endpoint)
   {
      super(endpoint);
   }

   public ResetConnectionException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public ResetConnectionException(OenContext oenContext)
   {
      super(oenContext);
   }

   public ResetConnectionException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }
}
