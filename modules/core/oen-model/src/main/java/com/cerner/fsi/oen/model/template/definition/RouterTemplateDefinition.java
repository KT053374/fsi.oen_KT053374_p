/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition;

import java.util.HashSet;
import java.util.Set;

import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.model.router.RouterProperties;
import com.cerner.fsi.oen.model.template.BaseRouterTemplate;
import com.cerner.fsi.oen.model.template.RouterTemplate;
import com.cerner.fsi.oen.model.template.definition.util.TemplateDefinitionUtils;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class RouterTemplateDefinition extends BaseRouterTemplate implements TemplateDefinition<RouterTemplate>
{
   private Set<String> readOnlyProperties;

   private boolean noRouter;

   public RouterTemplateDefinition()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.template.definition.TemplateDefinition#mergeTemplate(com.cerner.fsi.oen.model.template.Template)
    */
   @Override
   public RouterTemplate mergeTemplate(RouterTemplate templateInput) throws TemplateException
   {
      RouterTemplate mergedTemplate = new RouterTemplate();

      if (isNoRouter())
      {
         if (templateInput.getRouter() != null)
         {
            throw new TemplateException();
         }
      }
      else
      {
         Router router = TemplateDefinitionUtils.mergeTypes(getRouter(), templateInput.getRouter());
         router.setRouterProperties(TemplateDefinitionUtils.mergeProperties(router.getRouterProperties(),
               (RouterProperties) TemplateDefinitionUtils.getDirtyProperties(getRouter()),
               (RouterProperties) TemplateDefinitionUtils.getDirtyProperties(templateInput.getRouter())));
         mergedTemplate.setRouter(router);
      }

      return mergedTemplate;
   }

   /**
    * @return the noRouter
    */
   public boolean isNoRouter()
   {
      return noRouter;
   }

   /**
    * @param noRouter
    *           the noRouter to set
    */
   public void setNoRouter(boolean noRouter)
   {
      this.noRouter = noRouter;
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
