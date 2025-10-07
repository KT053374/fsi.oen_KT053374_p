package com.cerner.fsi.oen.webservice.client.impl.cxf;

import com.cerner.fsi.oen.webservice.client.BaseWebserviceClientTest;
import com.cerner.fsi.oen.webservice.client.WebserviceClientFactory;

public class CxfWebserviceClientTest extends BaseWebserviceClientTest
{
   private WebserviceClientFactory factory = new CxfWebserviceClientFactory();

   @Override
   protected WebserviceClientFactory getFactory()
   {
      return factory;
   }
}
