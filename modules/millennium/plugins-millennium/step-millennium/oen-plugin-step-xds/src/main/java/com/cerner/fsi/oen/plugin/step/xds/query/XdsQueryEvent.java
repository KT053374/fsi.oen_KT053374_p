package com.cerner.fsi.oen.plugin.step.xds.query;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;
import com.cerner.fsi.xds.common.metadata.query.XDSQuery;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdsqueryevent.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdsqueryevent.description")
public class XdsQueryEvent extends XdsProcessEvent
{
   @Property
   @PropertyDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdsqueryevent.queryname.display")
   @PropertyDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdsqueryevent.queryname.description")
   protected String queryName;

   public XdsQueryEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsQueryEvent(FlowMessageContext messageContext, XDSQuery query)
   {
      super(messageContext, query);

      this.queryName = query.getQueryName();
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
         if (event instanceof XdsQueryEvent)
         {
            XdsQueryEvent that = (XdsQueryEvent) event;

            return (that.queryName == null || that.queryName.equals(this.queryName));
         }
      }

      return false;
   }
}