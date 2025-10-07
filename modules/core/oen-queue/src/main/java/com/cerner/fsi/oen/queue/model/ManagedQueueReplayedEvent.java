/**
 * 
 */
package com.cerner.fsi.oen.queue.model;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelEvent;
import com.cerner.fsi.oen.queue.i18n.OenQueueI18n;

/**
 * @author SS6485
 */
@TypeDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.queue.replay.event.display")
@TypeDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.queue.replay.event.description")
public class ManagedQueueReplayedEvent extends BaseEndpointLevelEvent
{
   /**
    * @param oenContext
    */
   public ManagedQueueReplayedEvent(OenContext oenContext)
   {
      super(oenContext);
   }
   
   public ManagedQueueReplayedEvent(Endpoint endpoint)
   {
      super(endpoint);
   }
}
