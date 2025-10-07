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
 *
 */
@TypeDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.queue.trigger.event.display")
@TypeDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.queue.trigger.event.description")
public class ManagedQueueTriggeredEvent extends BaseEndpointLevelEvent
{
   /**
    * @param oenContext
    */
   public ManagedQueueTriggeredEvent(OenContext oenContext)
   {
      super(oenContext);
   }
   
   /**
    * @param endpoint
    */
   public ManagedQueueTriggeredEvent(Endpoint endpoint)
   {
      super(endpoint);
   }
}
