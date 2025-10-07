
package com.cerner.fsi.oen.visualization.xml.wrapper;

import java.util.ArrayList;
import java.util.List;

import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionStepRefListType;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionStepTemplateDefinitionListType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionTemplateDefinitionType;

public abstract class SubscriptionWrapper
{
   private final String event;
   private final List<StepWrapper> steps;
   private List<PropertyWrapper> properties;
   private final String sourceDefinition;
   
   protected SubscriptionWrapper(String event, List<StepWrapper> steps, List<PropertyWrapper> properties, String sourceDefinition)
   {
      this.event = event;
      this.steps = steps;
      this.properties = properties;
      this.sourceDefinition = sourceDefinition;
   }

   public String getEvent()
   {
      return event;
   }

   public List<StepWrapper> getSteps()
   {
      return steps;
   }

   public List<PropertyWrapper> getProperties()
   {
      return properties;
   }
   
   public String getSourceDefinition()
   {
      return sourceDefinition;
   }
   
   public void addProperty(String name, String value)
   {
      if(properties == null)
      {
         properties = new ArrayList<PropertyWrapper>();
      }
      
      properties.add(new PropertyWrapper(name, value));
   }


   public static class Template extends SubscriptionWrapper
   {
      public Template(SubscriptionTemplateDefinitionType subs, String sourceDefinition)
      {
         super(subs.getEvent(), wrapSteps(subs), PropertyWrapper.Template.wrapProperties(subs.getSubscriptionProperties()), sourceDefinition);
      }

      private static List<StepWrapper> wrapSteps(SubscriptionTemplateDefinitionType subs)
      {
         List<StepWrapper> steps = null;
         
         if(subs.getSteps() != null)
         {
            steps = new ArrayList<StepWrapper>(subs.getSteps().getStepRefOrStep().size());
         
            for(Object o : subs.getSteps().getStepRefOrStep())
            {
               if(o instanceof com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionStepTemplateDefinitionListType.Step)
               {
                  steps.add(new StepWrapper.Template((SubscriptionStepTemplateDefinitionListType.Step)o));
               }
               else
               {
                  steps.add(new StepWrapper.Template((SubscriptionStepTemplateDefinitionListType.StepRef)o));
               }
            }
         }
         
         return steps;
      }
   }
   
   
   public static class Default extends SubscriptionWrapper
   {
      public Default(SubscriptionType subs, String sourceDefinition)
      {
         super(subs.getEvent(), wrapSteps(subs), PropertyWrapper.Default.wrapProperties(subs.getSubscriptionProperties()), sourceDefinition);
      }

      private static List<StepWrapper> wrapSteps(SubscriptionType subs)
      {
         List<StepWrapper> steps = null;
         
         if(subs.getSteps() != null)
         {
            steps = new ArrayList<StepWrapper>(subs.getSteps().getStepRef().size());
         
            for(SubscriptionStepRefListType.StepRef step : subs.getSteps().getStepRef())
            {
               steps.add(new StepWrapper.Default(step));
            }
         }
         
         return steps;
      }
   }
}
