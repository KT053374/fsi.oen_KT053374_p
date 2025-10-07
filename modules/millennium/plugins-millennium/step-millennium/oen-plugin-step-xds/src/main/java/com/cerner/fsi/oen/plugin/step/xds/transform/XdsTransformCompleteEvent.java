package com.cerner.fsi.oen.plugin.step.xds.transform;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.XDSValueObject;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdstransformcomplete.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdstransformcomplete.description")
public class XdsTransformCompleteEvent extends XdsTransformEvent
{
   public XdsTransformCompleteEvent(FlowMessageContext messageContext, XDSValueObject valueObject)
   {
      super(messageContext, valueObject);
   }

   public XdsTransformCompleteEvent(OenContext oenContext)
   {
      super(oenContext);
   }
}
