
package com.cerner.fsi.oen.visualization;

import java.util.List;

import com.cerner.fsi.oen.visualization.xml.wrapper.PropertyWrapper;

public class ConsoleVisualization extends VisualizationProducer
{
   public void visualize(Event event)
   {
      visualize(event, 0);
   }
   
   public void visualize(Event event, int indent)
   {
      System.out.println(idt(indent)+"Event("+event.type+")");
      System.out.println(idt(indent)+"[");
      if(event.context != null)
      {
         indent++;
         System.out.println(idt(indent)+"Context");
         System.out.println(idt(indent)+"[");
         indent++;
         System.out.println(idt(indent)+event.context.getFirstValue()+": "+event.context.getSecondValue());
         indent--;
         System.out.println(idt(indent)+"]");
         indent--;
      }
      visualize(event.properties, indent+1);
      if(event.subscriptions != null)
      {
         for(Subscription subscription : event.subscriptions)
         {
            visualize(subscription, indent+1);
         }
      }
      System.out.println(idt(indent)+"]");
   }
   
   public void visualize(EventEmission emission, int indent)
   {
      System.out.println(idt(indent)+"EmittedEvent["+emission.min+".."+emission.max+"]");
      System.out.println(idt(indent)+"[");
      visualize(emission.event, indent+1);
      System.out.println(idt(indent)+"]");
   }
   
   protected void visualize(List<PropertyWrapper> properties, int indent)
   {
      if(properties != null)
      {
         System.out.println(idt(indent)+"Properties");
         System.out.println(idt(indent)+"[");
         indent++;
         for(PropertyWrapper property : properties)
         {
            System.out.println(idt(indent)+property.getName()+": "+property.getValue());
         }
         indent --;
         System.out.println(idt(indent)+"]");
      }
   }
   
   public void visualize(Subscription subscription)
   {
      visualize(subscription, 0);
   }
   
   public void visualize(Subscription subscription, int indent)
   {
      System.out.println(idt(indent)+"Subscription");
      System.out.println(idt(indent)+"[");
      indent++;
         System.out.println(idt(indent)+"Steps");
         System.out.println(idt(indent)+"[");
         if(subscription.steps != null)
         {
            for(Step step : subscription.steps)
            {
               visualize(step, indent+1);
            }
         }
         System.out.println(idt(indent)+"]");
      indent --;
      System.out.println(idt(indent)+"]");
   }
   
   public void visualize(Step step)
   {
      visualize(step, 0);
   }
   
   public void visualize(Step step, int indent)
   {
      System.out.println(idt(indent)+"Step("+step.type+(step.name != null ? " {"+step.name+"}":"")+")");
      System.out.println(idt(indent)+"[");
      indent++;
      visualize(step.properties, indent);
      if(step.emittedEvents != null)
      {
         System.out.println(idt(indent)+"Emitted Events");
         System.out.println(idt(indent)+"[");
         for(EventEmission ee : step.emittedEvents)
         {
            visualize(ee, indent+1);
         }
         System.out.println(idt(indent)+"]");
      }
      indent--;
      System.out.println(idt(indent)+"]");
   }
   
   private String idt(int indent)
   {
      String str = "";
      for(int i=0; i<indent; i++)
      {
         str += "   ";
      }
      
      return str;
   }
}
