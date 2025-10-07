package com.cerner.fsi.oen.xml.bind;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.net.URL;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlSchema;
import javax.xml.namespace.QName;
import javax.xml.transform.sax.SAXSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import com.cerner.fsi.oen.xml.i18n.OenXmlI18n;

public class JaxbUtils
{
   private static Logger logger = LoggerFactory.getLogger(JaxbUtils.class);
   
   public static String buildJaxbContextPathString(Collection<String> jaxbContextPackages)
   {
      StringBuilder contextPath = new StringBuilder();

      for (Iterator<String> jaxbPackageIt = jaxbContextPackages.iterator(); jaxbPackageIt.hasNext();)
      {
         contextPath.append(jaxbPackageIt.next());
         if (jaxbPackageIt.hasNext())
            contextPath.append(":");
      }

      return contextPath.toString();
   }

   public static Object loadXmlFile(Collection<String> jaxbContextPackages, URL inputUrl, boolean validate, URL schemaUrl)
         throws IOException, JAXBException, SAXException
   {
      return loadXmlFile(buildJaxbContextPathString(jaxbContextPackages), inputUrl, validate, schemaUrl);
   }

   public static Object loadXmlFile(String jaxbContextPath, URL inputUrl, boolean validate, URL schemaUrl) throws IOException,
         JAXBException, SAXException
   {
      return loadXmlFile(JAXBContext.newInstance(jaxbContextPath), inputUrl, validate, schemaUrl);
   }

   public static Object loadXmlFile(JAXBContext jaxbContext, URL inputUrl, boolean validate, URL schemaUrl) throws IOException,
         JAXBException, SAXException
   {
      if (schemaUrl == null)
      {
         throw new NullPointerException("schemaUrl");
      }

      Object root = null;
      InputStream input = null;
      try
      {
         input = inputUrl.openStream();

         Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

         if (validate)
         {
            SchemaFactory schemaFactory = SchemaFactory.newInstance("http://www.w3.org/2001/XMLSchema");
            Schema schema = schemaFactory.newSchema(schemaUrl);
            unmarshaller.setSchema(schema);
         }

         try
         {
            root = unmarshaller.unmarshal(setFeature(input));
         }
         catch(SAXException e)
         {
            logger.trace(OenXmlI18n.get(JaxbUtils.class.getName() + ".set.expand.entity.reference.failure"), e);

            throw e;
         }
         catch(JAXBException e)
         {
            logger.trace(OenXmlI18n.get(JaxbUtils.class.getName() + ".jaxb.unmarshal.failure"), e);
            throw e;
         }
      }
      finally
      {
         if (input != null)
         {
            input.close();
         }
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
   
   @SuppressWarnings({ "unchecked", "rawtypes" })
   public static JAXBElement<?> convertObjectToJaxbElement(Object object)
   {
      final Class<?> clazz = object.getClass();

      String namespace;
      String name;

      final XmlRootElement xmlRootElement = clazz.getAnnotation(XmlRootElement.class);
      final XmlElement xmlElement = clazz.getAnnotation(XmlElement.class);

      if (xmlRootElement != null)
      {
         namespace = xmlRootElement.namespace();
         name = xmlRootElement.name();
      }
      else if (xmlElement != null)
      {
         namespace = xmlElement.namespace();
         name = xmlElement.name();
      }
      else
      {
         namespace = "##default";
         name = "##default";
      }

      if ("##default".equals(namespace))
      {
         XmlSchema xmlSchema = clazz.getPackage().getAnnotation(XmlSchema.class);
         if (xmlSchema == null)
         {
            throw new IllegalStateException();
         }

         namespace = xmlSchema.namespace();
      }
      if ("##default".equals(name))
      {
         // FIXME probably a better way to do this than a hack.
         name = clazz.getSimpleName();
         if (name.endsWith("Type"))
         {
            int pos = name.length() - "Type".length();
            name = pos <= 0 ? name : name.substring(0, pos);
         }
      }

      return new JAXBElement(new QName(namespace, name), clazz, object);
   }

   public static String getStringContent(List<Serializable> content)
   {
      if (content != null)
      {
         for (Serializable contentItem : content)
         {
            if (contentItem instanceof String)
            {
               return (String) contentItem;
            }
         }
      }

      return null;
   }
}
