package com.cerner.fsi.oen.model.plugin.util;

import java.lang.annotation.Annotation;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.model.template.definition.ComChannelTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.ConnectionAdapterTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.EndpointTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.ProtocolTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.RouterTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.StepTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.TemplateDefinition;
import com.cerner.fsi.oen.plugin.OenPluginRegistry;
import com.cerner.fsi.oen.plugin.OenPluginType;
import com.cerner.fsi.oen.stats.descriptor.Descriptor;
import com.cerner.fsi.oen.stats.descriptor.PropertyDescriptor;
import com.cerner.fsi.oen.stats.descriptor.TypeDescriptor;
import com.cerner.fsi.oen.stats.util.TypeDescriptorConverter;

public class OenPluginTypeDescriptorConverter extends TypeDescriptorConverter
{
   private OenPluginRegistry oenPluginRegistry;

   public OenPluginTypeDescriptorConverter(OenPluginRegistry oenPluginRegistry)
   {
      this.oenPluginRegistry = oenPluginRegistry;
   }

   protected void doConvertDescribedType(TypeDescriptor descriptor, DescribedType describedTypeInstance,
         Class<? extends DescribedType> describedType, ClassMappings classMappings)
   {
      final Map<String, String> customAttributes = descriptor.getCustomAttributes();

      if (describedTypeInstance instanceof OpenEngineEvent)
      {
         if (describedTypeInstance instanceof OpenEngineException)
         {
            customAttributes.put("isException", "true");
         }

         if (describedTypeInstance instanceof EndpointLevelEvent)
         {
            customAttributes.put("level", "endpoint");
         }
         else if (describedTypeInstance instanceof ChannelLevelEvent)
         {
            customAttributes.put("level", "channel");
         }
         else
         {
            customAttributes.put("level", "global");
         }
      }
      else if (describedTypeInstance instanceof TemplateDefinition<?>)
      {
         doConvertTemplateDefinition(descriptor, (TemplateDefinition<?>) describedTypeInstance, customAttributes);
      }
      else
      {
         super.doConvertDescribedType(descriptor, describedTypeInstance, describedType, classMappings);
      }
   }

   private void doConvertTemplateDefinition(TypeDescriptor typeDescriptor, TemplateDefinition<?> templateDefinition,
         Map<String, String> customAttributes)
   {
      if (templateDefinition instanceof StepTemplateDefinition)
      {
         StepTemplateDefinition stepTemplateDefinition = (StepTemplateDefinition) templateDefinition;

         setReadyOnlyProperties(stepTemplateDefinition, typeDescriptor, "step");

         customAttributes.put("isOptional", String.valueOf(stepTemplateDefinition.isOptional()));
      }
      else if (templateDefinition instanceof EndpointTemplateDefinition)
      {
         EndpointTemplateDefinition endpointTemplateDefinition = (EndpointTemplateDefinition) templateDefinition;

         setReadyOnlyProperties(endpointTemplateDefinition, typeDescriptor, "endpointProperties");

         customAttributes.put("minEndpoints", String.valueOf(endpointTemplateDefinition.getMinEndpoints()));
         customAttributes.put("maxEndpoints", String.valueOf(endpointTemplateDefinition.getMaxEndpoints()));
      }
      else if (templateDefinition instanceof ConnectionAdapterTemplateDefinition)
      {
         ConnectionAdapterTemplateDefinition connectionAdapterTemplateDefintiion = (ConnectionAdapterTemplateDefinition) templateDefinition;

         setReadyOnlyProperties(connectionAdapterTemplateDefintiion, typeDescriptor, "connectionAdapter");
      }
      else if (templateDefinition instanceof ProtocolTemplateDefinition)
      {
         ProtocolTemplateDefinition protocolTemplateDefinition = (ProtocolTemplateDefinition) templateDefinition;

         setReadyOnlyProperties(protocolTemplateDefinition, typeDescriptor, "protocol");
      }
      else if (templateDefinition instanceof ComChannelTemplateDefinition)
      {
         ComChannelTemplateDefinition comChannelTemplateDefinition = (ComChannelTemplateDefinition) templateDefinition;

         setReadyOnlyProperties(comChannelTemplateDefinition, typeDescriptor, "comChannelProperties");
      }
      else if (templateDefinition instanceof RouterTemplateDefinition)
      {
         RouterTemplateDefinition routerTemplateDefinition = (RouterTemplateDefinition) templateDefinition;

         setReadyOnlyProperties(routerTemplateDefinition, typeDescriptor, "router");

         customAttributes.put("isNoRouter", String.valueOf(routerTemplateDefinition.isNoRouter()));
      }
   }

   private void setReadyOnlyProperties(TemplateDefinition<?> templateDefinition, TypeDescriptor typeDescriptor,
         String propertiesTypeName)
   {
      Set<String> readOnlyProperties = templateDefinition.getReadOnlyProperties();
      if (readOnlyProperties.size() > 0)
      {
         for (Descriptor templateDescriptor : typeDescriptor.getChildren())
         {
            if (propertiesTypeName.equals(templateDescriptor.getName()) && templateDescriptor instanceof TypeDescriptor)
            {
               for (Descriptor propertyDescriptor : ((TypeDescriptor) templateDescriptor).getChildren())
               {
                  if (readOnlyProperties.contains(propertyDescriptor.getName()))
                  {
                     ((PropertyDescriptor) propertyDescriptor).setReadOnly(true);
                  }
               }
            }
         }
      }
   }

   protected void doCustomAttribute(Annotation annotation, String attributeName, Object value, Descriptor descriptor,
         ClassMappings classMappings)
   {
      if (annotation instanceof HandledEventTypes)
      {
         HandledEventTypes handledEventTypes = (HandledEventTypes) annotation;

         if ("handledEventTypes".equals(attributeName))
         {
            value = expandChildren(OpenEngineEvent.class, handledEventTypes.value());
         }
      }
      else if (annotation instanceof ConnectionAdapterProfile)
      {
         ConnectionAdapterProfile connectionAdapterProfile = (ConnectionAdapterProfile) annotation;

         if ("protocolTypes".equals(attributeName))
         {
            value = expandChildren(Protocol.class, connectionAdapterProfile.protocolTypes());
         }
      }

      super.doCustomAttribute(annotation, attributeName, value, descriptor, classMappings);
   }

   private Set<Class<?>> expandChildren(Class<? extends OenPluginType> pluginType, Class<?>[] classes)
   {
      Set<Class<?>> children = new HashSet<Class<?>>();

      for (Class<?> childClass : oenPluginRegistry.getAll(pluginType))
      {
         for (Class<?> parentClass : classes)
         {
            if (parentClass.isAssignableFrom(childClass))
            {
               children.add(childClass);
            }
         }
      }

      return children;
   }
}
