package com.cerner.fsi.oen.webservice.client;

import javax.xml.transform.sax.SAXSource;

public class SaxSourceObjectType extends ObjectType<Class<SAXSource>>
{
   public SaxSourceObjectType()
   {
      super(SAXSource.class);
   }
}
