package com.cerner.fsi.oen.plugin.step.xds;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;
import com.cerner.fsi.xds.common.XDSValueObject;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdsprocessevent.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdsprocessevent.description")
public class XdsProcessEvent extends BaseProcessLevelEvent
{
   protected XDSValueObject valueObject;

   @Property
   @PropertyDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdsprocessevent.processtype.display")
   @PropertyDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdsprocessevent.processtype.description")
   protected String processType;

   public XdsProcessEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsProcessEvent(FlowMessageContext messageContext, XDSValueObject valueObject)
   {
      super(messageContext);

      this.valueObject = valueObject;
      this.processType = valueObject.getClass().getSimpleName();
   }

   public XDSValueObject getValueObject()
   {
      return valueObject;
   }

   public void setValueObject(XDSValueObject valueObject)
   {
      this.valueObject = valueObject;
   }

   public String getProcessType()
   {
      return processType;
   }

   public void setProcessType(String processType)
   {
      this.processType = processType;
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof XdsProcessEvent)
         {
            XdsProcessEvent that = (XdsProcessEvent) event;

            return (that.processType == null || that.processType.equals(this.processType));
         }
      }

      return false;
   }
}