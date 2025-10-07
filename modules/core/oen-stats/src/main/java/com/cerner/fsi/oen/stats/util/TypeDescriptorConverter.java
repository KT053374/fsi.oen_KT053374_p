package com.cerner.fsi.oen.stats.util;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;
import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedPropertiesMappingRule;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.property.HasDescribedProperties;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.common.util.ReflectionUtils;
import com.cerner.fsi.oen.stats.descriptor.CollectionDescriptor;
import com.cerner.fsi.oen.stats.descriptor.CollectionDescriptor.CollectionDescriptorElement;
import com.cerner.fsi.oen.stats.descriptor.Descriptor;
import com.cerner.fsi.oen.stats.descriptor.PropertyDescriptor;
import com.cerner.fsi.oen.stats.descriptor.TypeDescriptor;

public class TypeDescriptorConverter
{
   private static final Logger log = LoggerFactory.getLogger(TypeDescriptorConverter.class);

   public Collection<TypeDescriptor> convertDescribedTypes(Collection<Class<? extends DescribedType>> describedTypes,
         ClassMappings classMappings)
   {
      Collection<TypeDescriptor> typeDescriptors = new ArrayList<TypeDescriptor>(describedTypes.size());

      for (Class<? extends DescribedType> describedType : describedTypes)
      {
         TypeDescriptor descriptor = convertDescribedType(describedType, classMappings);

         if (descriptor != null)
         {
            typeDescriptors.add(descriptor);
         }
      }

      return typeDescriptors;
   }

   public Collection<TypeDescriptor> convertDescribedTypeInstances(Collection<? extends DescribedType> describedTypes,
         ClassMappings classMappings)
   {
      Collection<TypeDescriptor> typeDescriptors = new ArrayList<TypeDescriptor>(describedTypes.size());

      for (DescribedType describedType : describedTypes)
      {
         TypeDescriptor descriptor = convertDescribedTypeInstance(describedType, classMappings);

         if (descriptor != null)
         {
            typeDescriptors.add(descriptor);
         }
      }

      return typeDescriptors;
   }

   public TypeDescriptor convertDescribedType(Class<? extends DescribedType> describedType, ClassMappings classMappings)
   {
      return convertDescribedTypeInstance0((DescribedType) ReflectionUtils.newInstance(describedType), describedType, classMappings);
   }

   public TypeDescriptor convertDescribedTypeInstance(DescribedType describedTypeInstance, ClassMappings classMappings)
   {
      return convertDescribedTypeInstance0(describedTypeInstance,
            (Class<? extends DescribedType>) describedTypeInstance.getClass(), classMappings);
   }

   private TypeDescriptor convertDescribedTypeInstance0(DescribedType describedTypeInstance,
         Class<? extends DescribedType> describedType, ClassMappings classMappings)
   {
      // Skip converting hidden type.
      if (describedType.isAnnotationPresent(com.cerner.fsi.oen.common.property.DescribedType.TypeHidden.class))
      {
         if (describedType.getAnnotation(com.cerner.fsi.oen.common.property.DescribedType.TypeHidden.class).value())
         {
            return null;
         }
      }

      final TypeDescriptor descriptor = new TypeDescriptor();

      // Set name
      if (classMappings.isMapping(describedType))
      {
         descriptor.setName(classMappings.get(describedType));
         descriptor.setType(classMappings.getCategory(describedType).getSimpleName());
      }
      else
      {
         descriptor.setName(describedType.getSimpleName());
      }

      for (Annotation annotation : describedType.getAnnotations())
      {
         // Set Display
         if (annotation instanceof com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay)
         {
            com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay display = (com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay) annotation;
            descriptor.setDisplay(getI18nValue(display.i18nClass(), display.i18nKey()));
         }
         // Set Description
         else if (annotation instanceof com.cerner.fsi.oen.common.property.DescribedType.TypeDescription)
         {
            com.cerner.fsi.oen.common.property.DescribedType.TypeDescription description = (com.cerner.fsi.oen.common.property.DescribedType.TypeDescription) annotation;
            descriptor.setDescription(getI18nValue(description.i18nClass(), description.i18nKey()));
         }
         else if (annotation instanceof com.cerner.fsi.oen.common.property.DescribedProperties.Properties)
         {
            // do nothing
         }
         // Other Annotations
         else
         {
            doCustomAnnotation(annotation, descriptor, classMappings);
         }
      }

      // Set children
      descriptor.setChildren(convertChildren(describedTypeInstance, describedType, classMappings));

      doConvertDescribedType(descriptor, describedTypeInstance, describedType, classMappings);

      return descriptor;
   }

   protected void doConvertDescribedType(TypeDescriptor descriptor, DescribedType describedTypeInstance,
         Class<? extends DescribedType> describedType, ClassMappings classMappings)
   {
   }

   private void doCustomAnnotation(Annotation annotation, Descriptor descriptor, ClassMappings classMappings)
   {
      for (Method method : annotation.annotationType().getDeclaredMethods())
      {
         Object value;
         try
         {
            value = method.invoke(annotation);
         }
         catch (Exception e)
         {
            continue;
         }

         // If the annotation property is "value" then the custom attribute name will be the uncapitalized name of the
         // annotation itself; otherwise the attribute name will be the annotation property name.
         String attributeName;
         if ("value".equals(method.getName()))
         {
            attributeName = StringUtils.uncapitalize(annotation.annotationType().getSimpleName());
         }
         else
         {
            attributeName = method.getName();
         }

         doCustomAttribute(annotation, attributeName, value, descriptor, classMappings);
      }
   }

   protected void doCustomAttribute(Annotation annotation, String attributeName, Object value, Descriptor descriptor,
         ClassMappings classMappings)
   {
      descriptor.getCustomAttributes().put(attributeName, PropertyMapper.convertToString(value, classMappings));
   }

   private List<Descriptor> convertChildren(DescribedType describedTypeInstance, Class<? extends DescribedType> describedType,
         final ClassMappings classMappings)
   {
      final List<Descriptor> descriptors = new LinkedList<Descriptor>();

      final DescribedProperties describedProperties;

      if (describedTypeInstance instanceof DescribedProperties)
      {
         describedProperties = (DescribedProperties) describedTypeInstance;
      }
      else if (describedTypeInstance instanceof HasDescribedProperties)
      {
         describedProperties = ((HasDescribedProperties) describedTypeInstance).getDescribedProperties();
      }
      else
      {
         return null;
      }

      new PropertyMapper.From(describedProperties, new DescribedPropertiesMappingRule(true))
      {
         Field field;

         boolean isDescribedType;

         boolean isDescribedProperties;

         @SuppressWarnings("unchecked")
         protected void forEachProperty(String propName, Object propValue)
         {
            field = ReflectionUtils.getDeclaredField(describedProperties.getClass(), propName);
            if (field == null)
            {
               return;
            }

            Class<?> fieldType = field.getType();

            boolean isCollection = false;
            boolean isArray = false;

            if (Collection.class.isAssignableFrom(fieldType))
            {
               Collection<?> propCollection = (Collection<?>) propValue;
               if (propCollection != null && propCollection.size() > 0)
               {
                  fieldType = ((Collection<?>) propValue).iterator().next().getClass();
               }
               isCollection = true;
            }
            else if (fieldType.isArray())
            {
               fieldType = fieldType.getComponentType();
               isArray = true;
            }

            isDescribedType = DescribedType.class.isAssignableFrom(fieldType);
            isDescribedProperties = DescribedProperties.class.isAssignableFrom(fieldType);

            final Descriptor descriptor;

            if (isDescribedType || isDescribedProperties)
            {
               if (isCollection || isArray)
               {
                  if (!isDescribedType)
                  {
                     propValue = wrapDescribedPropertiesCollection(isCollection ? (Collection<? extends DescribedProperties>) propValue
                           : Arrays.asList(((DescribedProperties[]) propValue)));
                     isDescribedType = isCollection = true;
                     isDescribedProperties = isArray = false;
                  }

                  descriptor = createCollectionDescriptor(
                        field,
                        propName,
                        isCollection ? (Collection<? extends DescribedType>) propValue
                              : Arrays.asList(((DescribedType[]) propValue)), classMappings);
               }
               else
               {
                  descriptor = TypeDescriptorConverter.this.convertDescribedTypeInstance(
                        isDescribedType ? (DescribedType) propValue : new DescribedPropertiesType((DescribedProperties) propValue),
                        classMappings);

                  // The type descriptor is a property of a parent type descriptor, so the type can be the name of the
                  // descriptor, and the name can be the name of the parent descriptor's property.
                  descriptor.setType(descriptor.getName());
                  descriptor.setName(propName);
               }

               descriptors.add(descriptor);
            }
            else
            {
               super.forEachProperty(propName, propValue);
            }
         }

         protected void forEachProperty(String propName, String propValue)
         {
            assert !isDescribedType && !isDescribedProperties;

            descriptors.add(createPropertyDescriptor(field, propName, propValue, classMappings));
         }
      };

      return descriptors;
   }

   private Collection<? extends DescribedType> wrapDescribedPropertiesCollection(
         Collection<? extends DescribedProperties> describedPropertiesCollection)
   {
      Collection<DescribedPropertiesType> describedTypeCollection = new ArrayList<DescribedPropertiesType>(
            describedPropertiesCollection.size());
      for (DescribedProperties describedProperties : describedPropertiesCollection)
      {
         describedTypeCollection.add(new DescribedPropertiesType(describedProperties));
      }

      return describedTypeCollection;
   }

   private CollectionDescriptor createCollectionDescriptor(Field field, String propName,
         Collection<? extends DescribedType> describedTypeCollection, ClassMappings classMappings)
   {
      final CollectionDescriptor descriptor = new CollectionDescriptor();

      descriptor.setName(propName);

      if (describedTypeCollection != null)
      {
         final Collection<TypeDescriptor> typeDescriptorCollection = convertDescribedTypeInstances(describedTypeCollection,
               classMappings);

         final TypeDescriptor firstTypeDescriptor = typeDescriptorCollection.iterator().next();

         descriptor.setType(firstTypeDescriptor.getName());
         descriptor.setDisplay(firstTypeDescriptor.getDisplay());
         descriptor.setDescription(firstTypeDescriptor.getDescription());

         final List<CollectionDescriptorElement> elements = new ArrayList<CollectionDescriptorElement>(
               typeDescriptorCollection.size());
         for (TypeDescriptor typeDescriptor : typeDescriptorCollection)
         {
            CollectionDescriptorElement element = new CollectionDescriptorElement();
            element.setChildren(typeDescriptor.getChildren());
            elements.add(element);
         }

         descriptor.setElements(elements);
      }

      // Property annotations will overwrite the type annotations.
      for (Annotation annotation : field.getAnnotations())
      {
         if (!doCommonPropertyDescriptorAnnotations(annotation, descriptor, field, propName, null, classMappings))
         {
            // Other Annotations
            doCustomAnnotation(annotation, descriptor, classMappings);
         }
      }

      return descriptor;
   }

   private PropertyDescriptor createPropertyDescriptor(Field field, String propName, String propValue, ClassMappings classMappings)
   {
      final PropertyDescriptor descriptor = new PropertyDescriptor();

      // Set name
      descriptor.setName(propName);

      // Set default value
      descriptor.setDefaultValue(propValue);

      // Set type
      descriptor.setType(field.getType().getSimpleName());

      for (Annotation annotation : field.getAnnotations())
      {
         if (doCommonPropertyDescriptorAnnotations(annotation, descriptor, field, propName, propValue, classMappings))
         {
            continue;
         }

         // Set Display Type
         if (annotation instanceof com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplayType)
         {
            descriptor.setDisplayType(((com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplayType) annotation).value()
                  .name()
                  .toLowerCase());
         }
         // Set Range
         else if (annotation instanceof com.cerner.fsi.oen.common.property.DescribedProperties.PropertyRange)
         {
            com.cerner.fsi.oen.common.property.DescribedProperties.PropertyRange rangeAnnotation = (com.cerner.fsi.oen.common.property.DescribedProperties.PropertyRange) annotation;
            descriptor.setRangeLow(rangeAnnotation.low());
            descriptor.setRangeHigh(rangeAnnotation.high());
         }
         // Set Required
         else if (annotation instanceof com.cerner.fsi.oen.common.property.DescribedProperties.PropertyRequired)
         {
            descriptor.setRequired(((com.cerner.fsi.oen.common.property.DescribedProperties.PropertyRequired) annotation).value());
         }
         // Set Recommended
         else if (annotation instanceof com.cerner.fsi.oen.common.property.DescribedProperties.PropertyRecommended)
         {
            descriptor.setRecommended(((com.cerner.fsi.oen.common.property.DescribedProperties.PropertyRecommended) annotation).value());
         }
         // Set Choice
         else if (annotation instanceof com.cerner.fsi.oen.common.property.DescribedProperties.PropertyChoice)
         {
            com.cerner.fsi.oen.common.property.DescribedProperties.PropertyChoice choiceAnnotation = (com.cerner.fsi.oen.common.property.DescribedProperties.PropertyChoice) annotation;
            descriptor.setChoice(choiceAnnotation.value());
            descriptor.setChoiceExclusive(choiceAnnotation.exclusive());
         }
         // Set Read-only
         else if (annotation instanceof com.cerner.fsi.oen.common.property.DescribedProperties.PropertyChoice)
         {
            com.cerner.fsi.oen.common.property.DescribedProperties.PropertyReadOnly readOnlyAnnotation = (com.cerner.fsi.oen.common.property.DescribedProperties.PropertyReadOnly) annotation;
            descriptor.setReadOnly(readOnlyAnnotation.value());
         }
         // Other Annotations
         else
         {
            doCustomAnnotation(annotation, descriptor, classMappings);
         }
      }

      doConvertDescribedProperty(descriptor, field, propName, propValue);

      return descriptor;
   }

   protected void doConvertDescribedProperty(PropertyDescriptor descriptor, Field field, String propName, String propValue)
   {
   }

   private boolean doCommonPropertyDescriptorAnnotations(Annotation annotation, Descriptor descriptor, Field field,
         String propName, String propValue, ClassMappings classMappings)
   {
      // Set Display
      if (annotation instanceof com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplay)
      {
         com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplay display = (com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplay) annotation;
         descriptor.setDisplay(getI18nValue(display.i18nClass(), display.i18nKey()));

         return true;
      }
      // Set Description
      else if (annotation instanceof com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDescription)
      {
         com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDescription description = (com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDescription) annotation;
         descriptor.setDescription(getI18nValue(description.i18nClass(), description.i18nKey()));

         return true;
      }

      return false;
   }

   private String getI18nValue(Class<? extends BaseOenI18nFactory> i18nClass, String i18nKey)
   {
      try
      {
         return (String) i18nClass.getMethod("get", String.class, Object[].class).invoke(null, i18nKey, null);
      }
      catch (Exception e)
      {
         if (log.isWarnEnabled())
         {
            log.warn("", e);
         }

         return null;
      }
   }
}
