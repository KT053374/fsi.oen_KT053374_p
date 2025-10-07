/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import com.cerner.fsi.oen.common.util.ReflectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.comchannel.ComChannelPropertiesImpl;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.template.BaseComChannelTemplate;
import com.cerner.fsi.oen.model.template.ComChannelTemplate;
import com.cerner.fsi.oen.model.template.EndpointTemplate;
import com.cerner.fsi.oen.model.template.definition.util.TemplateDefinitionUtils;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class ComChannelTemplateDefinition extends
      BaseComChannelTemplate<EndpointTemplateDefinition, RouterTemplateDefinition, SubscriptionTemplateDefinition> implements
      TemplateDefinition<ComChannelTemplate>
{
   private static final Logger log = LoggerFactory.getLogger(ComChannelTemplateDefinition.class);
   private static final int MATCH_WEIGHT_TYPE = 1000;

   private Set<String> readOnlyProperties;

   public ComChannelTemplateDefinition()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.template.BaseComChannelTemplate#initRouterTemplate()
    */
   @Override
   protected RouterTemplateDefinition initRouterTemplate()
   {
      return new RouterTemplateDefinition();
   }

   /**
    * @see com.cerner.fsi.oen.model.template.definition.TemplateDefinition#mergeTemplate(com.cerner.fsi.oen.model.template.Template)
    */
   @Override
   public ComChannelTemplate mergeTemplate(ComChannelTemplate templateInput) throws TemplateException
   {
      ComChannelTemplate mergedTemplate = new ComChannelTemplate();

      // Only input has name, so no merge, just copy.
      mergedTemplate.setName(templateInput.getName());

      mergedTemplate.setChannelType(TemplateDefinitionUtils.mergeValues(getChannelType(), templateInput.getChannelType()));

      // Autostart input always overwrites the definition.
      mergedTemplate.setAutostart(templateInput.getAutostart());

      ComChannelPropertiesImpl mergedComChannelProperties = new ComChannelPropertiesImpl();
      TemplateDefinitionUtils.mergeProperties(mergedComChannelProperties, getComChannelProperties(),
            templateInput.getComChannelProperties());
      mergedTemplate.setComChannelProperties(mergedComChannelProperties);

      mergedTemplate.setSourceEndpointTemplates(mergeEndpointTemplates(getSourceEndpointTemplates(),
            templateInput.getSourceEndpointTemplates()));
      mergedTemplate.setDestinationEndpointTemplates(mergeEndpointTemplates(getDestinationEndpointTemplates(),
            templateInput.getDestinationEndpointTemplates()));

      mergedTemplate.setRouterTemplate(getRouterTemplate().mergeTemplate(templateInput.getRouterTemplate()));

      mergedTemplate.setSubscriptionTemplates(TemplateDefinitionUtils.mergeSubscriptions(getSubscriptionTemplates(),
            templateInput.getSubscriptionTemplates()));

      mergedTemplate.setDescription(TemplateDefinitionUtils.mergeValues(getDescription(), templateInput.getDescription()));

      return mergedTemplate;
   }

   private List<EndpointTemplate> mergeEndpointTemplates(List<EndpointTemplateDefinition> definitionEndpoints,
         List<EndpointTemplate> inputEndpoints) throws TemplateException
   {
      List<EndpointTemplate> mergedEndpoints = new ArrayList<EndpointTemplate>(inputEndpoints.size());

      Map<EndpointTemplateDefinition, Integer> matchedEndpointCounts = new HashMap<EndpointTemplateDefinition, Integer>(
            definitionEndpoints.size());

      // Match each endpoint input to its corresponding definition, keep a count of the number
      // matched, and merge them.
      for (EndpointTemplate inputEndpoint : inputEndpoints)
      {
         EndpointTemplateDefinition matchedDefinitionEndpoint = matchEndpointTemplateWithDefinition(definitionEndpoints,
               inputEndpoint);
         if (matchedDefinitionEndpoint == null)
         {
            continue;
         }

         Integer count = matchedEndpointCounts.get(matchedDefinitionEndpoint);
         count = count == null ? 1 : count + 1;
         matchedEndpointCounts.put(matchedDefinitionEndpoint, count);

         mergedEndpoints.add(matchedDefinitionEndpoint.mergeTemplate(inputEndpoint));
      }

      // Check to see if enough endpoints were matched to satisfy their corresponding definitions.
      for (EndpointTemplateDefinition definitionEndpoint : definitionEndpoints)
      {
         Integer count = matchedEndpointCounts.get(definitionEndpoint);
         count = count == null ? 0 : count;

         if (definitionEndpoint.getMinEndpoints() != 0 && count < definitionEndpoint.getMinEndpoints())
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.template.err.endpoint_min_constraint", count, definitionEndpoint.getMinEndpoints()));
            }
         }
         else if (definitionEndpoint.getMaxEndpoints() != 0 && count > definitionEndpoint.getMaxEndpoints())
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.template.err.endpoint_max_constraint", count, definitionEndpoint.getMaxEndpoints()));
            }
         }
      }

      return mergedEndpoints;
   }

   private EndpointTemplateDefinition matchEndpointTemplateWithDefinition(List<EndpointTemplateDefinition> definitionEndpoints,
         EndpointTemplate inputEndpoint)
   {
      // Matched, keyed by the nearness (relative equality) of the match, where 0 = exact match, low
      // values are nearer ("more equal") than high.
      SortedMap<Integer, EndpointTemplateDefinition> matched = new TreeMap<Integer, EndpointTemplateDefinition>();

      ConnectionAdapter<?> inputConnectionAdapter = inputEndpoint.getConnectionAdapterTemplate().getConnectionAdapter();
      Protocol inputProtocol = inputEndpoint.getProtocolTemplate().getProtocol();

      for (EndpointTemplateDefinition definitionEndpoint : definitionEndpoints)
      {
         ConnectionAdapter<?> definitionConnectionAdapter = definitionEndpoint.getConnectionAdapterTemplate()
               .getConnectionAdapter();
         Protocol definitionProtocol = definitionEndpoint.getProtocolTemplate().getProtocol();

         if ((inputEndpoint.getEndpointType() == null || inputEndpoint.getEndpointType().equals(
               definitionEndpoint.getEndpointType()))
               && (inputConnectionAdapter == null || definitionConnectionAdapter == null || inputConnectionAdapter.getClass()
                     .equals(definitionConnectionAdapter.getClass()))
               && (inputProtocol == null || definitionProtocol == null || inputProtocol.getClass().isAssignableFrom(definitionProtocol.getClass())))
         {
            int connectionPropsMismatches = (inputConnectionAdapter != null && definitionConnectionAdapter != null) ?
                    TemplateDefinitionUtils.countDirtyPropertiesMismatches(inputConnectionAdapter.getConnectionProperties(),
                    definitionConnectionAdapter.getConnectionProperties()) : 0;

            int protocolClassMismatches = (inputProtocol != null && definitionProtocol != null) ?
                    MATCH_WEIGHT_TYPE * ReflectionUtils.levelOfInheritance(inputProtocol, definitionProtocol.getClass()) : 0;

            int protocolPropsMismatches = (inputProtocol != null && definitionProtocol != null) ?
                    TemplateDefinitionUtils.countDirtyPropertiesMismatches(inputProtocol, definitionProtocol) : 0;

            int totalMismatches = connectionPropsMismatches + protocolClassMismatches + protocolPropsMismatches;

            // Take the first nearest match if there is a tie.
            if (!matched.containsKey(totalMismatches))
            {
               matched.put(totalMismatches, definitionEndpoint);
            }

            // 0 mismatches is an exact match.
            if (totalMismatches == 0)
            {
               break;
            }
         }
      }

      // No match
      if (matched.size() == 0)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenModelI18n.get("oen.template.err.endpoint_no_match", (inputConnectionAdapter == null ? null
                  : inputConnectionAdapter.getClass()),
                  (inputConnectionAdapter == null ? null : inputConnectionAdapter.getConnectionProperties()),
                  (inputProtocol == null ? null : inputProtocol.getClass()), (inputProtocol == null ? null : inputProtocol)));
         }

         return null;
      }

      // Return nearest legal match.
      return matched.values().iterator().next();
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