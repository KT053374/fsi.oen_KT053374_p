/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.schema.template.xml;

import java.net.URI;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.model.template.definition.RootTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoader;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateType;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class TemplateDefinitionLoaderImpl implements TemplateDefinitionLoader
{
   private static final Logger log = LoggerFactory.getLogger(TemplateDefinitionLoader.class);

   private final boolean validate;

   private final TemplateDefinitionBuilder templateDefinitionBuilder;

   public TemplateDefinitionLoaderImpl(boolean validate, ClassMappings classMappings)
   {
      this.validate = validate;
      this.templateDefinitionBuilder = new TemplateDefinitionBuilder(classMappings);
   }

   /**
    * @see com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoader#loadTemplateDefinition(java.net.URI)
    */
   public RootTemplateDefinition loadTemplateDefinition(URI templateDefinitionUri) throws TemplateException
   {
      final TemplateType templateType = loadTemplateType(templateDefinitionUri);
      if (templateType == null)
      {
         return null;
      }

      final RootTemplateDefinition rootTemplateDefinition = new RootTemplateDefinition();

      rootTemplateDefinition.setComChannelTemplate(templateDefinitionBuilder.createComChannelTemplateDefinition(
            templateType.getSteps(), templateType.getEndpoints(), templateType.getComChannel()));

      return rootTemplateDefinition;
   }

   private TemplateType loadTemplateType(URI templateDefinitionUri)
   {
      TemplateType templateType = null;
      try
      {
         templateType = XmlSchemaUtils.loadTemplateDefinitionXml(templateDefinitionUri.toURL(), validate);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }
      }

      return templateType;
   }
}
