package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.releaseconnectionexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.releaseconnectionexception.description")
public class ReleaseConnectionException extends BaseEndpointLevelException
{
   private static final long serialVersionUID = 5602129566812241557L;

   public ReleaseConnectionException(OenContext oenContext)
   {
      super(oenContext);
   }

   public ReleaseConnectionException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public ReleaseConnectionException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }

   public ReleaseConnectionException(Endpoint endpoint)
   {
      super(endpoint);
   }
}
