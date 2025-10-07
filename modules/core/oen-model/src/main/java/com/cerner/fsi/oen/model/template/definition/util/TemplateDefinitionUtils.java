/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedPropertiesMappingRule;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.property.DirtyProperties;
import com.cerner.fsi.oen.common.property.DirtyPropertiesMappingRule;
import com.cerner.fsi.oen.common.property.HasDescribedProperties;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.common.util.ReflectionUtils;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.template.SubscriptionTemplate;
import com.cerner.fsi.oen.model.template.definition.SubscriptionTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.TemplateException;

public class TemplateDefinitionUtils
{
   private static final Logger log = LoggerFactory.getLogger(TemplateDefinitionUtils.class);

   @SuppressWarnings("unchecked")
   public static <T extends DescribedType> T mergeTypes(T definitionType, T inputType) throws TemplateException
   {
      T mergedType;

      if (inputType != null)
      {
         if (definitionType != null)
         {
            if(!inputType.getClass().isAssignableFrom(definitionType.getClass()))
            {
                throw new TemplateException(OenModelI18n.get("oen.template.err.types_not_match", inputType.getClass(),
                        definitionType.getClass()));
            }
            else if (!definitionType.getClass().equals(inputType.getClass()))
            {
                if (log.isWarnEnabled())
                {
                    log.warn(OenModelI18n.get("oen.template.err.types_not_match_subclass", inputType.getClass(), definitionType.getClass()));
                }
            }

            mergedType = (T) ReflectionUtils.newInstance(inputType.getClass());
            if (mergedType == null)
            {
               throw new TemplateException(OenModelI18n.get("oen.template.err.problem_instantiating_type",
                     definitionType.getClass()));
            }
         }
         else
         {
            mergedType = inputType;
         }
      }
      else
      {
         mergedType = definitionType;
      }

      return mergedType;
   }

   public static <T extends DescribedType, P extends DirtyProperties> P mergeProperties(final P mergedProperties,
         final P definitionProperties, final P inputProperties) throws TemplateException
   {
      final Map<String, String> propertiesMap = new HashMap<String, String>();

      if (mergedProperties == null)
      {
         throw new NullPointerException("[mergedProperties = null]");
      }

      if (definitionProperties != null)
      {
         new PropertyMapper.From(definitionProperties, new DescribedPropertiesMappingRule(false), new DirtyPropertiesMappingRule(
               mergedProperties))
         {
            @Override
            public void forEachProperty(String propName, String propValue)
            {
               propertiesMap.put(propName, propValue);
            }
         };

         if (inputProperties != null)
         {
            new PropertyMapper.From(inputProperties, new DescribedPropertiesMappingRule(false))
            {
               @Override
               public void forEachProperty(String propName, String propValue)
               {
                  String definitionPropValue = propertiesMap.get(propName);
                  if (definitionPropValue != null && !definitionPropValue.equals(propValue))
                  {
                     //If the current property value is different from the template definition, and the property
                     //is annotated as client overridable, retain the client defined value. Otherwise revert the 
                     //property to the template definition value.
                     if (isPropertyOverridable(propName))
                     {
                        if (log.isDebugEnabled())
                        {
                           log.debug(OenModelI18n.get("oen.template.properties_override", propName, propValue,
                                 definitionPropValue));
                        }
                        
                        propertiesMap.put(propName, propValue);
                     }
                     else
                     {
                        if (log.isDebugEnabled())
                        {
                           log.debug(OenModelI18n.get("oen.template.err.properties_not_match", propName, definitionPropValue,
                                 propValue));
                        }
                        
                        propertiesMap.put(propName, definitionPropValue);
                     }
                  }
                  else
                  {
                     if (propValue != null)
                     {
                        propertiesMap.put(propName, propValue);
                     }
                  }
               }
            };
         }
      }
      else
      {
         new PropertyMapper.From(inputProperties, new DescribedPropertiesMappingRule(false), new DirtyPropertiesMappingRule(
               mergedProperties))
         {
            @Override
            public void forEachProperty(String propName, String propValue)
            {
               propertiesMap.put(propName, propValue);
            }
         };
      }

      new PropertyMapper.To(mergedProperties)
      {
         @Override
         public Object forEachProperty(String propName)
         {
            return propertiesMap.get(propName);
         }
      };

      return mergedProperties;
   }

   public static DirtyProperties getDirtyProperties(DescribedType describedType)
   {
      if (describedType instanceof DirtyProperties)
      {
         return (DirtyProperties) describedType;
      }
      else if (describedType instanceof HasDescribedProperties)
      {
         DescribedProperties describedProperties = ((HasDescribedProperties) describedType).getDescribedProperties();
         if (describedProperties instanceof DirtyProperties)
         {
            return (DirtyProperties) describedProperties;
         }
      }

      return null;
   }

   public static <T> T mergeValues(T definitionValue, T inputValue) throws TemplateException
   {
      T mergedValue;

      if (inputValue != null)
      {
         if (definitionValue != null && !definitionValue.equals(inputValue))
         {
            throw new TemplateException(OenModelI18n.get("oen.template.err.problem_value_merge", definitionValue, inputValue));
         }
         mergedValue = inputValue;
      }
      else
      {
         mergedValue = definitionValue;
      }

      return mergedValue;
   }

   public static Collection<SubscriptionTemplate> mergeSubscriptions(
         Collection<SubscriptionTemplateDefinition> definitionSubscriptions, Collection<SubscriptionTemplate> inputSubscriptions)
         throws TemplateException
   {
      Collection<SubscriptionTemplate> mergedSubscriptions = new ArrayList<SubscriptionTemplate>(definitionSubscriptions.size());

      Collection<SubscriptionTemplateDefinition> matchedDefinitions = new ArrayList<SubscriptionTemplateDefinition>(
            definitionSubscriptions.size());

      for (SubscriptionTemplate inputSubscription : inputSubscriptions)
      {
         SubscriptionTemplateDefinition definitionSubscription = matchSubscriptionTemplateWithDefinition(definitionSubscriptions,
               inputSubscription);

         // The input matches a definition that has already been matched.
         if (matchedDefinitions.contains(definitionSubscription))
         {
            throw new TemplateException(OenModelI18n.get("oen.template.err.problem_match_subscription",
                  inputSubscription.getEvent()));
         }
         matchedDefinitions.add(definitionSubscription);

         mergedSubscriptions.add(definitionSubscription.mergeTemplate(inputSubscription));
      }

      // Unmatched definitions "merge" with nothing.
      for (SubscriptionTemplateDefinition definitionSubscription : definitionSubscriptions)
      {
         if (matchedDefinitions.contains(definitionSubscription))
         {
            continue;
         }

         mergedSubscriptions.add(definitionSubscription.mergeTemplate(null));
      }

      return mergedSubscriptions;
   }

   private static SubscriptionTemplateDefinition matchSubscriptionTemplateWithDefinition(
         Collection<SubscriptionTemplateDefinition> definitionSubscriptions, SubscriptionTemplate inputSubscription)
         throws TemplateException
   {
      List<SubscriptionTemplateDefinition> matched = new LinkedList<SubscriptionTemplateDefinition>();

      for (SubscriptionTemplateDefinition definitionSubscription : definitionSubscriptions)
      {
         OpenEngineEvent definitionEvent = definitionSubscription.getEvent();
         if (definitionEvent == null)
         {
            throw new TemplateException(OenModelI18n.get("oen.template.err.definition_subscription_no_event"));
         }

         OpenEngineEvent inputEvent = inputSubscription.getEvent();

         if (inputEvent == null
               || (definitionEvent.getSubscriptionKey().equals(inputEvent.getSubscriptionKey()) && definitionEvent.getDescribedPropertiesStringMap()
                     .equals((inputEvent.getDescribedPropertiesStringMap()))))
         {
            matched.add(definitionSubscription);
         }
      }

      // No match
      if (matched.size() == 0)
      {
         throw new TemplateException(OenModelI18n.get("oen.template.err.subscription_no_match", inputSubscription.getEvent()));
      }
      // Ambiguous match
      if (matched.size() > 1)
      {
         Collection<OpenEngineEvent> matchedEvents = new ArrayList<OpenEngineEvent>(matched.size());
         for (SubscriptionTemplateDefinition matchedSubscription : matched)
         {
            matchedEvents.add(matchedSubscription.getEvent());
         }
         throw new TemplateException(OenModelI18n.get("oen.template.err.subscription_multiple_matches",
               inputSubscription.getEvent(), StringUtils.join(matchedEvents, ", ")));
      }

      return matched.get(0);
   }

   public static DescribedProperties createDescribedProperties(Class<? extends DescribedType> describedTypeClass)
         throws TemplateException
   {
      DescribedType describedType = (DescribedType) ReflectionUtils.newInstance(describedTypeClass);
      if (describedType == null)
      {
         throw new TemplateException(OenModelI18n.get("oen.template.err.problem_instantiating_type", describedTypeClass));
      }

      DescribedProperties describedProperties;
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
         throw new TemplateException(OenModelI18n.get("oen.template.err.type_has_no_properties", describedTypeClass));
      }

      return describedProperties;
   }

   public static boolean isDirtyPropertiesMatch(DirtyProperties inputProperties, DirtyProperties definitionProperties)
   {
      return 0 == countDirtyPropertiesMismatches(inputProperties, definitionProperties);
   }

   public static int countDirtyPropertiesMismatches(DirtyProperties inputProperties, DirtyProperties definitionProperties)
   {
      // Determine the intersection of dirty properties; store their names.
      Set<String> intersectionPropNames = new HashSet<String>(inputProperties.getDirtyProperties());
      intersectionPropNames.retainAll(definitionProperties.getDirtyProperties());

      Map<String, String> inputPropertiesMap = inputProperties.getDescribedPropertiesStringMap();
      Map<String, String> definitionPropertiesMap = definitionProperties.getDescribedPropertiesStringMap();

      int mismatches = 0;

      // Iterate over the intersection of dirty property names, checking for equality.
      // Non-equality equals a non-match case.
      for (String propName : intersectionPropNames)
      {
         if (!inputPropertiesMap.get(propName).equals(definitionPropertiesMap.get(propName)))
         {
            mismatches++;
         }
      }

      return mismatches;
   }

}
