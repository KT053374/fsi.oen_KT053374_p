package com.cerner.fsi.oen.schema.xml.bind;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import javax.xml.transform.sax.SAXSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import com.cerner.fsi.oen.schema.xml.bind.config.ContextType;
import com.cerner.fsi.oen.schema.xml.bind.config.DefaultSubscriptionsType;
import com.cerner.fsi.oen.schema.xml.bind.config.PropertiesType;
import com.cerner.fsi.oen.schema.xml.bind.i18n.OenSchemaXmlBindI18n;
import com.cerner.fsi.oen.schema.xml.bind.template.PropertiesTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateInputType;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateType;

/**
 * Helper class for dealing with XML configuration data.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public class XmlSchemaUtils
{
   private static final String JAXB_CONFIG_CONTEXT_PATH = "com.cerner.fsi.oen.schema.xml.bind.config";

   private static final String JAXB_TEMPLATE_CONTEXT_PATH = "com.cerner.fsi.oen.schema.xml.bind.template";

   private static volatile JAXBContext jaxbConfigContext;

   private static volatile JAXBContext jaxbTemplateContext;

   private static final Logger log = LoggerFactory.getLogger(XmlSchemaUtils.class);

   public static final String NAMESPACE_OEN = "urn:cerner:fsi:oen";

   private static final String SCHEMA_DIR = "/schema/";

   private static final String SCHEMA_NAME_CONFIG_DEFAULTS = SCHEMA_DIR + "oen-config-defaults.xsd";

   private static final String SCHEMA_NAME_CONFIG_IMPORT = SCHEMA_DIR + "oen-config-import.xsd";

   private static final String SCHEMA_NAME_TEMPLATE_DEFINITION = SCHEMA_DIR + "oen-template-definition.xsd";

   private static final String SCHEMA_NAME_TEMPLATE_INPUT = SCHEMA_DIR + "oen-template-input.xsd";

   private static String convertStreamToString(final InputStream is)
   {
      final BufferedReader reader = new BufferedReader(new InputStreamReader(is));
      final StringBuilder sb = new StringBuilder();

      String line = null;
      try
      {
         while ((line = reader.readLine()) != null)
         {
            sb.append(line + "\n");
         }
      }
      catch (IOException e)
      {
         sb.append(OenSchemaXmlBindI18n.get("oen.xmlconfigutils.err.read_stream", e));
      }

      return sb.toString();
   }

   private static synchronized JAXBContext getJaxbConfigContext()
   {
      if (jaxbConfigContext == null)
      {
         jaxbConfigContext = initJaxbContext(JAXB_CONFIG_CONTEXT_PATH);
      }

      return jaxbConfigContext;
   }

   private static synchronized JAXBContext getJaxbTemplateContext()
   {
      if (jaxbTemplateContext == null)
      {
         jaxbTemplateContext = initJaxbContext(JAXB_TEMPLATE_CONTEXT_PATH);
      }

      return jaxbTemplateContext;
   }

   private static JAXBContext initJaxbContext(final String contextPath)
   {
      try
      {
         return JAXBContext.newInstance(contextPath, XmlSchemaUtils.class.getClassLoader());
      }
      catch (JAXBException e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         return null;
      }
   }

   public static DefaultSubscriptionsType loadConfigDefaultsXml(final InputStream input, final boolean validate)
         throws IOException, JAXBException, SAXException
   {
      return (DefaultSubscriptionsType) loadXmlFile(input, validate, XmlSchemaUtils.class.getResource(SCHEMA_NAME_CONFIG_DEFAULTS),
            getJaxbConfigContext()).getValue();
   }

   public static DefaultSubscriptionsType loadConfigDefaultsXml(final URL inputUrl, final boolean validate) throws IOException,
         JAXBException, SAXException
   {
      return (DefaultSubscriptionsType) loadXmlFile(inputUrl, validate,
            XmlSchemaUtils.class.getResource(SCHEMA_NAME_CONFIG_DEFAULTS), getJaxbConfigContext()).getValue();
   }

   public static ContextType loadConfigImportXml(final InputStream input, final boolean validate) throws IOException,
         JAXBException, SAXException
   {
      return (ContextType) loadXmlFile(input, validate, XmlSchemaUtils.class.getResource(SCHEMA_NAME_CONFIG_IMPORT),
            getJaxbConfigContext()).getValue();
   }

   public static ContextType loadConfigImportXml(final URL inputUrl, final boolean validate) throws IOException, JAXBException,
         SAXException
   {
      return (ContextType) loadXmlFile(inputUrl, validate, XmlSchemaUtils.class.getResource(SCHEMA_NAME_CONFIG_IMPORT),
            getJaxbConfigContext()).getValue();
   }

   public static TemplateType loadTemplateDefinitionXml(final InputStream input, final boolean validate) throws IOException,
         JAXBException, SAXException
   {
      return (TemplateType) loadXmlFile(input, validate, XmlSchemaUtils.class.getResource(SCHEMA_NAME_TEMPLATE_DEFINITION),
            getJaxbTemplateContext()).getValue();
   }

   public static TemplateType loadTemplateDefinitionXml(final URL inputUrl, final boolean validate) throws IOException,
         JAXBException, SAXException
   {
      return (TemplateType) loadXmlFile(inputUrl, validate, XmlSchemaUtils.class.getResource(SCHEMA_NAME_TEMPLATE_DEFINITION),
            getJaxbTemplateContext()).getValue();
   }

   public static TemplateInputType loadTemplateInputXml(final InputStream input, final boolean validate) throws IOException,
         JAXBException, SAXException
   {
      return (TemplateInputType) loadXmlFile(input, validate, XmlSchemaUtils.class.getResource(SCHEMA_NAME_TEMPLATE_INPUT),
            getJaxbTemplateContext()).getValue();
   }

   public static TemplateInputType loadTemplateInputXml(final URL inputUrl, final boolean validate) throws IOException,
         JAXBException, SAXException
   {
      return (TemplateInputType) loadXmlFile(inputUrl, validate, XmlSchemaUtils.class.getResource(SCHEMA_NAME_TEMPLATE_INPUT),
            getJaxbTemplateContext()).getValue();
   }

   private static JAXBElement<?> loadXmlFile(final InputStream input, final boolean validate, final URL schemaUrl,
         final JAXBContext jaxbContext) throws IOException, JAXBException, SAXException
   {
      if (schemaUrl == null)
      {
         throw new NullPointerException("schemaUrl");
      }

      JAXBElement<?> root = null;
      final Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

      if (validate)
      {
         SchemaFactory schemaFactory = SchemaFactory.newInstance("http://www.w3.org/2001/XMLSchema");
         Schema schema = schemaFactory.newSchema(schemaUrl);
         unmarshaller.setSchema(schema);
      }

      try
      {
         root = (JAXBElement<?>) unmarshaller.unmarshal(setFeature(input));
      }
      catch(SAXException e)
      {
         log.trace(OenSchemaXmlBindI18n.get(XmlSchemaUtils.class.getName() + ".set.expand.entity.reference.failure"), e);
         
         throw e;
      }
      catch (JAXBException e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenSchemaXmlBindI18n.get("oen.xmlconfigutils.err.load_xml_file", convertStreamToString(input)), e);
         }
         throw e;
      }
      
      return root;
   }

   private static SAXSource setFeature(InputStream input) throws SAXException
   {
      XMLReader reader = XMLReaderFactory.createXMLReader();
      reader.setFeature("http://xml.org/sax/features/external-general-entities", false);
      reader.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
      
      return new SAXSource(reader, new InputSource(input));
   }
   
   private static JAXBElement<?> loadXmlFile(final URL inputUrl, final boolean validate, final URL schemaUrl,
         final JAXBContext jaxbContext) throws IOException, JAXBException, SAXException
   {
      if (inputUrl == null)
      {
         throw new NullPointerException("inputUrl");
      }

      InputStream input = null;
      try
      {
         input = inputUrl.openStream();

         return loadXmlFile(input, validate, schemaUrl, jaxbContext);
      }
      finally
      {
         if (input != null)
         {
            input.close();
         }
      }
   }

   public static Map<String, String> propertiesToMap(final PropertiesTemplateType properties)
   {
      if (properties == null)
      {
         return null;
      }

      final Map<String, String> propertiesMap = new HashMap<String, String>(properties.getProperty().size());
      for (PropertiesTemplateType.Property prop : properties.getProperty())
      {
         propertiesMap.put(prop.getName(), prop.getValue());
      }
      return propertiesMap;
   }

   public static Map<String, String> propertiesToMap(final PropertiesType properties)
   {
      if (properties == null)
      {
         return null;
      }

      final Map<String, String> propertiesMap = new HashMap<String, String>(properties.getProperty().size());
      for (PropertiesType.Property prop : properties.getProperty())
      {
         propertiesMap.put(prop.getName(), prop.getValue());
      }
      return propertiesMap;
   }

   public static void saveConfigImportXml(final JAXBElement<ContextType> contextTypeRoot, final URL outputUrl,
         final boolean validate) throws IOException, JAXBException, SAXException
   {
      saveXmlFile(contextTypeRoot, outputUrl, validate, XmlSchemaUtils.class.getClassLoader()
            .getResource(SCHEMA_NAME_CONFIG_IMPORT), getJaxbConfigContext());
   }

   public static void saveConfigImportXml(final JAXBElement<ContextType> contextTypeRoot, final OutputStream output,
         final boolean validate) throws IOException, JAXBException, SAXException
   {
      saveXmlFile(contextTypeRoot, output, validate, XmlSchemaUtils.class.getResource(SCHEMA_NAME_CONFIG_IMPORT),
            getJaxbConfigContext());
   }

   public static void saveTemplateInputXml(final JAXBElement<TemplateInputType> templateInputRoot, final URL outputUrl,
         final boolean validate) throws IOException, JAXBException, SAXException
   {
      saveXmlFile(templateInputRoot, outputUrl, validate,
            XmlSchemaUtils.class.getClassLoader().getResource(SCHEMA_NAME_TEMPLATE_INPUT), getJaxbTemplateContext());
   }

   public static void saveTemplateInputXml(final JAXBElement<TemplateInputType> templateInputRoot, final OutputStream output,
         final boolean validate) throws IOException, JAXBException, SAXException
   {
      saveXmlFile(templateInputRoot, output, validate, XmlSchemaUtils.class.getResource(SCHEMA_NAME_TEMPLATE_INPUT),
            getJaxbTemplateContext());
   }

   private static void saveXmlFile(final JAXBElement<?> root, final OutputStream output, final boolean validate,
         final URL schemaResource, final JAXBContext jaxbContext) throws JAXBException, SAXException
   {
      final Marshaller marshaller = jaxbContext.createMarshaller();

      if (validate)
      {
         SchemaFactory schemaFactory = SchemaFactory.newInstance("http://www.w3.org/2001/XMLSchema");
         Schema schema = schemaFactory.newSchema(schemaResource);
         marshaller.setSchema(schema);
      }

      marshaller.marshal(root, output);
   }

   private static void saveXmlFile(final JAXBElement<?> root, final URL outputUrl, final boolean validate,
         final URL schemaResource, final JAXBContext jaxbContext) throws IOException, JAXBException, SAXException
   {
      OutputStream output = null;
      File file = null;
      boolean fileCreated = false;
      Exception exception = null;
      try
      {
         if (outputUrl.getProtocol().equals("file"))
         {
            file = new File(outputUrl.getFile());
            if (!file.exists())
            {
               fileCreated = file.createNewFile();
            }

            output = new FileOutputStream(file);
         }
         else
         {
            URLConnection urlConnection = outputUrl.openConnection();
            urlConnection.connect();

            output = urlConnection.getOutputStream();
         }

         saveXmlFile(root, output, validate, schemaResource, jaxbContext);
      }
      catch (IOException e)
      {
         exception = e;
         throw e;
      }
      catch (SAXException e)
      {
         exception = e;
         throw e;
      }
      catch (JAXBException e)
      {
         exception = e;
         throw e;
      }
      finally
      {
         if (output != null)
         {
            output.close();
         }

         if (exception != null)
         {
            if (fileCreated)
            {
               file.delete();
            }
         }
      }
   }

   private XmlSchemaUtils()
   {
   }
}
