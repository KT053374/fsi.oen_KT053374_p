package com.cerner.fsi.oen.xml.message.payload;

import java.io.ByteArrayOutputStream;

import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;

import com.cerner.fsi.oen.model.message.payload.MessagePayloadTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;

public class SourceToStringTypeConverter extends MessagePayloadTypeConverter<Source, String>
{
   private final String charset;

   private Transformer transformer;

   private static TransformerFactory transformerFactory;

   public SourceToStringTypeConverter(String charset)
   {
      super(Source.class, String.class);
      this.charset = charset;
   }

   public String convert(Object content) throws UnsupportedTypeConversionException
   {
      try
      {
         ByteArrayOutputStream os = new ByteArrayOutputStream();
         getTransformer().transform((Source) content, new StreamResult(os));
         return new String(os.toByteArray(), charset);
      }
      catch (Exception e)
      {
         throw new UnsupportedTypeConversionException(e);
      }
   }

   private Transformer getTransformer() throws TransformerConfigurationException
   {
      if (transformer == null)
      {
         transformer = getTransformerFactory().newTransformer();
      }

      return transformer;
   }

   private static TransformerFactory getTransformerFactory() throws TransformerConfigurationException
   {
      if (transformerFactory == null)
      {
         transformerFactory = TransformerFactory.newInstance();
      }

      return transformerFactory;
   }
}