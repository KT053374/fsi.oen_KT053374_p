package com.cerner.fsi.oen.model.template;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedProperties.Properties;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.comchannel.ComChannelPropertiesImpl;

@Properties(describeAll = false)
public abstract class BaseComChannelTemplate<E extends BaseEndpointTemplate<?, ?, ?>, R extends BaseRouterTemplate, S extends BaseSubscriptionTemplate<?>>
      implements DescribedType, DescribedProperties
{
   @Property
   private String channelType;

   @Property
   private Boolean autostart;

   @Property
   private ComChannelPropertiesImpl comChannelProperties;

   @Property
   private List<E> sourceEndpointTemplates;

   @Property
   private List<E> destinationEndpointTemplates;

   @Property
   private R routerTemplate;

   @Property
   private Collection<S> subscriptionTemplates;

   @Property
   private String description;

   public BaseComChannelTemplate()
   {
   }

   /**
    * @return the comChannelProperties
    */
   public ComChannelPropertiesImpl getComChannelProperties()
   {
      return comChannelProperties;
   }

   /**
    * @param comChannelProperties
    *           the comChannelProperties to set
    */
   public void setComChannelProperties(ComChannelPropertiesImpl comChannelProperties)
   {
      this.comChannelProperties = comChannelProperties;
   }

   /**
    * @return the comChannelType
    */
   public String getChannelType()
   {
      return channelType;
   }

   /**
    * @param channelType
    *           the comChannelType to set
    */
   public void setChannelType(String channelType)
   {
      this.channelType = channelType;
   }

   /**
    * @return the autostart
    */
   public Boolean getAutostart()
   {
      return autostart;
   }

   /**
    * @param autostart
    *           the autostart to set
    */
   public void setAutostart(Boolean autostart)
   {
      this.autostart = autostart;
   }

   /**
    * @return the sourceEndpointTemplates
    */
   public List<E> getSourceEndpointTemplates()
   {
      if (sourceEndpointTemplates == null)
      {
         sourceEndpointTemplates = new ArrayList<E>(0);
      }
      return sourceEndpointTemplates;
   }

   /**
    * @param sourceEndpointTemplates
    *           the sourceEndpointTemplates to set
    */
   public void setSourceEndpointTemplates(List<E> sourceEndpointTemplates)
   {
      this.sourceEndpointTemplates = sourceEndpointTemplates;
   }

   /**
    * @return the destinationEndpointTemplates
    */
   public List<E> getDestinationEndpointTemplates()
   {
      if (destinationEndpointTemplates == null)
      {
         destinationEndpointTemplates = new ArrayList<E>(0);
      }
      return destinationEndpointTemplates;
   }

   /**
    * @param destinationEndpointTemplates
    *           the destinationEndpointTemplates to set
    */
   public void setDestinationEndpointTemplates(List<E> destinationEndpointTemplates)
   {
      this.destinationEndpointTemplates = destinationEndpointTemplates;
   }

   /**
    * @return the routerTemplate
    */
   public R getRouterTemplate()
   {
      if (routerTemplate == null)
      {
         routerTemplate = initRouterTemplate();
      }
      return routerTemplate;
   }

   protected abstract R initRouterTemplate();

   /**
    * @param routerTemplate
    *           the routerTemplate to set
    */
   public void setRouterTemplate(R routerTemplate)
   {
      this.routerTemplate = routerTemplate;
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
    * @see com.cerner.fsi.oen.model.template.ComChannelTemplate#getDescribedPropertiesStringMap(MappingRule...)
    */
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }
}
