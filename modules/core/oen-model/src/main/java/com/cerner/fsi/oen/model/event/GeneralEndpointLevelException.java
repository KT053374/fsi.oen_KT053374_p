package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalchannellevelexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalchannellevelexception.description")
public class GeneralEndpointLevelException extends BaseEndpointLevelException
{
   private static final long serialVersionUID = 5030982725255304837L;

   public GeneralEndpointLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public GeneralEndpointLevelException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public GeneralEndpointLevelException(Endpoint endpoint)
   {
      super(endpoint);
   }

   public GeneralEndpointLevelException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }
}
