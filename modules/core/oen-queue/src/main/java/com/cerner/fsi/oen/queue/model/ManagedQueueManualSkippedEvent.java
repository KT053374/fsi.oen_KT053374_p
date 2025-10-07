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
@TypeDisplay(i18nClass = OenQueueI18n.class, i18nKey = "oen.queue.manual_skip.event.display")
@TypeDescription(i18nClass = OenQueueI18n.class, i18nKey = "oen.queue.manual_skip.event.description")
public class ManagedQueueManualSkippedEvent extends BaseEndpointLevelEvent
{
   public ManagedQueueManualSkippedEvent(OenContext oenContext)
   {
      super(oenContext);
   }
   
   public ManagedQueueManualSkippedEvent(Endpoint endpoint)
   {
      super(endpoint);
   }

}
