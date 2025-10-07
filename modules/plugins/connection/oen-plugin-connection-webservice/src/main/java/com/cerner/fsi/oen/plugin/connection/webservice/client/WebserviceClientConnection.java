package com.cerner.fsi.oen.plugin.connection.webservice.client;

import javax.xml.bind.JAXBContext;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.BaseConnection;
import com.cerner.fsi.oen.webservice.client.PortConfig;
import com.cerner.fsi.oen.webservice.client.WebserviceClientRequest;

public class WebserviceClientConnection extends BaseConnection<WebserviceClientConnectionAdapter>
{
   private final WebserviceClientRequest request;

   private final PortConfig portConfig;

   private final JAXBContext jaxbContext;

   public WebserviceClientConnection(WebserviceClientRequest request, PortConfig portConfig, JAXBContext jaxbContext,
         WebserviceClientConnectionAdapter connectionAdapter)
   {
      super(connectionAdapter);

      this.request = request;
      this.portConfig = portConfig;
      this.jaxbContext = jaxbContext;
   }

   @Override
   protected WebserviceClientConversation initConversation(OenLock connectionLock)
   {
      return new WebserviceClientConversation(request, this, connectionLock);
   }

   @Override
   protected boolean doConnect() throws Exception
   {
      return true;
   }

   @Override
   protected void doDisconnect() throws Exception
   {
   }

   public PortConfig getPortConfig()
   {
      return portConfig;
   }

   public JAXBContext getJaxbContext()
   {
      return jaxbContext;
   }

}
