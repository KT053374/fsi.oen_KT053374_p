/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition.loader.test;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.model.template.definition.RootTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoader;
import com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoaderFactory;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class MockTemplateDefinitionLoaderFactory implements TemplateDefinitionLoaderFactory
{
   private static final ThreadLocal<Map<URI, RootTemplateDefinition>> testRootTemplateDefinitions = new ThreadLocal<Map<URI, RootTemplateDefinition>>()
   {
      @Override
      protected Map<URI, RootTemplateDefinition> initialValue()
      {
         return new HashMap<URI, RootTemplateDefinition>(1);
      }
   };

   public static void setThreadLocalTestRootTemplateDefinition(URI uri, RootTemplateDefinition rootTemplateDefinition)
   {
      testRootTemplateDefinitions.get().put(uri, rootTemplateDefinition);
   }

   public static void removeThreadLocalTestRootTemplateDefinition(URI uri)
   {
      testRootTemplateDefinitions.get().remove(uri);
   }

   /**
    * @see com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoaderFactory#createTemplateDefinitionLoader()
    */
   public TemplateDefinitionLoader createTemplateDefinitionLoader()
   {
      return new TemplateDefinitionLoader()
      {
         /**
          * @see com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoader#loadTemplateDefinition(java.net.URI)
          */
         public RootTemplateDefinition loadTemplateDefinition(URI templateDefinitionUri) throws TemplateException
         {
            return testRootTemplateDefinitions.get().get(templateDefinitionUri);
         }
      };
   }
}
