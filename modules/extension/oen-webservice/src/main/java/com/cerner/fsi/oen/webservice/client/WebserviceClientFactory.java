
package com.cerner.fsi.oen.webservice.client;

public interface WebserviceClientFactory
{
   String OEN_WEBSERVICE_CLIENT_FACTORY_NAME = "oenWebserviceClientFactory";
   
   WebserviceClient createWebserviceClient();
}
