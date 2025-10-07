package com.cerner.fsi.oen.schema.template.xml;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.template.definition.ComChannelTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.EndpointTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.StepTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.SubscriptionTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.template.EndpointTemplateDefinitionListType;
import com.cerner.fsi.oen.schema.xml.bind.template.EndpointTemplateDefinitionListType.EndpointRef;
import com.cerner.fsi.oen.schema.xml.bind.template.EndpointTemplateDefinitionType;
import com.cerner.fsi.oen.schema.xml.bind.template.NamedEndpointTemplateDefinitionType;
import com.cerner.fsi.oen.schema.xml.bind.template.NamedStepTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.PropertiesTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionStepTemplateDefinitionListType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionStepTemplateDefinitionListType.Step;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionStepTemplateDefinitionListType.StepRef;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionTemplateDefinitionListType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionTemplateDefinitionType;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateType.Endpoints;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateType.Steps;

public class TemplateDefinitionBuilder extends BaseTemplateBuilder
{
   public TemplateDefinitionBuilder(ClassMappings classMappings)
   {
      super(classMappings);
   }

   public ComChannelTemplateDefinition createComChannelTemplateDefinition(TemplateType.Steps steps,
         TemplateType.Endpoints endpoints, TemplateType.ComChannel comChannel) throws TemplateException
   {
      final ComChannelTemplateDefinition comChannelTemplateDefinition = new ComChannelTemplateDefinition();

      populateComChannelTemplate(comChannelTemplateDefinition, comChannel);

      comChannelTemplateDefinition.setReadOnlyProperties(flagReadOnlyProperties(comChannel.getComChannelProperties()));

      if (comChannel.getRouter() == null)
      {
         comChannelTemplateDefinition.getRouterTemplate().setNoRouter(true);
      }
      else
      {
         comChannelTemplateDefinition.getRouterTemplate().setReadOnlyProperties(
               flagReadOnlyProperties(comChannel.getRouter().getRouterProperties()));
      }

      final Map<String, NamedStepTemplateType> refStepTemplateTypes = createReferenceableStepTemplateTypes(steps);

      final Map<String, EndpointTemplateDefinition> refEndpointTemplates = createReferenceableEndpointTemplates(endpoints);

      comChannelTemplateDefinition.setSourceEndpointTemplates(createEndpointTemplates(refStepTemplateTypes, refEndpointTemplates,
            comChannel.getSourceEndpoints()));

      comChannelTemplateDefinition.setDestinationEndpointTemplates(createEndpointTemplates(refStepTemplateTypes,
            refEndpointTemplates, comChannel.getDestinationEndpoints()));

      comChannelTemplateDefinition.setSubscriptionTemplates(createSubscriptionTemplateDefinitions(refStepTemplateTypes,
            comChannel.getSubscriptions()));

      return comChannelTemplateDefinition;
   }

   private List<EndpointTemplateDefinition> createEndpointTemplates(Map<String, NamedStepTemplateType> refStepTemplates,
         Map<String, EndpointTemplateDefinition> refEndpointTemplates,
         EndpointTemplateDefinitionListType endpointTemplateDefinitionListType) throws TemplateException
   {
      final List<EndpointTemplateDefinition> endpointTemplateDefinitions;

      if (endpointTemplateDefinitionListType != null)
      {
         endpointTemplateDefinitions = new ArrayList<EndpointTemplateDefinition>(
               endpointTemplateDefinitionListType.getEndpointRef().size() + endpointTemplateDefinitionListType.getEndpoint().size());

         for (EndpointRef endpointRef : endpointTemplateDefinitionListType.getEndpointRef())
         {
            if (endpointRef.getName() == null)
            {
               throw new TemplateException();
            }

            EndpointTemplateDefinition endpointTemplateDefinition = refEndpointTemplates.get(endpointRef.getName());
            if (endpointTemplateDefinition == null)
            {
               throw new TemplateException();
            }

            endpointTemplateDefinitions.add(endpointTemplateDefinition);
         }

         for (EndpointTemplateDefinitionType endpointType : endpointTemplateDefinitionListType.getEndpoint())
         {
            endpointTemplateDefinitions.add(createEndpointTemplateDefinition(refStepTemplates, endpointType));
         }
      }
      else
      {
         endpointTemplateDefinitions = new ArrayList<EndpointTemplateDefinition>(0);
      }

      return endpointTemplateDefinitions;
   }

   private Map<String, NamedStepTemplateType> createReferenceableStepTemplateTypes(Steps steps) throws TemplateException
   {
      final Map<String, NamedStepTemplateType> stepTemplateTypes;

      if (steps != null)
      {
         stepTemplateTypes = new HashMap<String, NamedStepTemplateType>(steps.getStep().size());

         for (NamedStepTemplateType stepTemplateType : steps.getStep())
         {
            stepTemplateTypes.put(stepTemplateType.getName(), stepTemplateType);
         }
      }
      else
      {
         stepTemplateTypes = new HashMap<String, NamedStepTemplateType>(0);
      }

      return stepTemplateTypes;
   }

   private Map<String, EndpointTemplateDefinition> createReferenceableEndpointTemplates(Endpoints endpoints)
         throws TemplateException
   {
      final Map<String, EndpointTemplateDefinition> endpointTemplateDefinitions;

      if (endpoints != null)
      {
         endpointTemplateDefinitions = new HashMap<String, EndpointTemplateDefinition>(endpoints.getEndpoint().size());

         for (NamedEndpointTemplateDefinitionType endpointTemplateType : endpoints.getEndpoint())
         {
            endpointTemplateDefinitions.put(endpointTemplateType.getName(), createEndpointTemplateDefinition(endpointTemplateType));
         }
      }
      else
      {
         endpointTemplateDefinitions = new HashMap<String, EndpointTemplateDefinition>(0);
      }

      return endpointTemplateDefinitions;
   }

   public StepTemplateDefinition createStepTemplateDefinition(NamedStepTemplateType stepType) throws TemplateException
   {
      final StepTemplateDefinition stepTemplateDefinition = new StepTemplateDefinition();

      populateStepTemplate(stepTemplateDefinition, stepType);

      return stepTemplateDefinition;
   }

   private StepTemplateDefinition createStepTemplateDefinition(SubscriptionStepTemplateDefinitionListType.StepRef stepType,
         NamedStepTemplateType referencedStepTemplateDefinition) throws TemplateException
   {
      final StepTemplateDefinition stepTemplateDefinition = new StepTemplateDefinition();

      populateStepTemplate(stepTemplateDefinition, referencedStepTemplateDefinition);

      stepTemplateDefinition.setOptional(stepType.isOptional());
      stepTemplateDefinition.setWorkPoolName(stepType.getWorkPool());

      return stepTemplateDefinition;
   }

   public StepTemplateDefinition createStepTemplateDefinition(SubscriptionStepTemplateDefinitionListType.Step stepType)
         throws TemplateException
   {
      final StepTemplateDefinition stepTemplateDefinition = new StepTemplateDefinition();

      populateStepTemplate(stepTemplateDefinition, stepType);

      stepTemplateDefinition.setOptional(stepType.isOptional());
      stepTemplateDefinition.setWorkPoolName(stepType.getWorkPool());

      return stepTemplateDefinition;
   }

   public EndpointTemplateDefinition createEndpointTemplateDefinition(NamedEndpointTemplateDefinitionType endpointType)
         throws TemplateException
   {
      final EndpointTemplateDefinition endpointTemplateDefinition = new EndpointTemplateDefinition();

      populateEndpointTemplate(endpointTemplateDefinition, endpointType);
      // TODO subscriptions

      return endpointTemplateDefinition;
   }

   public EndpointTemplateDefinition createEndpointTemplateDefinition(Map<String, NamedStepTemplateType> refStepTemplates,
         EndpointTemplateDefinitionType endpointType) throws TemplateException
   {
      final EndpointTemplateDefinition endpointTemplateDefinition = new EndpointTemplateDefinition();

      populateEndpointTemplate(endpointTemplateDefinition, endpointType);
      endpointTemplateDefinition.setSubscriptionTemplates(createSubscriptionTemplateDefinitions(refStepTemplates,
            endpointType.getSubscriptions()));

      if (endpointType.getMin() != null)
      {
         endpointTemplateDefinition.setMinEndpoints(endpointType.getMin());
      }
      if (endpointType.getMax() != null)
      {
         endpointTemplateDefinition.setMaxEndpoints(endpointType.getMax());
      }

      return endpointTemplateDefinition;
   }

   protected void populateEndpointTemplate(EndpointTemplateDefinition endpointTemplateDefinition,
         EndpointTemplateDefinitionType endpointType) throws TemplateException
   {
      super.populateEndpointTemplate(endpointTemplateDefinition, endpointType);

      endpointTemplateDefinition.setReadOnlyProperties(flagReadOnlyProperties(endpointType.getEndpointProperties()));

      if (endpointType.getConnectionAdapter() != null)
      {
         endpointTemplateDefinition.getConnectionAdapterTemplate().setReadOnlyProperties(
               flagReadOnlyProperties(endpointType.getConnectionAdapter().getConnectionProperties()));
      }

      if (endpointType.getProtocol() != null)
      {
         endpointTemplateDefinition.getProtocolTemplate().setReadOnlyProperties(
               flagReadOnlyProperties(endpointType.getProtocol().getProtocolProperties()));
      }
   }

   public Collection<SubscriptionTemplateDefinition> createSubscriptionTemplateDefinitions(
         Map<String, NamedStepTemplateType> refStepTemplates,
         SubscriptionTemplateDefinitionListType subscriptionTemplateDefinitionListType) throws TemplateException
   {
      final Collection<SubscriptionTemplateDefinition> subscriptionTemplateDefinitions;

      if (subscriptionTemplateDefinitionListType != null)
      {
         subscriptionTemplateDefinitions = new ArrayList<SubscriptionTemplateDefinition>(
               subscriptionTemplateDefinitionListType.getSubscription().size());

         for (SubscriptionTemplateDefinitionType subscriptionType : subscriptionTemplateDefinitionListType.getSubscription())
         {
            subscriptionTemplateDefinitions.add(createSubscriptionTemplateDefinition(refStepTemplates, subscriptionType));
         }
      }
      else
      {
         subscriptionTemplateDefinitions = new ArrayList<SubscriptionTemplateDefinition>(0);
      }

      return subscriptionTemplateDefinitions;
   }

   public SubscriptionTemplateDefinition createSubscriptionTemplateDefinition(Map<String, NamedStepTemplateType> refStepTemplates,
         SubscriptionTemplateDefinitionType subscriptionType) throws TemplateException
   {
      final SubscriptionTemplateDefinition subscriptionTemplateDefinition = new SubscriptionTemplateDefinition();

      subscriptionTemplateDefinition.setEvent((OpenEngineEvent) createDescribedProperties(
            createDescribedType(classMappings.get(OpenEngineEvent.class, subscriptionType.getEvent())),
            subscriptionType.getSubscriptionProperties()));

      final List<StepTemplateDefinition> stepTemplateDefinitions;

      if (subscriptionType.getSteps() != null)
      {
         stepTemplateDefinitions = new ArrayList<StepTemplateDefinition>(subscriptionType.getSteps().getStepRefOrStep().size());

         for (Object stepRefOrStep : subscriptionType.getSteps().getStepRefOrStep())
         {
            StepTemplateDefinition stepTemplateDefinition;

            if (stepRefOrStep instanceof StepRef)
            {
               StepRef stepRef = (StepRef) stepRefOrStep;

               if (stepRef.getName() == null)
               {
                  throw new TemplateException();
               }

               NamedStepTemplateType referencedStepTemplateType = refStepTemplates.get(stepRef.getName());
               if (referencedStepTemplateType == null)
               {
                  throw new TemplateException("missing step reference with name: "+stepRef.getName());
               }

               stepTemplateDefinition = createStepTemplateDefinition((StepRef) stepRefOrStep, referencedStepTemplateType);
            }
            else
            {
               stepTemplateDefinition = createStepTemplateDefinition((Step) stepRefOrStep);
            }

            stepTemplateDefinitions.add(stepTemplateDefinition);
         }
      }
      else
      {
         stepTemplateDefinitions = new ArrayList<StepTemplateDefinition>(0);
      }

      subscriptionTemplateDefinition.setStepTemplates(stepTemplateDefinitions);

      return subscriptionTemplateDefinition;
   }

   private Set<String> flagReadOnlyProperties(final PropertiesTemplateType propertiesTemplateType)
   {
      if (propertiesTemplateType == null)
      {
         return new HashSet<String>(0);
      }

      Map<String, String> propertiesMap = XmlSchemaUtils.propertiesToMap(propertiesTemplateType);

      return propertiesMap.keySet();
   }
}
