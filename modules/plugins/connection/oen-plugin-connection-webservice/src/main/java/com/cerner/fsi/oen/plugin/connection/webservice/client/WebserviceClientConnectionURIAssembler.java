package com.cerner.fsi.oen.plugin.connection.webservice.client;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

public class WebserviceClientConnectionURIAssembler extends ConnectionURIAssembler<WebserviceClientConnectionAdapterDescriptor>
{
   public WebserviceClientConnectionURIAssembler(WebserviceClientConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      StringBuilder uri = new StringBuilder("webservice:");

      if (descriptor.getServiceName() != null)
      {
         uri.append(descriptor.getServiceName());
         uri.append("/");
      }
      if (descriptor.getPortName() != null)
      {
         uri.append(descriptor.getPortName());
         uri.append("/");
      }
      if (descriptor.getEndpointAddress() != null)
      {
         uri.append(descriptor.getEndpointAddress());
      }

      return new URI(uri.toString());
   }
}