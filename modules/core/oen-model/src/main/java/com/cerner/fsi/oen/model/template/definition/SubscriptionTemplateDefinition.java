/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;

import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.template.BaseSubscriptionTemplate;
import com.cerner.fsi.oen.model.template.StepTemplate;
import com.cerner.fsi.oen.model.template.SubscriptionTemplate;
import com.cerner.fsi.oen.model.template.definition.util.TemplateDefinitionUtils;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class SubscriptionTemplateDefinition extends BaseSubscriptionTemplate<StepTemplateDefinition> implements
      TemplateDefinition<SubscriptionTemplate>
{
   private Set<String> readOnlyProperties;

   public SubscriptionTemplateDefinition()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.template.definition.TemplateDefinition#mergeTemplate(com.cerner.fsi.oen.model.template.Template)
    */
   @Override
   public SubscriptionTemplate mergeTemplate(SubscriptionTemplate templateInput) throws TemplateException
   {
      SubscriptionTemplate mergedTemplate = new SubscriptionTemplate();

      if (getEvent() == null)
      {
         throw new TemplateException(OenModelI18n.get("oen.template.err.definition_subscription_no_event"));
      }

      if (templateInput != null && templateInput.getEvent() == null)
      {
         throw new TemplateException(OenModelI18n.get("oen.template.err.input_subscription_no_event"));
      }

      if (templateInput != null && !getEvent().getSubscriptionKey().equals(templateInput.getEvent().getSubscriptionKey()))
      {
         throw new TemplateException(OenModelI18n.get("oen.template.err.event_mismatch", getEvent().getSubscriptionKey(),
               templateInput.getEvent().getSubscriptionKey()));
      }

      mergedTemplate.setEvent(TemplateDefinitionUtils.mergeProperties(
            TemplateDefinitionUtils.mergeTypes(getEvent(), templateInput != null ? templateInput.getEvent() : null), getEvent(),
            templateInput != null ? templateInput.getEvent() : null));

      mergedTemplate.setBroadcastNotification(TemplateDefinitionUtils.mergeValues(getBroadcastNotification(),
            templateInput != null ? templateInput.getBroadcastNotification() : null));

      List<StepTemplate> mergedSteps = new ArrayList<StepTemplate>(getStepTemplates().size());
      List<StepTemplate> inputSteps = templateInput != null ? new LinkedList<StepTemplate>(templateInput.getStepTemplates())
            : new ArrayList<StepTemplate>(0);

      for (StepTemplateDefinition definitionStep : getStepTemplates())
      {
         if (definitionStep.getStep() == null)
         {
            throw new TemplateException(OenModelI18n.get("oen.template.err.no_step_definition"));
         }

         StepTemplate matchedStep = null;

         for (ListIterator<StepTemplate> inputStepsIt = inputSteps.listIterator(); inputStepsIt.hasNext();)
         {
            StepTemplate inputStep = inputStepsIt.next();

            if (inputStep.getStep() == null || inputStep.getStep().getClass().equals(definitionStep.getClass()))
            {
               matchedStep = inputStep;

               // Remove matched input
               inputStepsIt.remove();
            }
         }

         if (matchedStep != null || !definitionStep.isOptional())
         {
            mergedSteps.add(definitionStep.mergeTemplate(matchedStep));
         }
      }

      mergedTemplate.setStepTemplates(mergedSteps);

      return mergedTemplate;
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
