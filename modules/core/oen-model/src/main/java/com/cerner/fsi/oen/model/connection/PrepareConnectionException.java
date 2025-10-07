package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.prepareconnectionexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.prepareconnectionexception.description")
public class PrepareConnectionException extends BaseEndpointLevelException
{
   private static final long serialVersionUID = -5552534236696073614L;

   public PrepareConnectionException(OenContext oenContext)
   {
      super(oenContext);
   }

   public PrepareConnectionException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public PrepareConnectionException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }

   public PrepareConnectionException(Endpoint endpoint)
   {
      super(endpoint);
   }
}
