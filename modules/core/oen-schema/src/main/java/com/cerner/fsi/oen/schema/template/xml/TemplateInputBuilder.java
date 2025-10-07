/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.schema.template.xml;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.template.ComChannelTemplate;
import com.cerner.fsi.oen.model.template.EndpointTemplate;
import com.cerner.fsi.oen.model.template.RootTemplate;
import com.cerner.fsi.oen.model.template.StepTemplate;
import com.cerner.fsi.oen.model.template.SubscriptionTemplate;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.xml.bind.template.EndpointTemplateInputListType;
import com.cerner.fsi.oen.schema.xml.bind.template.EndpointTemplateInputListType.EndpointRef;
import com.cerner.fsi.oen.schema.xml.bind.template.EndpointTemplateInputType;
import com.cerner.fsi.oen.schema.xml.bind.template.NamedEndpointTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.NamedStepTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.StepTemplateInputType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionStepTemplateInputListType.Step;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionStepTemplateInputListType.StepRef;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionTemplateInputListType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionTemplateInputType;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateInputType;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class TemplateInputBuilder extends BaseTemplateBuilder
{
   public TemplateInputBuilder(ClassMappings classMappings)
   {
      super(classMappings);
   }

   public RootTemplate createRootTemplate(TemplateInputType templateInput) throws TemplateException
   {
      final RootTemplate rootTemplate = new RootTemplate();
      rootTemplate.setName(templateInput.getTemplate());

      final ComChannelTemplate comChannelTemplate = createComChannelTemplate(templateInput.getSteps(),
            templateInput.getEndpoints(), templateInput.getComChannel());

      rootTemplate.setComChannelTemplate(comChannelTemplate);

      return rootTemplate;
   }

   public ComChannelTemplate createComChannelTemplate(TemplateInputType.Steps steps, TemplateInputType.Endpoints endpoints,
         TemplateInputType.ComChannel comChannel) throws TemplateException
   {
      final ComChannelTemplate comChannelTemplate = new ComChannelTemplate();

      comChannelTemplate.setName(comChannel.getName());

      populateComChannelTemplate(comChannelTemplate, comChannel);

      final Map<String, StepTemplate> refStepTemplates = createReferenceableStepTemplates(steps);

      final Map<String, EndpointTemplate> refEndpointTemplates = createReferenceableEndpointTemplates(endpoints);

      comChannelTemplate.setSourceEndpointTemplates(createEndpointTemplates(refStepTemplates, refEndpointTemplates,
            comChannel.getSourceEndpoints()));

      comChannelTemplate.setDestinationEndpointTemplates(createEndpointTemplates(refStepTemplates, refEndpointTemplates,
            comChannel.getDestinationEndpoints()));

      comChannelTemplate.setSubscriptionTemplates(createSubscriptionTemplates(refStepTemplates, comChannel.getSubscriptions()));

      return comChannelTemplate;
   }

   private List<EndpointTemplate> createEndpointTemplates(Map<String, StepTemplate> refStepTemplates,
         Map<String, EndpointTemplate> refEndpointTemplates, EndpointTemplateInputListType endpointTemplateListType)
         throws TemplateException
   {
      final List<EndpointTemplate> endpointTemplates;

      if (endpointTemplateListType != null)
      {
         endpointTemplates = new ArrayList<EndpointTemplate>(endpointTemplateListType.getEndpointRef().size()
               + endpointTemplateListType.getEndpoint().size());

         for (EndpointRef endpointRef : endpointTemplateListType.getEndpointRef())
         {
            if (endpointRef.getName() == null)
            {
               throw new TemplateException();
            }

            EndpointTemplate endpointTemplate = refEndpointTemplates.get(endpointRef.getName());
            if (endpointTemplate == null)
            {
               throw new TemplateException();
            }

            endpointTemplates.add(endpointTemplate);
         }

         for (EndpointTemplateInputType endpointType : endpointTemplateListType.getEndpoint())
         {
            endpointTemplates.add(createEndpointTemplate(refStepTemplates, endpointType));
         }
      }
      else
      {
         endpointTemplates = new ArrayList<EndpointTemplate>(0);
      }

      return endpointTemplates;
   }

   private Map<String, StepTemplate> createReferenceableStepTemplates(TemplateInputType.Steps steps) throws TemplateException
   {
      final Map<String, StepTemplate> stepTemplates;

      if (steps != null)
      {
         stepTemplates = new HashMap<String, StepTemplate>(steps.getStep().size());

         for (NamedStepTemplateType stepTemplateType : steps.getStep())
         {
            stepTemplates.put(stepTemplateType.getName(), createStepTemplate(stepTemplateType));
         }
      }
      else
      {
         stepTemplates = new HashMap<String, StepTemplate>(0);
      }

      return stepTemplates;
   }

   private Map<String, EndpointTemplate> createReferenceableEndpointTemplates(TemplateInputType.Endpoints endpoints)
         throws TemplateException
   {
      final Map<String, EndpointTemplate> endpointTemplates;

      if (endpoints != null)
      {
         endpointTemplates = new HashMap<String, EndpointTemplate>(endpoints.getEndpoint().size());

         for (NamedEndpointTemplateType endpointTemplateType : endpoints.getEndpoint())
         {
            endpointTemplates.put(endpointTemplateType.getName(), createEndpointTemplate(endpointTemplateType));
         }
      }
      else
      {
         endpointTemplates = new HashMap<String, EndpointTemplate>(0);
      }

      return endpointTemplates;
   }

   public StepTemplate createStepTemplate(NamedStepTemplateType stepType) throws TemplateException
   {
      final StepTemplate stepTemplate = new StepTemplate();

      populateStepTemplate(stepTemplate, stepType);

      return stepTemplate;
   }

   public StepTemplate createStepTemplate(StepTemplateInputType stepType) throws TemplateException
   {
      final StepTemplate stepTemplate = new StepTemplate();

      populateStepTemplate(stepTemplate, stepType);

      return stepTemplate;
   }

   public EndpointTemplate createEndpointTemplate(NamedEndpointTemplateType endpointType) throws TemplateException
   {
      final EndpointTemplate endpointTemplate = new EndpointTemplate();

      endpointTemplate.setName(endpointType.getName());

      populateEndpointTemplate(endpointTemplate, endpointType);
      // TODO subscriptions

      return endpointTemplate;
   }

   public EndpointTemplate createEndpointTemplate(Map<String, StepTemplate> refStepTemplates, EndpointTemplateInputType endpointType)
         throws TemplateException
   {
      final EndpointTemplate endpointTemplate = new EndpointTemplate();

      populateEndpointTemplate(endpointTemplate, endpointType);
      endpointTemplate.setSubscriptionTemplates(createSubscriptionTemplates(refStepTemplates, endpointType.getSubscriptions()));

      return endpointTemplate;
   }

   public Collection<SubscriptionTemplate> createSubscriptionTemplates(Map<String, StepTemplate> refStepTemplates,
         SubscriptionTemplateInputListType subscriptionTemplateListType) throws TemplateException
   {
      final Collection<SubscriptionTemplate> subscriptionTemplates;

      if (subscriptionTemplateListType != null)
      {
         subscriptionTemplates = new ArrayList<SubscriptionTemplate>(subscriptionTemplateListType.getSubscription().size());

         for (SubscriptionTemplateInputType subscriptionType : subscriptionTemplateListType.getSubscription())
         {
            subscriptionTemplates.add(createSubscriptionTemplate(refStepTemplates, subscriptionType));
         }
      }
      else
      {
         subscriptionTemplates = new ArrayList<SubscriptionTemplate>(0);
      }

      return subscriptionTemplates;
   }

   public SubscriptionTemplate createSubscriptionTemplate(Map<String, StepTemplate> refStepTemplates,
         SubscriptionTemplateInputType subscriptionType) throws TemplateException
   {
      final SubscriptionTemplate subscriptionTemplate = new SubscriptionTemplate();

      subscriptionTemplate.setEvent((OpenEngineEvent) createDescribedProperties(
            createDescribedType(classMappings.get(OpenEngineEvent.class, subscriptionType.getEvent())),
            subscriptionType.getSubscriptionProperties()));

      final List<StepTemplate> stepTemplates;

      if (subscriptionType.getSteps() != null)
      {
         stepTemplates = new ArrayList<StepTemplate>(subscriptionType.getSteps().getStepRefOrStep().size());

         for (Object stepRefOrStep : subscriptionType.getSteps().getStepRefOrStep())
         {
            StepTemplate stepTemplate;

            if (stepRefOrStep instanceof StepRef)
            {
               StepRef stepRef = (StepRef) stepRefOrStep;

               if (stepRef.getName() == null)
               {
                  throw new TemplateException();
               }

               stepTemplate = refStepTemplates.get(stepRef.getName());
               if (stepTemplate == null)
               {
                  throw new TemplateException();
               }
            }
            else
            {
               stepTemplate = createStepTemplate((Step) stepRefOrStep);
            }

            stepTemplates.add(stepTemplate);
         }
      }
      else
      {
         stepTemplates = new ArrayList<StepTemplate>(0);
      }

      subscriptionTemplate.setStepTemplates(stepTemplates);

      return subscriptionTemplate;
   }
}
