package com.cerner.fsi.oen.xml.message.payload;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.util.JAXBSource;

import com.cerner.fsi.oen.model.message.payload.MessagePayloadTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;

@SuppressWarnings("rawtypes")
public class JaxbElementToJaxbSourceTypeConverter extends MessagePayloadTypeConverter<JAXBElement, JAXBSource>
{
   private final JAXBContext context;

   public JaxbElementToJaxbSourceTypeConverter(JAXBContext context)
   {
      super(JAXBElement.class, JAXBSource.class);

      this.context = context;
   }

   public JAXBSource convert(Object content) throws UnsupportedTypeConversionException
   {
      try
      {
         return new JAXBSource(context, content);
      }
      catch (JAXBException e)
      {
         throw new UnsupportedTypeConversionException(e);
      }
   }

}
