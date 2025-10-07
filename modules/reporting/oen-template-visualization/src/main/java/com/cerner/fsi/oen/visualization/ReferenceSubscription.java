
package com.cerner.fsi.oen.visualization;

public class ReferenceSubscription extends Subscription
{
   private final Event reference;
   
   public ReferenceSubscription(Event reference)
   {
      this.reference = reference;
   }
   
   @Override
   public Subscription clone()
   {
      ReferenceSubscription clone = new ReferenceSubscription(reference);
      for(Step step : steps)
      {
         clone.steps.add(step.clone());
      }
      
      return clone;
   }
}
