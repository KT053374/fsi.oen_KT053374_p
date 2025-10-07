package com.cerner.fsi.oen.webservice.client.impl.cxf;

import com.cerner.fsi.oen.webservice.client.WebserviceClient;
import com.cerner.fsi.oen.webservice.client.WebserviceClientFactory;

public class CxfWebserviceClientFactory implements WebserviceClientFactory
{
   @Override
   public WebserviceClient createWebserviceClient()
   {
      return new CxfWebserviceClient();
   }

}
