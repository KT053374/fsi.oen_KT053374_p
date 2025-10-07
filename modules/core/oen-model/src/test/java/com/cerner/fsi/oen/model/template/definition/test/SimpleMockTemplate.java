/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition.test;

import com.cerner.fsi.oen.model.connection.test.StringListTestConnectionAdapter;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpointPropertiesImpl;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpointPropertiesImpl;
import com.cerner.fsi.oen.model.event.test.ConnectTestEvent;
import com.cerner.fsi.oen.model.protocol.test.SimpleTestProtocol;
import com.cerner.fsi.oen.model.router.test.SimpleTestRouter;
import com.cerner.fsi.oen.model.step.test.SimpleTestStep;
import com.cerner.fsi.oen.model.template.BaseOenTemplate;
import com.cerner.fsi.oen.model.template.definition.ComChannelTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.ConnectionAdapterTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.EndpointTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.ProtocolTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.RootTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.RouterTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.StepTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.SubscriptionTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.model.template.definition.loader.test.MockTemplateDefinitionLoaderFactory;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class SimpleMockTemplate extends BaseOenTemplate
{
   public SimpleMockTemplate() throws TemplateException
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.template.BaseOenTemplate#getEntityName()
    */
   @Override
   protected String getEntityName()
   {
      return "SimpleMockTemplate";
   }

   /**
    * @see com.cerner.fsi.oen.model.template.BaseOenTemplate#getTemplateUriString(java.lang.String)
    */
   @Override
   protected String getTemplateUriString(String entityName)
   {
      return getEntityName();
   }

   /**
    * @see com.cerner.fsi.oen.model.template.BaseOenTemplate#load()
    */
   @Override
   protected void load() throws TemplateException
   {
      MockTemplateDefinitionLoaderFactory.setThreadLocalTestRootTemplateDefinition(templateUri,
            new SimpleTestTemplateRootDefinition());

      super.load();

      MockTemplateDefinitionLoaderFactory.removeThreadLocalTestRootTemplateDefinition(templateUri);
   }

   public static class SimpleTestTemplateRootDefinition extends RootTemplateDefinition
   {
      public SimpleTestTemplateRootDefinition()
      {
         ComChannelTemplateDefinition channelTemplateDefinition = new ComChannelTemplateDefinition();
         channelTemplateDefinition.setChannelType("SimpleTestComChannelType");
         channelTemplateDefinition.setAutostart(true);

         setComChannelTemplate(channelTemplateDefinition);

         // router

         RouterTemplateDefinition routerTemplateDefinition = new RouterTemplateDefinition();
         routerTemplateDefinition.setRouter(new SimpleTestRouter());
         channelTemplateDefinition.setRouterTemplate(routerTemplateDefinition);

         // source endpoint

         EndpointTemplateDefinition sourceEndpointTemplateDefinition = new EndpointTemplateDefinition();
         sourceEndpointTemplateDefinition.setEndpointType(SourceEndpoint.class);
         sourceEndpointTemplateDefinition.setEndpointProperties(new SourceEndpointPropertiesImpl());
         sourceEndpointTemplateDefinition.setMinEndpoints(1);
         sourceEndpointTemplateDefinition.setMaxEndpoints(1);

         ConnectionAdapterTemplateDefinition sourceConnectionAdapterTemplateDefinition = new ConnectionAdapterTemplateDefinition();
         sourceConnectionAdapterTemplateDefinition.setConnectionAdapter(new StringListTestConnectionAdapter());
         sourceEndpointTemplateDefinition.setConnectionAdapterTemplate(sourceConnectionAdapterTemplateDefinition);

         ProtocolTemplateDefinition sourceProtocolTemplateDefinition = new ProtocolTemplateDefinition();
         sourceProtocolTemplateDefinition.setProtocol(new SimpleTestProtocol());
         sourceEndpointTemplateDefinition.setProtocolTemplate(sourceProtocolTemplateDefinition);

         channelTemplateDefinition.getSourceEndpointTemplates().add(sourceEndpointTemplateDefinition);

         // destination endpoint

         EndpointTemplateDefinition destinationEndpointTemplateDefinition = new EndpointTemplateDefinition();
         destinationEndpointTemplateDefinition.setEndpointType(DestinationEndpoint.class);
         sourceEndpointTemplateDefinition.setEndpointProperties(new DestinationEndpointPropertiesImpl());
         destinationEndpointTemplateDefinition.setMinEndpoints(1);
         destinationEndpointTemplateDefinition.setMaxEndpoints(1);

         ConnectionAdapterTemplateDefinition destinationConnectionAdapterTemplateDefinition = new ConnectionAdapterTemplateDefinition();
         destinationConnectionAdapterTemplateDefinition.setConnectionAdapter(new StringListTestConnectionAdapter());
         destinationEndpointTemplateDefinition.setConnectionAdapterTemplate(destinationConnectionAdapterTemplateDefinition);

         ProtocolTemplateDefinition destinationProtocolTemplateDefinition = new ProtocolTemplateDefinition();
         destinationProtocolTemplateDefinition.setProtocol(new SimpleTestProtocol());
         destinationEndpointTemplateDefinition.setProtocolTemplate(destinationProtocolTemplateDefinition);

         channelTemplateDefinition.getDestinationEndpointTemplates().add(destinationEndpointTemplateDefinition);

         // destination endpoint subscription

         SubscriptionTemplateDefinition subscriptionTemplateDefinition = new SubscriptionTemplateDefinition();
         ConnectTestEvent event = new ConnectTestEvent((OenContext) null);
         event.setProp("test");
         subscriptionTemplateDefinition.setEvent(event);
         StepTemplateDefinition stepTemplateDefinition = new StepTemplateDefinition();
         stepTemplateDefinition.setStep(new SimpleTestStep("test"));
         subscriptionTemplateDefinition.getStepTemplates().add(stepTemplateDefinition);
         destinationEndpointTemplateDefinition.getSubscriptionTemplates().add(subscriptionTemplateDefinition);
      }
   }
}
