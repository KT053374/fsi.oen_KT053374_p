package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.xdsdocumentretrievereadyevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.xdsdocumentretrievereadyevent.description")
public class XdsDocumentRetrieveReadyEvent extends BaseProcessLevelEvent
{
   public XdsDocumentRetrieveReadyEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsDocumentRetrieveReadyEvent(FlowMessageContext messageContext)
   {
      super(messageContext);
   }
}