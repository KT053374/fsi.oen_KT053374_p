package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.acquireconnectionexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.acquireconnectionexception.description")
public class AcquireConnectionException extends BaseEndpointLevelException
{
   private static final long serialVersionUID = -3806857680359526705L;

   public AcquireConnectionException(OenContext oenContext)
   {
      super(oenContext);
   }

   public AcquireConnectionException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public AcquireConnectionException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }

   public AcquireConnectionException(Endpoint endpoint)
   {
      super(endpoint);
   }
}
