package com.cerner.fsi.oen.model.event.test;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseOpenEngineEvent;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public class MockEventImpl extends BaseOpenEngineEvent implements MockEvent
{
   @Property
   private String prop;

   public MockEventImpl(OenContext oenContext)
   {
      super(oenContext);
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
         if (event instanceof MockEventImpl)
         {
            MockEventImpl that = (MockEventImpl) event;
            return that.prop == null || that.prop.equals(this.prop);
         }
      }

      return false;
   }
}
