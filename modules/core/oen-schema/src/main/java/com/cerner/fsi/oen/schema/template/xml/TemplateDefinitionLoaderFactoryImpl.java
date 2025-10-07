/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.schema.template.xml;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoader;
import com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoaderFactory;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 *
 */
public class TemplateDefinitionLoaderFactoryImpl implements TemplateDefinitionLoaderFactory
{
   private boolean validate;
   
   private final ClassMappings classMappings;
   
   public TemplateDefinitionLoaderFactoryImpl(ClassMappings classMappings)
   {
      this.classMappings = classMappings;
   }
   
   /**
    * @see com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoaderFactory#createTemplateDefinitionLoader()
    */
   public TemplateDefinitionLoader createTemplateDefinitionLoader()
   {
      return new TemplateDefinitionLoaderImpl(validate, classMappings);
   }
   
   /**
    * @param validate the validate to set
    */
   public void setValidate(boolean validate)
   {
      this.validate = validate;
   }
}
