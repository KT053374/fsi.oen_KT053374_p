package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public class HaadFilterEvent extends BaseProcessLevelEvent
{
   
   @Property
   protected String filterName;
   
   @Property
   protected String filterValue;

   public HaadFilterEvent(OenContext oenContext)
   {
      super(oenContext);

   }

   public HaadFilterEvent(FlowMessageContext messageContext, String filterName, String filterValue)
   {
      super(messageContext);
      this.filterName = filterName;
      this.filterValue = filterValue;
   }

   public String getFilterName()
   {
      return filterName;
   }
   
   public void setFilterName(String filterName)
   {
      this.filterName = filterName;
   }
   
   public String getFilterValue()
   {
      return filterValue;
   }
   
   public void setFilterValue(String filterValue)
   {
      this.filterValue = filterValue;
   }
   
   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof HaadFilterEvent)
         {
            HaadFilterEvent that = (HaadFilterEvent) event;
            return (that.filterName == null || that.filterName.equals(this.filterName))
                  && (that.filterValue == null || that.filterValue.equals(this.filterValue));
         }
      }

      return false;
   }
}
