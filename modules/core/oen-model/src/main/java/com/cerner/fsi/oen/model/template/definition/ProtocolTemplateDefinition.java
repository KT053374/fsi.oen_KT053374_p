/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition;

import java.util.HashSet;
import java.util.Set;

import com.cerner.fsi.oen.model.template.BaseProtocolTemplate;
import com.cerner.fsi.oen.model.template.ProtocolTemplate;
import com.cerner.fsi.oen.model.template.definition.util.TemplateDefinitionUtils;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class ProtocolTemplateDefinition extends BaseProtocolTemplate implements TemplateDefinition<ProtocolTemplate>
{
   private Set<String> readOnlyProperties;

   public ProtocolTemplateDefinition()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.template.definition.TemplateDefinition#mergeTemplate(com.cerner.fsi.oen.model.template.Template)
    */
   @Override
   public ProtocolTemplate mergeTemplate(ProtocolTemplate templateInput) throws TemplateException
   {
      ProtocolTemplate mergedTemplate = new ProtocolTemplate();

      mergedTemplate.setProtocol(TemplateDefinitionUtils.mergeProperties(
            TemplateDefinitionUtils.mergeTypes(getProtocol(), templateInput.getProtocol()), getProtocol(),
            templateInput.getProtocol()));

      return mergedTemplate;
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
