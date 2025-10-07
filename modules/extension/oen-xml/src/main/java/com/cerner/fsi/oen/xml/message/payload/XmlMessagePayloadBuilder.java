/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.xml.message.payload;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.util.JAXBSource;
import javax.xml.transform.Source;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.sax.SAXSource;

import com.cerner.fsi.oen.model.message.payload.ClassCastTypeConverter;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadTypeConverter;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class XmlMessagePayloadBuilder extends MessagePayloadBuilder
{
   @SuppressWarnings("rawtypes")
   public static MessagePayload<JAXBElement> createJAXBElementPayload(JAXBElement<?> jaxbElement, JAXBContext jaxbContext)
   {
      return createJAXBElementPayload(jaxbElement, jaxbContext, null);
   }

   @SuppressWarnings("rawtypes")
   public static MessagePayload<JAXBElement> createJAXBElementPayload(JAXBElement<?> jaxbElement, JAXBContext jaxbContext,
         String charset)
   {
      return create(JAXBElement.class, jaxbElement, getJAXBElementTypeConverters(jaxbContext, charset));
   }

   public static void registerJAXBElementTypeConverters(MessagePayload<?> messagePayload, JAXBContext jaxbContext,
         String charset)
   {
      registerTypeConverters(messagePayload, getJAXBElementTypeConverters(jaxbContext, charset));
   }

   private static MessagePayloadTypeConverter<?, ?>[] getJAXBElementTypeConverters(JAXBContext jaxbContext, String charset)
   {
      return new MessagePayloadTypeConverter<?, ?>[] { //
      new StringToSAXSourceTypeConverter(), //
            new JaxbElementToJaxbSourceTypeConverter(jaxbContext), //
            new ClassCastTypeConverter<JAXBSource, SAXSource>(JAXBSource.class, SAXSource.class), //
            new ClassCastTypeConverter<SAXSource, Source>(SAXSource.class, Source.class), //
            new SourceToJaxbElementTypeConverter(jaxbContext), //
            charset != null ? new SourceToStringTypeConverter(charset) : null };
   }

   public static MessagePayload<DOMSource> createDOMSourcePayload(DOMSource source)
   {
      return createDOMSourcePayload(source, null);
   }

   public static MessagePayload<DOMSource> createDOMSourcePayload(DOMSource source, String charset)
   {
      return MessagePayloadBuilder.create(DOMSource.class, source, new ClassCastTypeConverter<DOMSource, Source>(DOMSource.class,
            Source.class), charset != null ? new SourceToStringTypeConverter(charset) : null);
   }

   public static MessagePayload<SAXSource> createSAXSourcePayload(SAXSource source)
   {
      return createSAXSourcePayload(source, null);
   }

   public static MessagePayload<SAXSource> createSAXSourcePayload(SAXSource source, String charset)
   {
      return MessagePayloadBuilder.create(SAXSource.class, source, new ClassCastTypeConverter<SAXSource, Source>(SAXSource.class,
            Source.class), charset != null ? new SourceToStringTypeConverter(charset) : null);
   }

}
