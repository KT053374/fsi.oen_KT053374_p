package com.cerner.fsi.oen.config;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.util.Collection;
import java.util.Map;

import javax.xml.bind.JAXBException;

import org.springframework.transaction.annotation.Transactional;
import org.xml.sax.SAXException;

import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.config.workpool.WorkPoolConfig;
import com.cerner.fsi.oen.model.template.RootTemplate;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.xml.bind.config.ContextType;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;
import com.cerner.fsi.oen.stats.ConfigType;

/**
 * Master configuration API for all Open Engine domain objects.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface OenConfig
{
   /**
    * Load all configuration domain objects for the given context.
    * 
    * @param contextName
    */
   @Transactional
   void load(String contextName);

   /**
    * Clear all configuration memory.
    */
   void clear();

   /**
    * Clear configuration memory for a given context.
    * 
    * @param contextName
    */
   void clear(String contextName);

   /**
    * Commit all configuration domain objects for the given context.
    * 
    * @param contextName
    * @return Map identifying committed domain objects.
    */
   Map<ConfigType, Collection<String>> commit(String contextName);

   /**
    * Take a creation snapshot of all configuration domain objects for the given context. All new
    * domain objects created after this point for this configuration will belong to this snapshot
    * which can be rolled back. Snapshot and rollback calls nest.
    * 
    * @param contextName
    */
   void snapshot(String contextName);

   /**
    * Rollback the creation of all uncommitted configuration domain objects. Saved objects (that are
    * uncommitted) will be deleted.
    * 
    * @param contextName
    * @return Map identifying rolled back domain objects.
    */
   @Transactional
   Map<ConfigType, Collection<String>> rollback(String contextName);

   /**
    * Save all configuration domain objects for the given context to the persistent store.
    * 
    * @param contextName
    */
   @Transactional
   void save(String contextName);

   /**
    * Delete all configuration domain objects for the given context from the persistent store.
    * 
    * @param contextName
    * @return Map identifying deleted domain objects.
    */
   @Transactional
   Map<ConfigType, Collection<String>> delete(String contextName);

   /**
    * Import an XML schema representing an Open Engine configuration.
    * 
    * @param importUrl
    *           file URL of the import file location
    * @param contextName
    * @throws JAXBException
    * @throws SAXException
    * @throws IOException
    */
   void importConfigXml(URL importUrl, String contextName) throws JAXBException, SAXException, IOException;

   /**
    * Import an XML schema representing an Open Engine configuration.
    * 
    * @param importXml
    *           String of an import XML document.
    * @param contextName
    * @throws JAXBException
    * @throws SAXException
    * @throws IOException
    */
   void importConfigXml(String importXml, String contextName) throws UnsupportedEncodingException, JAXBException, SAXException,
         IOException;

   /**
    * Export an XML schema representing an Open Engine configuration.
    * 
    * @param exportUrl
    *           file URL of the export file to create
    * @param contextName
    * @throws JAXBException
    * @throws SAXException
    * @throws IOException
    */
   void exportConfigXml(URL exportUrl, String contextName) throws JAXBException, SAXException, IOException;

   /**
    * Export an XML schema representing an Open Engine configuration.
    * 
    * @param contextName
    * @return the XML import document
    * @throws JAXBException
    * @throws SAXException
    */
   String exportConfigXml(String contextName) throws IOException, JAXBException, SAXException;

   /**
    * Convert an Open Engine configuration to XML.
    * 
    * @param contextName
    * @param factory
    * @return
    */
   ContextType toXml(final String contextName, final ObjectFactory factory);

   /**
    * Apply an XML schema representing an Open Engine configuration template and associated input.
    * 
    * @param templateInputUrl
    *           file URL of a template input XML document.
    * @param contextName
    * @throws IOException
    * @throws JAXBException
    * @throws SAXException
    * @throws TemplateException
    */
   @Transactional
   void applyTemplateXml(URL templateInputUrl, String contextName) throws IOException, JAXBException, SAXException,
         TemplateException;

   /**
    * Apply an XML schema representing an Open Engine configuration template and associated input.
    * 
    * @param templateInput
    *           RootTemplate
    * @param contextName
    * @throws TemplateException
    */
   @Transactional
   void applyTemplate(RootTemplate templateInput, String contextName) throws IOException, JAXBException, SAXException,
         TemplateException;

   /**
    * Apply an XML schema representing an Open Engine configuration template and associated input.
    * 
    * @param templateInputXml
    *           String of a template input XML document.
    * @param contextName
    * @throws UnsupportedEncodingException
    * @throws IOException
    * @throws JAXBException
    * @throws SAXException
    * @throws TemplateException
    */
   @Transactional
   void applyTemplateXml(String templateInputXml, String contextName) throws UnsupportedEncodingException, IOException,
         JAXBException, SAXException, TemplateException;

   /**
    * Migrates standard template ComChannels to a new template definition.
    * 
    * @throws TemplateException
    */
   @Transactional
   void migrateStandardTemplateComChannels(String contextName) throws TemplateException;

   /**
    * Migrates an existing ComChannel to a new template definition.
    * 
    * @param comChannelName
    * @param templateName
    * @param contextName
    * @param overwrite
    * @throws TemplateException
    */
   @Transactional
   void migrateComChannelToTemplate(String comChannelName, String templateName, String contextName, boolean overwrite)
         throws TemplateException;

   /**
    * Check whether the configuration domain objects for the given context have been loaded.
    * 
    * @param contextName
    * @return true if loaded
    */
   boolean isLoaded(String contextName);

   /**
    * Get the configuration API for the OenContext domain.
    * 
    * @return OenContext configuration
    */
   OenContextConfig getOenContextConfig();

   /**
    * Get the configuration API for the ComChannel domain.
    * 
    * @return ComChannel configuration
    */
   ComChannelConfig getComChannelConfig();

   /**
    * Get the configuration API for the Endpoint domain.
    * 
    * @return Endpoint configuration
    */
   EndpointConfig getEndpointConfig();

   /**
    * Get the configuration API for the Step domain.
    * 
    * @return Step configuration
    */
   StepConfig getStepConfig();

   /**
    * Get the configuration API for the WorkPool domain.
    * 
    * @return WorkPool configuration
    */
   WorkPoolConfig getWorkPoolConfig();
}