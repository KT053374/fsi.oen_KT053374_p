package com.cerner.fsi.oen.model.event.test;

import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseConnectionLevelEvent;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public class ConnectTestEvent extends BaseConnectionLevelEvent implements MockEvent
{
   @Property
   private String prop;

   public ConnectTestEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public ConnectTestEvent(Connection<?> connection)
   {
      super(connection);
   }

   @Override
   public String getProp()
   {
      return prop;
   }

   @Override
   public void setProp(String prop)
   {
      this.prop = prop;
   }

   @Override
   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof ConnectTestEvent)
         {
            ConnectTestEvent that = (ConnectTestEvent) event;
            return that.prop == null || that.prop.equals(this.prop);
         }
      }

      return false;
   }
}
