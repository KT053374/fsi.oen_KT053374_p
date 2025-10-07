
package com.cerner.fsi.oen.visualization.xml.wrapper;

import java.util.List;

import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionStepRefListType;
import com.cerner.fsi.oen.schema.xml.bind.template.NamedStepTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionStepTemplateDefinitionListType;

public abstract class StepWrapper
{
   public static enum StepType
   {
      STEP,
      STEP_REF,
      COMBINATION
   }

   private final String description;
   private final Integer sequence;
   private final List<PropertyWrapper> stepProperties;
   private final String type;
   private final String workPool;
   
   private final String name;
   
   private final StepType stepType;
   
   public StepWrapper(String description, Integer sequence, String type, String workPool, List<PropertyWrapper> stepProperties)
   {
      this.description = description;
      this.sequence = sequence;
      this.type = type;
      this.workPool = workPool;
      this.name = null;
      this.stepProperties = stepProperties;
      this.stepType = StepType.STEP;
   }
   
   public StepWrapper(Integer sequence, String workPool, String name)
   {
      this.description = null;
      this.sequence = sequence;
      this.type = null;
      this.workPool = workPool;
      this.name = name;
      this.stepProperties = null;
      this.stepType = StepType.STEP_REF;
   }
   
   public StepWrapper(String name, String description, Integer sequence, String type, String workPool, List<PropertyWrapper> stepProperties)
   {
      this.description = description;
      this.sequence = sequence;
      this.type = type;
      this.workPool = workPool;
      this.name = name;
      this.stepProperties = stepProperties;
      this.stepType = StepType.COMBINATION;
   }
   
   public String getDescription()
   {
      return description;
   }

   public Integer getSequence()
   {
      return sequence;
   }

   public List<PropertyWrapper> getStepProperties()
   {
      return stepProperties;
   }

   public String getType()
   {
      return type;
   }

   public String getWorkPool()
   {
      return workPool;
   }

   public String getName()
   {
      return name;
   }

   public StepType getStepType()
   {
      return stepType;
   }
   
 
   
   public static class Template extends StepWrapper
   {
      public Template(SubscriptionStepTemplateDefinitionListType.Step step)
      {
         super(step.getDescription(), step.getSequence(), step.getType(), step.getWorkPool(), PropertyWrapper.Template.wrapProperties(step.getStepProperties()));
      }
      
      public Template(SubscriptionStepTemplateDefinitionListType.StepRef stepRef)
      {
         super(stepRef.getSequence(), stepRef.getWorkPool(), stepRef.getName());
      }
      
      public static class Named extends StepWrapper
      {
         public Named(NamedStepTemplateType step, StepWrapper ref)
         {
            super(ref.getName(), step.getDescription(), ref.getSequence(), step.getType(), ref.getWorkPool(), PropertyWrapper.Template.wrapProperties(step.getStepProperties()));
         }
      }
   }
   
   public static class Default extends StepWrapper
   {
      public Default(SubscriptionStepRefListType.StepRef stepRef)
      {
         super(stepRef.getSequence(), stepRef.getWorkPool(), stepRef.getName());
      }
      
      public static class Named extends StepWrapper
      {
         public Named(com.cerner.fsi.oen.schema.xml.bind.config.StepType step, StepWrapper ref)
         {
            super(ref.getName(), step.getDescription(), ref.getSequence(), step.getType(), ref.getWorkPool(), PropertyWrapper.Default.wrapProperties(step.getStepProperties()));
         }
      }
   }
}
