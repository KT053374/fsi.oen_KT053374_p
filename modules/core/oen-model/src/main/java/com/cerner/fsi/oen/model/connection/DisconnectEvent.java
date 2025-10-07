package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.disconnectevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.disconnectevent.description")
public class DisconnectEvent extends BaseEndpointLevelEvent
{
   public DisconnectEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public DisconnectEvent(Endpoint endpoint)
   {
      super(endpoint);
   }
}
