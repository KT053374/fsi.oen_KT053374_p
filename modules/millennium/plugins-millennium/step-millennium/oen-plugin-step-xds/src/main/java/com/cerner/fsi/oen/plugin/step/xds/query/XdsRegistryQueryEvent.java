package com.cerner.fsi.oen.plugin.step.xds.query;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;
import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQuery;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdsqueryevent.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdsqueryevent.description")
public class XdsRegistryQueryEvent extends XdsProcessEvent
{
   @Property
   @PropertyDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdsqueryevent.referencesonly.display")
   @PropertyDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdsqueryevent.referencesonly.description")
   protected Boolean referencesOnly;

   public XdsRegistryQueryEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsRegistryQueryEvent(FlowMessageContext messageContext, XDSRegistryQuery query)
   {
      super(messageContext, query);

      this.referencesOnly = query.isReferencesOnly();
   }

   public Boolean getReferencesOnly()
   {
      return referencesOnly;
   }

   public void setReferencesOnly(Boolean referencesOnly)
   {
      this.referencesOnly = referencesOnly;
   }

   @Override
   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof XdsRegistryQueryEvent)
         {
            XdsRegistryQueryEvent that = (XdsRegistryQueryEvent) event;

            return (that.referencesOnly == null || that.referencesOnly.equals(this.referencesOnly));
         }
      }

      return false;
   }
}