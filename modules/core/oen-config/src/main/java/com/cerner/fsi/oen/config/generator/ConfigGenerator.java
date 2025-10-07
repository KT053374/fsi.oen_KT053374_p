package com.cerner.fsi.oen.config.generator;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URL;

import javax.xml.bind.JAXBException;

import org.springframework.transaction.annotation.Transactional;
import org.xml.sax.SAXException;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.template.RootTemplate;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.xml.bind.config.ContextType;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateInputType;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface ConfigGenerator
{
   RootTemplate createRootTemplate(TemplateInputType templateInput, OenContext oenContext) throws TemplateException;

   @Transactional
   void generateConfigFromTemplate(URL templateInputUrl, String contextName) throws IOException, JAXBException, SAXException,
         TemplateException;

   @Transactional
   void generateConfigFromTemplate(String templateInputXml, String contextName) throws UnsupportedEncodingException, IOException,
         JAXBException, SAXException, TemplateException;

   @Transactional
   void generateConfigFromTemplate(TemplateInputType templateInput, OenContext oenContext) throws TemplateException;

   @Transactional
   void generateConfigFromTemplate(RootTemplate rootTemplate, OenContext oenContext) throws TemplateException;

   @Transactional
   void generateConfigFromImport(URL importUrl, OenContext oenContext) throws IOException, JAXBException, SAXException;

   @Transactional
   void generateConfigFromImport(String importXml, OenContext oenContext) throws UnsupportedEncodingException, IOException,
         JAXBException, SAXException;

   @Transactional
   void generateConfigFromImport(ContextType contextType, OenContext oenContext);
}
