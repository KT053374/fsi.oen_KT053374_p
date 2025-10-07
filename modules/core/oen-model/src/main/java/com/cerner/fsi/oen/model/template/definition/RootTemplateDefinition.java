/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition;

import java.util.HashSet;
import java.util.Set;

import com.cerner.fsi.oen.model.template.BaseRootTemplate;
import com.cerner.fsi.oen.model.template.RootTemplate;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class RootTemplateDefinition extends BaseRootTemplate<ComChannelTemplateDefinition> implements
      TemplateDefinition<RootTemplate>
{
   public RootTemplateDefinition(String name)
   {
      super(name);
   }

   public RootTemplateDefinition()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.template.definition.TemplateDefinition#mergeTemplate(com.cerner.fsi.oen.model.template.Template)
    */
   public RootTemplate mergeTemplate(RootTemplate templateInput) throws TemplateException
   {
      if (templateInput.getName() == null || !templateInput.getName().equals(getName()))
      {
         throw new IllegalArgumentException("template input name [" + templateInput.getName()
               + "] not equal to template definition name [" + getName() + "]");
      }

      RootTemplate mergedTemplate = new RootTemplate();
      mergedTemplate.setName(getName());

      mergedTemplate.setComChannelTemplate(getComChannelTemplate().mergeTemplate(templateInput.getComChannelTemplate()));

      return mergedTemplate;
   }

   /**
    * @see com.cerner.fsi.oen.model.template.definition.TemplateDefinition#getReadOnlyProperties()
    */
   public Set<String> getReadOnlyProperties()
   {
      return new HashSet<String>(0);
   }
}
