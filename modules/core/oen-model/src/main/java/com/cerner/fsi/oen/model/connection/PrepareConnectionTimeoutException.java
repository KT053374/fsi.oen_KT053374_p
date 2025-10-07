package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.prepareconnectiontimeoutexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.prepareconnectiontimeoutexception.description")
public class PrepareConnectionTimeoutException extends PrepareConnectionException
{
   private static final long serialVersionUID = 545738649031303789L;

   public PrepareConnectionTimeoutException(OenContext oenContext)
   {
      super(oenContext);
   }

   public PrepareConnectionTimeoutException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public PrepareConnectionTimeoutException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }

   public PrepareConnectionTimeoutException(Endpoint endpoint)
   {
      super(endpoint);
   }
}
