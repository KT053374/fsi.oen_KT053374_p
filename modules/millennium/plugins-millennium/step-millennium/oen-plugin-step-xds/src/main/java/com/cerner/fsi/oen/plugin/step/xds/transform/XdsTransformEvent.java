package com.cerner.fsi.oen.plugin.step.xds.transform;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;
import com.cerner.fsi.xds.common.XDSValueObject;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdstransform.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdstransform.description")
public class XdsTransformEvent extends XdsProcessEvent
{
   @Property
   @PropertyDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdstransform.queryname.display")
   @PropertyDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdstransform.queryname.description")
   protected String queryName;

   public XdsTransformEvent(FlowMessageContext messageContext, XDSValueObject valueObject)
   {
      super(messageContext, valueObject);
   }

   public XdsTransformEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public String getQueryName()
   {
      return queryName;
   }

   public void setQueryName(String queryName)
   {
      this.queryName = queryName;
   }

   @Override
   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof XdsTransformEvent)
         {
            XdsTransformEvent that = (XdsTransformEvent) event;

            return (that.queryName == null || that.queryName.equals(this.queryName));
         }
      }

      return false;
   }
}
