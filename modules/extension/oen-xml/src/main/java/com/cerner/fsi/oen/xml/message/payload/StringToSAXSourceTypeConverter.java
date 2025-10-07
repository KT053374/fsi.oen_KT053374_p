package com.cerner.fsi.oen.xml.message.payload;

import java.io.StringReader;

import javax.xml.transform.sax.SAXSource;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import com.cerner.fsi.oen.model.message.payload.MessagePayloadTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;

public class StringToSAXSourceTypeConverter extends MessagePayloadTypeConverter<String, SAXSource>
{
   public StringToSAXSourceTypeConverter()
   {
      super(String.class, SAXSource.class);
   }

   public SAXSource convert(Object content) throws UnsupportedTypeConversionException
   {
      try
      {
         XMLReader reader = XMLReaderFactory.createXMLReader();
         reader.setFeature("http://xml.org/sax/features/external-general-entities", false);
         reader.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
         
         return new SAXSource(reader, new InputSource(new StringReader((String) content)));
      }
      catch (SAXException e)
      {
         throw new UnsupportedTypeConversionException(e);
      }
   }

}
