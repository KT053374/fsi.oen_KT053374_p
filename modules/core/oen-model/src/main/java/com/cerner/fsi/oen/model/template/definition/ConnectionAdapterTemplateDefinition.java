/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition;

import java.util.HashSet;
import java.util.Set;

import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.template.BaseConnectionAdapterTemplate;
import com.cerner.fsi.oen.model.template.ConnectionAdapterTemplate;
import com.cerner.fsi.oen.model.template.definition.util.TemplateDefinitionUtils;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class ConnectionAdapterTemplateDefinition extends BaseConnectionAdapterTemplate implements
      TemplateDefinition<ConnectionAdapterTemplate>
{
   private Set<String> readOnlyProperties;

   public ConnectionAdapterTemplateDefinition()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.template.definition.TemplateDefinition#mergeTemplate(com.cerner.fsi.oen.model.template.Template)
    */
   @Override
   public ConnectionAdapterTemplate mergeTemplate(ConnectionAdapterTemplate templateInput) throws TemplateException
   {
      ConnectionAdapterTemplate mergedTemplate = new ConnectionAdapterTemplate();

      ConnectionAdapter connectionAdapter = TemplateDefinitionUtils.mergeTypes(getConnectionAdapter(),
            templateInput.getConnectionAdapter());
      connectionAdapter.setConnectionProperties(TemplateDefinitionUtils.mergeProperties(
            connectionAdapter.getConnectionProperties(),
            (ConnectionProperties) TemplateDefinitionUtils.getDirtyProperties(getConnectionAdapter()),
            (ConnectionProperties) TemplateDefinitionUtils.getDirtyProperties(templateInput.getConnectionAdapter())));
      mergedTemplate.setConnectionAdapter(connectionAdapter);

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
