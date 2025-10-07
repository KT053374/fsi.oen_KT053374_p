package com.cerner.fsi.oen.xml.message.payload;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.transform.Source;

import com.cerner.fsi.oen.model.message.payload.MessagePayloadTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.xml.bind.JaxbUtils;

@SuppressWarnings("rawtypes")
public class SourceToJaxbElementTypeConverter extends MessagePayloadTypeConverter<Source, JAXBElement>
{
   private final JAXBContext context;

   public SourceToJaxbElementTypeConverter(JAXBContext context)
   {
      super(Source.class, JAXBElement.class);

      this.context = context;
   }

   public JAXBElement<?> convert(Object content) throws UnsupportedTypeConversionException
   {
      try
      {
         Object value = context.createUnmarshaller().unmarshal((Source) content);
         if (value instanceof JAXBElement)
            return (JAXBElement) value;
         else
            return JaxbUtils.convertObjectToJaxbElement(value);
      }
      catch (JAXBException e)
      {
         throw new UnsupportedTypeConversionException(e);
      }
   }
}
