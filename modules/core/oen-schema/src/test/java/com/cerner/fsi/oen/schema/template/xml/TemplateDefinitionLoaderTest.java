/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.schema.template.xml;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.model.template.definition.RootTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoader;
import com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoaderFactory;
import com.cerner.fsi.oen.stats.util.TypeDescriptorConverter;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-schema-test.xml")
public class TemplateDefinitionLoaderTest
{
   private static final String TEMPLATE_DEFINITION_FILE = "oen-template-definition-test.xml";

   private TemplateDefinitionLoaderFactory templateDefinitionLoaderFactory;

   private TemplateDefinitionLoader templateDefinitionLoader;

   private ClassMappings classMappings;

   @Before
   public void setUp()
   {
      templateDefinitionLoader = templateDefinitionLoaderFactory.createTemplateDefinitionLoader();
   }

   @Test
   public void testLoadTemplateDefinition() throws Exception
   {
      RootTemplateDefinition definition = templateDefinitionLoader.loadTemplateDefinition(getClass().getClassLoader()
            .getResource(TEMPLATE_DEFINITION_FILE)
            .toURI());

      Assert.assertNotNull(definition);

      System.out.println(new TypeDescriptorConverter().convertDescribedTypeInstance(definition, classMappings));
   }

   @Autowired
   public void setTemplateDefinitionLoader(TemplateDefinitionLoaderFactory templateDefinitionLoaderFactory)
   {
      this.templateDefinitionLoaderFactory = templateDefinitionLoaderFactory;
   }

   @Autowired
   public void setClassMappings(ClassMappings classMappings)
   {
      this.classMappings = classMappings;
   }
}
