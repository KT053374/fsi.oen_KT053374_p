package com.cerner.fsi.oen.model.event.test;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseChannelLevelEvent;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public class ChannelTestEvent extends BaseChannelLevelEvent implements MockEvent
{
   @Property
   private String prop;

   public ChannelTestEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public ChannelTestEvent(ComChannel channel)
   {
      super(channel.getOenContext());
   }

   public String getProp()
   {
      return prop;
   }

   public void setProp(String prop)
   {
      this.prop = prop;
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof ChannelTestEvent)
         {
            ChannelTestEvent that = (ChannelTestEvent) event;
            return that.prop == null || that.prop.equals(this.prop);
         }
      }

      return false;
   }
}
