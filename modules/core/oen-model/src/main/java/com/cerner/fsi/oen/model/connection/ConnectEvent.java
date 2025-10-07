package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.connectevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.connectevent.description")
public class ConnectEvent extends BaseEndpointLevelEvent
{
   public ConnectEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public ConnectEvent(Endpoint endpoint)
   {
      super(endpoint);
   }
}
