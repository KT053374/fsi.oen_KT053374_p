/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition;

import java.util.HashSet;
import java.util.Set;

import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.template.BaseStepTemplate;
import com.cerner.fsi.oen.model.template.StepTemplate;
import com.cerner.fsi.oen.model.template.definition.util.TemplateDefinitionUtils;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class StepTemplateDefinition extends BaseStepTemplate implements TemplateDefinition<StepTemplate>
{
   private Set<String> readOnlyProperties;

   private boolean optional;

   /**
    * @see com.cerner.fsi.oen.model.template.definition.TemplateDefinition#mergeTemplate(com.cerner.fsi.oen.model.template.Template)
    */
   @Override
   public StepTemplate mergeTemplate(StepTemplate templateInput) throws TemplateException
   {
      StepTemplate mergedTemplate = new StepTemplate();

      if (getStep() == null)
      {
         throw new TemplateException(OenModelI18n.get("oen.template.err.no_step_definition"));
      }

      mergedTemplate.setStep(TemplateDefinitionUtils.mergeProperties(
            TemplateDefinitionUtils.mergeTypes(getStep(), templateInput != null ? templateInput.getStep() : null), getStep(),
            templateInput != null ? templateInput.getStep() : null));

      mergedTemplate.setWorkPoolName(TemplateDefinitionUtils.mergeValues(getWorkPoolName(),
            templateInput != null ? templateInput.getWorkPoolName() : null));

      mergedTemplate.setDescription(TemplateDefinitionUtils.mergeValues(getDescription(),
            templateInput != null ? templateInput.getDescription() : null));

      return mergedTemplate;
   }

   public StepTemplateDefinition()
   {
   }

   /**
    * @return the optional
    */
   public boolean isOptional()
   {
      return optional;
   }

   /**
    * @param optional
    *           the optional to set
    */
   public void setOptional(boolean optional)
   {
      this.optional = optional;
   }

   /**
    * @see com.cerner.fsi.oen.model.template.definition.TemplateDefinition#getReadOnlyProperties()
    */
   @Override
   public Set<String> getReadOnlyProperties()
   {
      if (readOnlyProperties == null)
      {
         readOnlyProperties = new HashSet<String>(0);
      }
      return readOnlyProperties;
   }

   /**
    * @param readOnlyProperties
    *           the readOnlyProperties to set
    */
   public void setReadOnlyProperties(Set<String> readOnlyProperties)
   {
      this.readOnlyProperties = readOnlyProperties;
   }
}
