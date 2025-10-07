
package com.cerner.fsi.oen.plugin.step.haad.request.builder;

import https.www_shafafiya_org.v2.ObjectFactory;

import javax.xml.bind.JAXBElement;
import javax.xml.namespace.QName;

import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.haad.HaadMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.haad.HaadSchemaConstants;

public abstract class HaadRequestBuilder<T> implements HaadMessageHeaderConstants, HaadSchemaConstants
{
   private static final ObjectFactory objectFactory = new ObjectFactory();
   private final MessageContext messageContext;
   private final Class<T> type;
   
   public HaadRequestBuilder(MessageContext messageContext, Class<T> type)
   {
      this.messageContext = messageContext;
      this.type = type;
   }
   
   public JAXBElement<T> build()
   {
      return new JAXBElement<T>(new QName(NAMESPACE_SHAFAFIYA, type.getSimpleName()), type, build(objectFactory, messageContext));
   }
   
   protected abstract T build(ObjectFactory objectFactory, MessageContext messageContext);
}
