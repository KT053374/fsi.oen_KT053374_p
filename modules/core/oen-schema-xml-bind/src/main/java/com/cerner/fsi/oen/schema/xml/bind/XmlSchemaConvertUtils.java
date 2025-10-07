package com.cerner.fsi.oen.schema.xml.bind;

import com.cerner.fsi.oen.schema.xml.bind.config.ComChannelType;
import com.cerner.fsi.oen.schema.xml.bind.config.ConnectionAdapterType;
import com.cerner.fsi.oen.schema.xml.bind.config.ContextType;
import com.cerner.fsi.oen.schema.xml.bind.config.EndpointRefListType.EndpointRef;
import com.cerner.fsi.oen.schema.xml.bind.config.EndpointType;
import com.cerner.fsi.oen.schema.xml.bind.config.PropertiesType;
import com.cerner.fsi.oen.schema.xml.bind.config.ProtocolType;
import com.cerner.fsi.oen.schema.xml.bind.config.RouterType;
import com.cerner.fsi.oen.schema.xml.bind.config.StepType;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionListType;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionStepRefListType.StepRef;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionType;
import com.cerner.fsi.oen.schema.xml.bind.template.BaseEndpointTemplateType.EndpointTypes;
import com.cerner.fsi.oen.schema.xml.bind.template.ConnectionAdapterTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.EndpointTemplateInputListType;
import com.cerner.fsi.oen.schema.xml.bind.template.NamedEndpointTemplateInputType;
import com.cerner.fsi.oen.schema.xml.bind.template.NamedStepTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.ObjectFactory;
import com.cerner.fsi.oen.schema.xml.bind.template.PropertiesTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.ProtocolTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.RouterTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionStepTemplateInputListType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionTemplateInputListType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionTemplateInputType;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateInputType;

public class XmlSchemaConvertUtils
{
   public static TemplateInputType convertConfigToTemplateInput(ContextType contextType, String comChannelName,
         String templateName, ObjectFactory objectFactory)
   {
      TemplateInputType templateInputType = objectFactory.createTemplateInputType();

      templateInputType.setTemplate(templateName);

      if (contextType.getEndpoints() != null)
      {
         templateInputType.setEndpoints(objectFactory.createTemplateInputTypeEndpoints());

         for (EndpointType endpointType : contextType.getEndpoints().getEndpoint())
         {
            templateInputType.getEndpoints().getEndpoint().add(convertEndpointConfigToTemplateInput(endpointType, objectFactory));
         }
      }

      if (contextType.getSteps() != null)
      {
         templateInputType.setSteps(objectFactory.createTemplateInputTypeSteps());

         for (StepType stepType : contextType.getSteps().getStep())
         {
            templateInputType.getSteps().getStep().add(convertStepConfigToTemplateInput(stepType, objectFactory));
         }
      }

      if (contextType.getComChannels() != null)
      {
         for (ComChannelType comChannelType : contextType.getComChannels().getComChannel())
         {
            if (comChannelType.getName().equals(comChannelName))
            {
               templateInputType.setComChannel(convertComChannelConfigToTemplateInput(comChannelType, objectFactory));
            }
         }
      }

      return templateInputType;
   }

   private static NamedEndpointTemplateInputType convertEndpointConfigToTemplateInput(EndpointType endpointType,
         ObjectFactory objectFactory)
   {
      NamedEndpointTemplateInputType endpoint = objectFactory.createNamedEndpointTemplateInputType();

      endpoint.setName(endpointType.getName());
      endpoint.setType(EndpointTypes.fromValue(endpointType.getType().value()));
      endpoint.setDedicated(endpointType.isDedicated());
      endpoint.setExclusionary(endpointType.isExclusionary());
      endpoint.setDescription(endpointType.getDescription());

      ConnectionAdapterType connectionAdapterType = endpointType.getConnectionAdapter();
      if (connectionAdapterType != null)
      {
         ConnectionAdapterTemplateType connectionAdapter = objectFactory.createConnectionAdapterTemplateType();
         connectionAdapter.setType(connectionAdapterType.getType());
         connectionAdapter.setConnectionProperties(convertProperties(connectionAdapterType.getConnectionProperties(), objectFactory));

         endpoint.setConnectionAdapter(connectionAdapter);
      }

      ProtocolType protocolType = endpointType.getProtocol();
      if (protocolType != null)
      {
         ProtocolTemplateType protocol = objectFactory.createProtocolTemplateType();
         protocol.setType(protocolType.getType());
         protocol.setProtocolProperties(convertProperties(protocolType.getProtocolProperties(), objectFactory));

         endpoint.setProtocol(protocol);
      }

      endpoint.setEndpointProperties(convertProperties(endpointType.getEndpointProperties(), objectFactory));

      endpoint.setSubscriptions(convertSubscription(endpointType.getSubscriptions(), objectFactory));

      return endpoint;
   }

   private static NamedStepTemplateType convertStepConfigToTemplateInput(StepType stepType, ObjectFactory objectFactory)
   {
      NamedStepTemplateType step = objectFactory.createNamedStepTemplateType();

      step.setName(stepType.getName());
      step.setType(stepType.getType());
      step.setDescription(stepType.getDescription());
      step.setStepProperties(convertProperties(stepType.getStepProperties(), objectFactory));

      return step;
   }

   private static TemplateInputType.ComChannel convertComChannelConfigToTemplateInput(ComChannelType comChannelType,
         ObjectFactory objectFactory)
   {
      TemplateInputType.ComChannel comChannel = objectFactory.createTemplateInputTypeComChannel();

      comChannel.setName(comChannelType.getName());
      comChannel.setType(comChannelType.getType());
      comChannel.setAutostart(comChannelType.isAutostart());
      comChannel.setDescription(comChannelType.getDescription());

      if (comChannelType.getSourceEndpoints() != null)
      {
         comChannel.setSourceEndpoints(objectFactory.createEndpointTemplateInputListType());

         for (EndpointRef endpointRefType : comChannelType.getSourceEndpoints().getEndpointRef())
         {
            EndpointTemplateInputListType.EndpointRef endpoint = objectFactory.createEndpointTemplateInputListTypeEndpointRef();
            endpoint.setName(endpointRefType.getName());
            comChannel.getSourceEndpoints().getEndpointRef().add(endpoint);
         }
      }

      if (comChannelType.getDestinationEndpoints() != null)
      {
         comChannel.setDestinationEndpoints(objectFactory.createEndpointTemplateInputListType());

         for (EndpointRef endpointRefType : comChannelType.getDestinationEndpoints().getEndpointRef())
         {
            EndpointTemplateInputListType.EndpointRef endpoint = objectFactory.createEndpointTemplateInputListTypeEndpointRef();
            endpoint.setName(endpointRefType.getName());
            comChannel.getDestinationEndpoints().getEndpointRef().add(endpoint);
         }
      }

      RouterType routerType = comChannelType.getRouter();
      if (routerType != null)
      {
         RouterTemplateType router = objectFactory.createRouterTemplateType();
         router.setType(routerType.getType());

         router.setRouterProperties(convertProperties(routerType.getRouterProperties(), objectFactory));

         comChannelType.setRouter(routerType);
      }

      comChannel.setComChannelProperties(convertProperties(comChannelType.getComChannelProperties(), objectFactory));

      comChannel.setSubscriptions(convertSubscription(comChannelType.getSubscriptions(), objectFactory));

      return comChannel;
   }

   private static PropertiesTemplateType convertProperties(PropertiesType propertiesType, ObjectFactory objectFactory)
   {
      PropertiesTemplateType properties = null;

      if (propertiesType != null)
      {
         properties = objectFactory.createPropertiesTemplateType();

         for (PropertiesType.Property propType : propertiesType.getProperty())
         {
            PropertiesTemplateType.Property prop = objectFactory.createPropertiesTemplateTypeProperty();
            properties.getProperty().add(prop);

            prop.setName(propType.getName());
            prop.setValue(propType.getValue());
         }
      }

      return properties;
   }

   private static SubscriptionTemplateInputListType convertSubscription(SubscriptionListType subscriptionListType,
         ObjectFactory objectFactory)
   {
      SubscriptionTemplateInputListType subscriptionTemplateInputListType = null;

      if (subscriptionListType != null)
      {
         subscriptionTemplateInputListType = objectFactory.createSubscriptionTemplateInputListType();

         for (SubscriptionType subscriptionType : subscriptionListType.getSubscription())
         {
            SubscriptionTemplateInputType subscription = objectFactory.createSubscriptionTemplateInputType();

            subscription.setEvent(subscriptionType.getEvent());
            subscription.setBroadcast(subscriptionType.isBroadcast());

            if (subscriptionType.getSteps() != null)
            {
               SubscriptionStepTemplateInputListType steps = objectFactory.createSubscriptionStepTemplateInputListType();
               subscription.setSteps(steps);

               for (StepRef stepRefType : subscriptionType.getSteps().getStepRef())
               {
                  SubscriptionStepTemplateInputListType.StepRef step = objectFactory.createSubscriptionStepTemplateInputListTypeStepRef();
                  step.setName(stepRefType.getName());
                  step.setSequence(stepRefType.getSequence());

                  steps.getStepRefOrStep().add(step);
               }
            }

            subscription.setSubscriptionProperties(convertProperties(subscriptionType.getSubscriptionProperties(), objectFactory));

            subscriptionTemplateInputListType.getSubscription().add(subscription);
         }
      }

      return subscriptionTemplateInputListType;
   }
}
