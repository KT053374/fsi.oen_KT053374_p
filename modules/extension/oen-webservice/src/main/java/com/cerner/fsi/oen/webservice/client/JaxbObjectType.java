package com.cerner.fsi.oen.webservice.client;

import javax.xml.bind.JAXBContext;

public class JaxbObjectType extends ObjectType<JAXBContext>
{
   public JaxbObjectType(JAXBContext jaxbContext)
   {
      super(jaxbContext);
   }
}
