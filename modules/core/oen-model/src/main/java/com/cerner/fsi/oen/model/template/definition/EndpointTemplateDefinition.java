package com.cerner.fsi.oen.model.template.definition;

import java.util.HashSet;
import java.util.Set;

import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpointPropertiesImpl;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointProperties;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpointPropertiesImpl;
import com.cerner.fsi.oen.model.template.BaseEndpointTemplate;
import com.cerner.fsi.oen.model.template.EndpointTemplate;
import com.cerner.fsi.oen.model.template.definition.util.TemplateDefinitionUtils;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class EndpointTemplateDefinition extends
      BaseEndpointTemplate<ConnectionAdapterTemplateDefinition, ProtocolTemplateDefinition, SubscriptionTemplateDefinition>
      implements TemplateDefinition<EndpointTemplate>
{
   private Set<String> readOnlyProperties;

   private int minEndpoints;

   private int maxEndpoints;

   public EndpointTemplateDefinition()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.template.BaseEndpointTemplate#initConnectionAdapterTemplate()
    */
   @Override
   protected ConnectionAdapterTemplateDefinition initConnectionAdapterTemplate()
   {
      return new ConnectionAdapterTemplateDefinition();
   }

   /**
    * @see com.cerner.fsi.oen.model.template.BaseEndpointTemplate#initProtocolTemplate()
    */
   @Override
   protected ProtocolTemplateDefinition initProtocolTemplate()
   {
      return new ProtocolTemplateDefinition();
   }

   /**
    * @see com.cerner.fsi.oen.model.template.definition.TemplateDefinition#mergeTemplate(com.cerner.fsi.oen.model.template.Template)
    */
   @Override
   public EndpointTemplate mergeTemplate(EndpointTemplate templateInput) throws TemplateException
   {
      EndpointTemplate mergedTemplate = new EndpointTemplate();

      mergedTemplate.setName(templateInput.getName());
      mergedTemplate.setEndpointType(TemplateDefinitionUtils.mergeValues(getEndpointType(), templateInput.getEndpointType()));

      EndpointProperties mergedEndpointProperties;
      try
      {
         mergedEndpointProperties = createEndpointProperties(mergedTemplate.getEndpointType());
      }
      catch (Exception e)
      {
         throw new TemplateException(e);
      }

      TemplateDefinitionUtils.mergeProperties(mergedEndpointProperties, getEndpointProperties(),
            templateInput.getEndpointProperties());
      mergedTemplate.setEndpointProperties(mergedEndpointProperties);

      mergedTemplate.setConnectionAdapterTemplate(getConnectionAdapterTemplate().mergeTemplate(
            templateInput.getConnectionAdapterTemplate()));

      mergedTemplate.setProtocolTemplate(getProtocolTemplate().mergeTemplate(templateInput.getProtocolTemplate()));

      mergedTemplate.setSubscriptionTemplates(TemplateDefinitionUtils.mergeSubscriptions(getSubscriptionTemplates(),
            templateInput.getSubscriptionTemplates()));

      mergedTemplate.setDescription(TemplateDefinitionUtils.mergeValues(getDescription(), templateInput.getDescription()));

      return mergedTemplate;
   }

   private EndpointProperties createEndpointProperties(Class<? extends Endpoint> endpointType)
   {
      if (SourceEndpoint.class.isAssignableFrom(endpointType))
      {
         return new SourceEndpointPropertiesImpl();
      }
      else if (DestinationEndpoint.class.isAssignableFrom(endpointType))
      {
         return new DestinationEndpointPropertiesImpl();
      }
      else
      {
         throw new IllegalStateException("[endpointType = " + endpointType + "]");
      }
   }

   /**
    * @return the minEndpoints
    */
   public int getMinEndpoints()
   {
      return minEndpoints;
   }

   /**
    * @param minEndpoints
    *           the minEndpoints to set
    */
   public void setMinEndpoints(int minEndpoints)
   {
      this.minEndpoints = minEndpoints;
   }

   /**
    * @return the maxEndpoints
    */
   public int getMaxEndpoints()
   {
      return maxEndpoints;
   }

   /**
    * @param maxEndpoints
    *           the maxEndpoints to set
    */
   public void setMaxEndpoints(int maxEndpoints)
   {
      this.maxEndpoints = maxEndpoints;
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
