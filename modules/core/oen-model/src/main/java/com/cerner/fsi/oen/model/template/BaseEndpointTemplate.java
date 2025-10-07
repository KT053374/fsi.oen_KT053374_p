package com.cerner.fsi.oen.model.template;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedProperties.Properties;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointProperties;

@Properties(describeAll = false)
public abstract class BaseEndpointTemplate<C extends BaseConnectionAdapterTemplate, P extends BaseProtocolTemplate, S extends BaseSubscriptionTemplate<?>>
      implements DescribedType, DescribedProperties
{
   @Property
   private Class<? extends Endpoint> endpointType;

   @Property
   private EndpointProperties endpointProperties;

   @Property
   private C connectionAdapterTemplate;

   @Property
   private P protocolTemplate;

   @Property
   private Collection<S> subscriptionTemplates;

   @Property
   private String description;

   public BaseEndpointTemplate()
   {
   }

   /**
    * @return the endpointType
    */
   public Class<? extends Endpoint> getEndpointType()
   {
      return endpointType;
   }

   /**
    * @param endpointType
    *           the endpointType to set
    */
   public void setEndpointType(Class<? extends Endpoint> endpointType)
   {
      this.endpointType = endpointType;
   }

   /**
    * @return the endpointProperties
    */
   public EndpointProperties getEndpointProperties()
   {
      return endpointProperties;
   }

   /**
    * @param endpointProperties
    *           the endpointProperties to set
    */
   public void setEndpointProperties(EndpointProperties endpointProperties)
   {
      this.endpointProperties = endpointProperties;
   }

   /**
    * @return the connectionAdapterTemplate
    */
   public C getConnectionAdapterTemplate()
   {
      if (connectionAdapterTemplate == null)
      {
         connectionAdapterTemplate = initConnectionAdapterTemplate();
      }
      return connectionAdapterTemplate;
   }

   protected abstract C initConnectionAdapterTemplate();

   /**
    * @param connectionAdapterTemplate
    *           the connectionAdapterTemplate to set
    */
   public void setConnectionAdapterTemplate(C connectionAdapterTemplate)
   {
      this.connectionAdapterTemplate = connectionAdapterTemplate;
   }

   /**
    * @return the protocolTemplate
    */
   public P getProtocolTemplate()
   {
      if (protocolTemplate == null)
      {
         protocolTemplate = initProtocolTemplate();
      }
      return protocolTemplate;
   }

   protected abstract P initProtocolTemplate();

   /**
    * @param protocolTemplate
    *           the protocolTemplate to set
    */
   public void setProtocolTemplate(P protocolTemplate)
   {
      this.protocolTemplate = protocolTemplate;
   }

   /**
    * @return the subscriptionTemplates
    */
   public Collection<S> getSubscriptionTemplates()
   {
      if (subscriptionTemplates == null)
      {
         subscriptionTemplates = new ArrayList<S>(0);
      }
      return subscriptionTemplates;
   }

   /**
    * @param subscriptionTemplates
    *           the subscriptionTemplates to set
    */
   public void setSubscriptionTemplates(Collection<S> subscriptionTemplates)
   {
      this.subscriptionTemplates = subscriptionTemplates;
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
    * @see com.cerner.fsi.oen.model.template.EndpointTemplate#getDescribedPropertiesStringMap(MappingRule...)
    */
   @Override
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }
}
