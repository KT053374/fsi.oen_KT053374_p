/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.schema.template.xml;

import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedPropertiesMappingRule;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.property.HasDescribedProperties;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.common.util.ReflectionUtils;
import com.cerner.fsi.oen.model.comchannel.ComChannelPropertiesImpl;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpointPropertiesImpl;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointProperties;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpointPropertiesImpl;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.model.router.RouterProperties;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.template.BaseComChannelTemplate;
import com.cerner.fsi.oen.model.template.BaseEndpointTemplate;
import com.cerner.fsi.oen.model.template.BaseStepTemplate;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.xml.EndpointTypeUtils;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.template.BaseComChannelTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.BaseEndpointTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.BaseStepTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.ConnectionAdapterTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.PropertiesTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.ProtocolTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.RouterTemplateType;

abstract class BaseTemplateBuilder
{
   protected final ClassMappings classMappings;

   public BaseTemplateBuilder(ClassMappings classMappings)
   {
      this.classMappings = classMappings;
   }

   protected void populateComChannelTemplate(BaseComChannelTemplate<?, ?, ?> comChannelTemplate,
         BaseComChannelTemplateType comChannelType) throws TemplateException
   {
      comChannelTemplate.setChannelType(comChannelType.getType());
      comChannelTemplate.setDescription(comChannelType.getDescription());
      comChannelTemplate.setAutostart(comChannelType.isAutostart());

      final ComChannelPropertiesImpl comChannelProperties = new ComChannelPropertiesImpl();
      if (comChannelType.getComChannelProperties() != null)
      {
         final Map<String, String> comChannelPropertiesMap = XmlSchemaUtils.propertiesToMap(comChannelType.getComChannelProperties());

         new PropertyMapper.To(comChannelProperties, new DescribedPropertiesMappingRule(true))
         {
            @Override
            public Object forEachProperty(String propName)
            {
               return comChannelPropertiesMap.get(propName);
            }
         };
      }
      comChannelTemplate.setComChannelProperties(comChannelProperties);

      final RouterTemplateType routerTemplateType = comChannelType.getRouter();
      if (routerTemplateType != null)
      {
         if (routerTemplateType.getType() != null)
         {
            Class<? extends Router> routerClass = classMappings.get(Router.class, routerTemplateType.getType());

            Router router = (Router) createDescribedType(routerClass);
            router.setRouterProperties((RouterProperties) createDescribedProperties(router,
                  routerTemplateType.getRouterProperties()));
            comChannelTemplate.getRouterTemplate().setRouter(router);
         }
         else if (routerTemplateType.getRouterProperties() != null)
         {
            throw new TemplateException();
         }
      }
   }

   protected void populateStepTemplate(BaseStepTemplate stepTemplate, BaseStepTemplateType stepType) throws TemplateException
   {
      final Class<? extends DescribedType> stepClass = classMappings.get(Step.class, stepType.getType());

      BaseStep baseStep = (BaseStep) createDescribedProperties(createDescribedType(stepClass), stepType.getStepProperties());

      baseStep.setDescription(stepType.getDescription());

      stepTemplate.setStep(baseStep);
   }

   protected void populateEndpointTemplate(BaseEndpointTemplate<?, ?, ?> endpointTemplate, BaseEndpointTemplateType endpointType)
         throws TemplateException
   {
      final Class<? extends Endpoint> endpointClass = EndpointTypeUtils.convertEndpointTypeEnumToClass(endpointType.getType());

      if (endpointClass != null)
      {
         endpointTemplate.setEndpointType(endpointClass);

         final EndpointProperties endpointProperties;

         if (SourceEndpoint.class.isAssignableFrom(endpointClass))
         {
            endpointProperties = new SourceEndpointPropertiesImpl();
         }
         else if (DestinationEndpoint.class.isAssignableFrom(endpointClass))
         {
            endpointProperties = new DestinationEndpointPropertiesImpl();
         }
         else
         {
            throw new IllegalArgumentException();
         }

         if (endpointType.getEndpointProperties() != null)
         {
            final Map<String, String> endpointPropertiesMap = XmlSchemaUtils.propertiesToMap(endpointType.getEndpointProperties());

            new PropertyMapper.To(endpointProperties, new DescribedPropertiesMappingRule(true))
            {
               @Override
               public Object forEachProperty(String propName)
               {
                  return endpointPropertiesMap.get(propName);
               }
            };
         }

         endpointTemplate.setEndpointProperties(endpointProperties);
      }
      else if (endpointType.getEndpointProperties() != null)
      {
         throw new TemplateException();
      }

      final ConnectionAdapterTemplateType connectionAdapterTemplateType = endpointType.getConnectionAdapter();
      if (connectionAdapterTemplateType != null)
      {
         if (connectionAdapterTemplateType.getType() != null)
         {
            Class<? extends ConnectionAdapter> connectionAdapterClass = classMappings.get(ConnectionAdapter.class,
                  connectionAdapterTemplateType.getType());

            ConnectionAdapter connectionAdapter = (ConnectionAdapter) createDescribedType(connectionAdapterClass);
            connectionAdapter.setConnectionProperties((ConnectionProperties) createDescribedProperties(connectionAdapter,
                  connectionAdapterTemplateType.getConnectionProperties()));
            endpointTemplate.getConnectionAdapterTemplate().setConnectionAdapter(connectionAdapter);
         }
         else if (connectionAdapterTemplateType.getConnectionProperties() != null)
         {
            throw new TemplateException();
         }
      }

      final ProtocolTemplateType protocolTemplateType = endpointType.getProtocol();
      if (protocolTemplateType != null)
      {
         if (protocolTemplateType.getType() != null)
         {
            Class<? extends Protocol> protocolClass = classMappings.get(Protocol.class, protocolTemplateType.getType());

            endpointTemplate.getProtocolTemplate().setProtocol(
                  (Protocol) createDescribedProperties(createDescribedType(protocolClass),
                        protocolTemplateType.getProtocolProperties()));
         }
         else if (protocolTemplateType.getProtocolProperties() != null)
         {
            throw new TemplateException();
         }
      }
   }

   protected DescribedType createDescribedType(Class<? extends DescribedType> describedTypeClass) throws TemplateException
   {
      final DescribedType describedType = (DescribedType) ReflectionUtils.newInstance(describedTypeClass);
      if (describedType == null)
      {
         throw new TemplateException("[describedTypeClass = " + describedTypeClass + "]");
      }

      return describedType;
   }

   protected DescribedProperties createDescribedProperties(DescribedType describedType,
         PropertiesTemplateType propertiesTemplateType)
   {
      final DescribedProperties describedProperties;
      if (describedType instanceof DescribedProperties)
      {
         describedProperties = (DescribedProperties) describedType;
      }
      else if (describedType instanceof HasDescribedProperties)
      {
         describedProperties = ((HasDescribedProperties) describedType).getDescribedProperties();
      }
      else
      {
         describedProperties = null;
      }

      if (propertiesTemplateType != null && describedProperties != null)
      {
         final Map<String, String> propertiesMap = XmlSchemaUtils.propertiesToMap(propertiesTemplateType);

         new PropertyMapper.To(describedProperties, new DescribedPropertiesMappingRule(true))
         {
            @Override
            public Object forEachProperty(String propName)
            {
               return propertiesMap.get(propName);
            }
         };
      }

      return describedProperties;
   }
}
