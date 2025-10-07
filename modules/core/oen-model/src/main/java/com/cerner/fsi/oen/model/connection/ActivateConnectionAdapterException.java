package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.activateconnectionadapterexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.activateconnectionadapterexception.description")
public class ActivateConnectionAdapterException extends BaseEndpointLevelException
{
   private static final long serialVersionUID = 5658083258435648987L;

   public ActivateConnectionAdapterException(OenContext oenContext)
   {
      super(oenContext);
   }

   public ActivateConnectionAdapterException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public ActivateConnectionAdapterException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }

   public ActivateConnectionAdapterException(Endpoint endpoint)
   {
      super(endpoint);
   }
}
