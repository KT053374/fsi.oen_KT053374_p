/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template;

import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedProperties.Properties;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.step.Step;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@Properties(describeAll = false)
public abstract class BaseStepTemplate implements DescribedType, DescribedProperties
{
   @Property
   private Step step;

   @Property
   private String workPoolName;

   @Property
   private String description;

   public BaseStepTemplate()
   {
   }

   /**
    * @return the step
    */
   public Step getStep()
   {
      return step;
   }

   /**
    * @param step
    *           the step to set
    */
   public void setStep(Step step)
   {
      this.step = step;
   }

   /**
    * @return the workPoolName
    */
   public String getWorkPoolName()
   {
      return workPoolName;
   }

   /**
    * @param workPoolName
    *           the workPoolName to set
    */
   public void setWorkPoolName(String workPoolName)
   {
      this.workPoolName = workPoolName;
   }

   /**
    * @return the description
    */
   public String getDescription()
   {
      return description;
   }

   /**
    * @param description
    *           the description to set
    */
   public void setDescription(String description)
   {
      this.description = description;
   }

   /**
    * @see com.cerner.fsi.oen.model.template.StepTemplate#getDescribedPropertiesStringMap(MappingRule...)
    */
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }
}
