package com.cerner.fsi.oen.subscription.jmx;

import java.io.Serializable;

public class SubscriptionBeanFacet implements Serializable
{
   private static final long serialVersionUID = 4099806421499491577L;

   private String stepType;
   
   private String stepName;
   
   private Integer sequence;

   private String workPoolName;

   public SubscriptionBeanFacet()
   {
   }

   public SubscriptionBeanFacet(Integer sequence, String stepType, String stepName, String workPoolName)
   {
      this.sequence = sequence;
      this.stepType = stepType;
      this.stepName = stepName;
      this.workPoolName = workPoolName;
   }

   public int compareTo(SubscriptionBeanFacet o)
   {
      SubscriptionBeanFacet that = (SubscriptionBeanFacet) o;

      return sequence.compareTo(that.sequence);
   }
   
   public String getStepType()
   {
      return stepType;
   }
   
   public void setStepType(String stepType)
   {
      this.stepType = stepType;
   }

   public String getStepName()
   {
      return stepName;
   }

   public void setStepName(String stepName)
   {
      this.stepName = stepName;
   }

   public Integer getSequence()
   {
      return sequence;
   }

   public void setSequence(Integer sequence)
   {
      this.sequence = sequence;
   }

   public String getWorkPoolName()
   {
      return workPoolName;
   }

   public void setWorkPoolName(String workPoolName)
   {
      this.workPoolName = workPoolName;
   }
}